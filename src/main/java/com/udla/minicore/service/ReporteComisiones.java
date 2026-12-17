package com.udla.minicore.service;

import com.udla.minicore.model.Venta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Resultado completo del mini-core para un rango de fechas:
 * comision por vendedor, ventas filtradas (detalle) y totales generales.
 */
public record ReporteComisiones(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<ComisionVendedor> comisiones,
        List<Venta> ventasDelRango,
        BigDecimal totalVendido,
        BigDecimal totalComisiones) {
}
