package com.udla.minicore.config;

import com.udla.minicore.model.Regla;
import com.udla.minicore.model.Vendedor;
import com.udla.minicore.model.Venta;
import com.udla.minicore.repository.ReglaRepository;
import com.udla.minicore.repository.VendedorRepository;
import com.udla.minicore.repository.VentaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Carga datos de demostracion la PRIMERA vez que arranca la aplicacion
 * (si la tabla vendedor esta vacia). Asi el proyecto desplegado tiene
 * datos para probar el filtro sin insertar nada a mano.
 *
 * Las ventas estan entre enero y marzo de 2026: prueba por ejemplo
 * 2026-01-01 a 2026-01-31, o 2026-01-01 a 2026-03-31.
 */
@Configuration
@Profile("!test")
public class CargadorDatosDemo {

    @Bean
    CommandLineRunner cargarDatos(VendedorRepository vendedores,
                                  VentaRepository ventas,
                                  ReglaRepository reglas) {
        return args -> {
            if (vendedores.count() > 0) {
                return;
            }

            reglas.saveAll(List.of(
                    new Regla("Bronce", dinero("500"), dinero("3")),
                    new Regla("Plata", dinero("1000"), dinero("5")),
                    new Regla("Oro", dinero("2000"), dinero("8"))));

            Vendedor ana = vendedores.save(new Vendedor("Ana Torres"));
            Vendedor luis = vendedores.save(new Vendedor("Luis Mora"));
            Vendedor carla = vendedores.save(new Vendedor("Carla Ruiz"));
            Vendedor diego = vendedores.save(new Vendedor("Diego Vega"));

            ventas.saveAll(List.of(
                    // Enero
                    new Venta(fecha(2026, 1, 5), dinero("800.00"), ana),
                    new Venta(fecha(2026, 1, 12), dinero("450.50"), ana),
                    new Venta(fecha(2026, 1, 20), dinero("1200.00"), luis),
                    new Venta(fecha(2026, 1, 31), dinero("300.00"), carla),
                    new Venta(fecha(2026, 1, 15), dinero("150.00"), diego),
                    // Febrero
                    new Venta(fecha(2026, 2, 3), dinero("950.00"), ana),
                    new Venta(fecha(2026, 2, 10), dinero("620.00"), carla),
                    new Venta(fecha(2026, 2, 14), dinero("1500.00"), luis),
                    new Venta(fecha(2026, 2, 28), dinero("410.00"), carla),
                    // Marzo
                    new Venta(fecha(2026, 3, 2), dinero("2100.00"), carla),
                    new Venta(fecha(2026, 3, 9), dinero("300.00"), luis),
                    new Venta(fecha(2026, 3, 18), dinero("700.00"), ana),
                    new Venta(fecha(2026, 3, 25), dinero("550.00"), diego),
                    new Venta(fecha(2026, 3, 31), dinero("980.00"), luis)));
        };
    }

    private static BigDecimal dinero(String valor) {
        return new BigDecimal(valor);
    }

    private static LocalDate fecha(int anio, int mes, int dia) {
        return LocalDate.of(anio, mes, dia);
    }
}
