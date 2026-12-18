# Mini-Core MVC: Cálculo de comisiones por rango de fechas (Spring Boot)

Aplicación web construida con **Spring Boot siguiendo el patrón MVC (Spring MVC)**.
Su funcionalidad principal (el *mini-core*) es **filtrar las ventas dentro de un rango de fechas y calcular la comisión de cada vendedor** según una tabla de reglas.

**Video explicativo:** https://www.youtube.com/watch?v=goQdVfP-1pg
**Proyecto desplegado:** https://mini-core-x1h3.onrender.com
**Repositorio:** https://github.com/Miguezx21/Mini-Core

> El proyecto está en el plan gratuito de Render: si nadie lo ha abierto en un rato, la primera carga puede tardar unos 50 segundos mientras el servicio despierta.

---

## Índice
1. [¿Qué hace?](#qué-hace)
2. [Tecnologías](#tecnologías)
3. [Modelo de datos](#modelo-de-datos)
4. [Arquitectura MVC](#arquitectura-mvc)
5. [El mini-core: cómo se calcula la comisión](#el-mini-core-cómo-se-calcula-la-comisión)
6. [Ejecutar en local](#ejecutar-en-local)
7. [Pruebas automáticas](#pruebas-automáticas)
8. [Despliegue](#despliegue)
9. [Estructura del proyecto](#estructura-del-proyecto)
10. [Recursos utilizados](#recursos-utilizados)
11. [Contacto](#contacto)

---

## ¿Qué hace?

1. El usuario elige una **fecha de inicio** y una **fecha de fin**.
2. La aplicación trae de la base de datos **solo las ventas dentro de ese rango** (ambos días incluidos).
3. Suma lo vendido por cada vendedor y busca **la regla más alta que alcanzó**.
4. Muestra una tabla con el total vendido, la regla aplicada y la **comisión** de cada vendedor, más los totales generales y el detalle de las ventas filtradas.

Ejemplo con los datos de demostración, del **01/01/2026 al 31/01/2026**:

| Vendedor | Ventas | Total vendido | Regla | Comisión |
|---|---|---|---|---|
| Ana Torres | 2 | $1,250.50 | Plata (5 %) | $62.53 |
| Carla Ruiz | 1 | $300.00 | Sin regla | $0.00 |
| Diego Vega | 1 | $150.00 | Sin regla | $0.00 |
| Luis Mora | 1 | $1,200.00 | Plata (5 %) | $60.00 |
| **Total** | | **$2,900.50** | | **$122.53** |

---

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.3.4 (Spring MVC) |
| Vistas | Thymeleaf + Bootstrap 5 |
| Persistencia | Spring Data JPA (Hibernate) |
| Base de datos | MySQL 8 (en la nube: Aiven) |
| Pruebas | JUnit 5, Mockito, MockMvc, H2 en memoria |
| Build | Maven |
| Despliegue | Docker + Render |

---

## Modelo de datos

Tres tablas relacionadas:

```
┌──────────────┐ 1      N ┌──────────────────┐      ┌───────────────────────┐
│   vendedor   │──────────│      venta       │      │         regla         │
├──────────────┤          ├──────────────────┤      ├───────────────────────┤
│ id (PK)      │          │ id (PK)          │      │ id (PK)               │
│ nombre       │          │ fecha            │      │ nombre                │
└──────────────┘          │ monto            │      │ monto_minimo          │
                          │ vendedor_id (FK) │      │ porcentaje            │
                          └──────────────────┘      └───────────────────────┘
```

- **Vendedor 1 : N Venta.** Cada venta pertenece a un vendedor (llave foránea `vendedor_id`).
- **Regla** define los tramos de comisión. Los datos de demostración usan estos:

| Regla | Si el total vendido es ≥ | Comisión |
|---|---|---|
| Bronce | $500 | 3 % |
| Plata | $1,000 | 5 % |
| Oro | $2,000 | 8 % |

Decisiones de diseño:
- Los montos son **`BigDecimal`**, no `double`, para evitar errores de redondeo con dinero.
- Las fechas son **`LocalDate`** (sin hora), así una venta del último día del rango siempre entra.
- Las tablas las crea Hibernate a partir de las entidades (`ddl-auto=update`), y `CargadorDatosDemo` inserta los datos de prueba la primera vez que arranca la aplicación.

---

## Arquitectura MVC

```
 Navegador
    │  GET /comisiones?fechaInicio=2026-01-01&fechaFin=2026-01-31
    ▼
┌──────────────────────┐   ┌──────────────────────────┐   ┌──────────────────────┐
│ CONTROLLER           │──▶│ SERVICE (mini-core)      │──▶│ REPOSITORY           │──▶ MySQL
│ ComisionController   │   │ ComisionServiceImpl      │   │ VentaRepository ...  │
└──────────────────────┘   └──────────────────────────┘   └──────────────────────┘
    │ pone el resultado en el Model
    ▼
┌──────────────────────┐
│ VIEW                 │
│ comisiones.html      │  (Thymeleaf renderiza el HTML)
└──────────────────────┘
```

| Capa | Clases | Responsabilidad |
|---|---|---|
| **Model** | `Vendedor`, `Venta`, `Regla` + repositorios | Datos y acceso a la base de datos |
| **View** | `templates/comisiones.html` | Solo muestra lo que le entrega el controller |
| **Controller** | `ComisionController` | Recibe la petición HTTP, llama al service y elige la vista |
| **Service** | `ComisionServiceImpl` | Toda la lógica de negocio (el mini-core) |

Principios aplicados:
- **Skinny Controller, Fat Service:** el controller no tiene SQL ni cálculos.
- **Inyección de dependencias por constructor**, con campos `final` y fácil de probar con mocks.
- **El controller depende de una interfaz** (`ComisionService`), no de la implementación.
- **Configuración fuera del código:** las credenciales llegan por variables de entorno.

---

## El mini-core: cómo se calcula la comisión

**1. Filtro por fechas, hecho en la base de datos.** Spring Data JPA genera la consulta a partir del nombre del método:

```java
List<Venta> findByFechaBetweenOrderByFechaAsc(LocalDate inicio, LocalDate fin);
// → SELECT ... FROM venta WHERE fecha BETWEEN :inicio AND :fin ORDER BY fecha
```

**2. Cálculo, en `ComisionServiceImpl`:**
1. Valida que `fechaInicio <= fechaFin`. Si no, muestra un mensaje de error.
2. Trae las ventas del rango.
3. Las agrupa por vendedor y suma los montos.
4. Toma las reglas ordenadas de mayor a menor monto mínimo y se queda con **la primera que el total alcanza**.
5. Calcula `comisión = total × porcentaje / 100`, redondeado a 2 decimales.

Los vendedores sin ventas en el rango también aparecen, con $0.

---

## Ejecutar en local

**Requisitos:** JDK 17+, Maven 3.9+ y MySQL 8 en ejecución.

```bash
git clone https://github.com/Miguezx21/Mini-Core.git
cd Mini-Core
```

1. Copia `src/main/resources/application-local.properties.example` como `application-local.properties` y pon tu usuario y contraseña de MySQL. Ese archivo **no** se sube a Git.
2. Ejecuta:
   ```bash
   mvn spring-boot:run
   ```
3. Abre http://localhost:8080 y prueba con **01/01/2026 a 31/01/2026**.

La base `minicore`, sus tablas y los datos de demostración se crean solos al arrancar.

---

## Pruebas automáticas

```bash
mvn test
```

**9 pruebas.** No necesitan MySQL: usan H2 en memoria.

| Clase | Tipo | Qué verifica |
|---|---|---|
| `ComisionServiceImplTest` | Unitaria (Mockito) | Regla más alta, monto exacto del mínimo, vendedor sin regla, totales y rango de fechas inválido |
| `ComisionIntegracionTest` | Integración (MockMvc + H2) | Petición HTTP → Controller → Service → Repository → Vista; incluye el último día del rango y excluye ventas fuera de él |

---

## Despliegue

- **App:** Render (Web Service con Docker, usando el `Dockerfile` del repo, que compila en dos etapas).
- **Base de datos:** MySQL administrado en Aiven.
- **Variables de entorno en Render:**

| Variable | Ejemplo |
|---|---|
| `DB_HOST` | `mysql-xxxx.aivencloud.com` |
| `DB_PORT` | `23557` |
| `DB_NAME` | `minicore` |
| `DB_USER` | `avnadmin` |
| `DB_PASSWORD` | _(secreto)_ |
| `DB_SSL_MODE` | `REQUIRED` |

Render asigna el puerto en la variable `PORT`, y `application.properties` la lee con `server.port=${PORT:8080}`.

---

## Estructura del proyecto

```
src/main/java/com/udla/minicore/
├── MinicoreApplication.java
├── config/CargadorDatosDemo.java        # datos de demostración
├── controller/ComisionController.java   # C
├── model/                               # M
│   ├── Vendedor.java
│   ├── Venta.java
│   └── Regla.java
├── repository/                          # M (acceso a datos)
│   ├── VendedorRepository.java
│   ├── VentaRepository.java
│   └── ReglaRepository.java
└── service/                             # lógica de negocio
    ├── ComisionService.java
    ├── ComisionVendedor.java
    ├── ReporteComisiones.java
    ├── RangoFechasInvalidoException.java
    └── impl/ComisionServiceImpl.java    # ← mini-core
src/main/resources/
├── application.properties
└── templates/comisiones.html            # V
```

---

## Recursos utilizados

**Documentación oficial**
- Spring Boot: https://docs.spring.io/spring-boot/index.html
- Spring MVC: https://docs.spring.io/spring-framework/reference/web/webmvc.html
- Guía "Serving Web Content with Spring MVC": https://spring.io/guides/gs/serving-web-content
- Spring Data JPA (consultas por nombre de método): https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
- Thymeleaf: https://www.thymeleaf.org/documentation.html
- Render (despliegue con Docker): https://render.com/docs/docker

**Videos que me sirvieron para aprender Spring MVC**
- https://www.youtube.com/watch?v=1VVP5pDKAiI
- https://www.youtube.com/watch?v=8X2acANBuLk&t=10s

---

## Contacto

**Miguel Ángel Peña Rodríguez**, estudiante de Ingeniería de Software, UDLA
- Correo institucional: miguel.pena@udla.edu.ec
- Correo personal: miguel.pena.rodriguez1231@gmail.com
- GitHub: [@Miguezx21](https://github.com/Miguezx21)
