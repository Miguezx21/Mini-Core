package com.udla.minicore.service;

import com.udla.minicore.model.Regla;
import com.udla.minicore.model.Vendedor;
import com.udla.minicore.model.Venta;
import com.udla.minicore.repository.ReglaRepository;
import com.udla.minicore.repository.VendedorRepository;
import com.udla.minicore.repository.VentaRepository;
import com.udla.minicore.service.impl.ComisionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Pruebas unitarias del mini-core, con repositorios falsos (Mockito): no usan base de datos. */
class ComisionServiceImplTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 1, 1);
    private static final LocalDate FIN = LocalDate.of(2026, 1, 31);

    private final VendedorRepository vendedores = mock(VendedorRepository.class);
    private final VentaRepository ventas = mock(VentaRepository.class);
    private final ReglaRepository reglas = mock(ReglaRepository.class);
    private final ComisionService servicio = new ComisionServiceImpl(vendedores, ventas, reglas);

    private Vendedor ana;
    private Vendedor luis;

    @BeforeEach
    void preparar() {
        ana = vendedor(1L, "Ana");
        luis = vendedor(2L, "Luis");
        when(vendedores.findAllByOrderByNombreAsc()).thenReturn(List.of(ana, luis));
        // Ordenadas de mayor a menor, como las devuelve el repositorio real.
        when(reglas.findAllByOrderByMontoMinimoDesc()).thenReturn(List.of(
                new Regla("Oro", bd("2000"), bd("8")),
                new Regla("Plata", bd("1000"), bd("5")),
                new Regla("Bronce", bd("500"), bd("3"))));
    }

    @Test
    void aplicaLaReglaMasAltaQueAlcanzaElTotal() {
        when(ventas.findByFechaBetweenOrderByFechaAsc(INICIO, FIN)).thenReturn(List.of(
                new Venta(INICIO, bd("800"), ana),
                new Venta(FIN, bd("400"), ana)));   // total 1200 -> Plata (5 %)

        ComisionVendedor filaAna = servicio.calcularComisiones(INICIO, FIN).comisiones().get(0);

        assertThat(filaAna.totalVendido()).isEqualByComparingTo("1200");
        assertThat(filaAna.reglaAplicada()).isEqualTo("Plata");
        assertThat(filaAna.comision()).isEqualByComparingTo("60.00");
    }

    @Test
    void elMontoExactoDelMinimoSiAlcanzaLaRegla() {
        when(ventas.findByFechaBetweenOrderByFechaAsc(INICIO, FIN))
                .thenReturn(List.of(new Venta(INICIO, bd("2000"), ana)));

        ComisionVendedor filaAna = servicio.calcularComisiones(INICIO, FIN).comisiones().get(0);

        assertThat(filaAna.reglaAplicada()).isEqualTo("Oro");
        assertThat(filaAna.comision()).isEqualByComparingTo("160.00");
    }

    @Test
    void vendedorSinVentasOBajoElMinimoNoCobraComision() {
        when(ventas.findByFechaBetweenOrderByFechaAsc(INICIO, FIN))
                .thenReturn(List.of(new Venta(INICIO, bd("499.99"), ana)));

        ReporteComisiones reporte = servicio.calcularComisiones(INICIO, FIN);

        ComisionVendedor filaAna = reporte.comisiones().get(0);
        ComisionVendedor filaLuis = reporte.comisiones().get(1);
        assertThat(filaAna.reglaAplicada()).isNull();
        assertThat(filaAna.comision()).isEqualByComparingTo("0");
        assertThat(filaLuis.numeroVentas()).isZero();
        assertThat(filaLuis.totalVendido()).isEqualByComparingTo("0");
    }

    @Test
    void calculaLosTotalesGenerales() {
        when(ventas.findByFechaBetweenOrderByFechaAsc(INICIO, FIN)).thenReturn(List.of(
                new Venta(INICIO, bd("1000"), ana),    // Plata 5 % -> 50
                new Venta(INICIO, bd("600"), luis)));  // Bronce 3 % -> 18

        ReporteComisiones reporte = servicio.calcularComisiones(INICIO, FIN);

        assertThat(reporte.totalVendido()).isEqualByComparingTo("1600");
        assertThat(reporte.totalComisiones()).isEqualByComparingTo("68");
    }

    @Test
    void rechazaUnRangoDeFechasInvertido() {
        assertThatThrownBy(() -> servicio.calcularComisiones(FIN, INICIO))
                .isInstanceOf(RangoFechasInvalidoException.class);
        verifyNoInteractions(ventas);
    }

    private static Vendedor vendedor(Long id, String nombre) {
        Vendedor v = new Vendedor(nombre);
        ReflectionTestUtils.setField(v, "id", id);
        return v;
    }

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }
}
