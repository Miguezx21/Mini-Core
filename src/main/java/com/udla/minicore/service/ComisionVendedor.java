package com.udla.minicore.service;

import java.math.BigDecimal;

/**
 * Fila del resultado del mini-core: lo que la vista muestra por cada vendedor.
 * Es un 'record' (Java 16+): clase inmutable de solo datos, sin boilerplate.
 *
 * reglaAplicada y porcentaje son null cuando el vendedor no alcanzo ninguna regla.
 */
public record ComisionVendedor(
        String vendedor,
        int numeroVentas,
        BigDecimal totalVendido,
        String reglaAplicada,
        BigDecimal porcentaje,
        BigDecimal comision) {
}
