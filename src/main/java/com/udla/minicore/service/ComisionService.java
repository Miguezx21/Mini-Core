package com.udla.minicore.service;

import com.udla.minicore.model.Regla;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato del mini-core. El controller depende de esta interfaz, no de la
 * implementacion (principio de inversion de dependencias).
 */
public interface ComisionService {

    /** Filtra las ventas entre las dos fechas (inclusive) y calcula la comision de cada vendedor. */
    ReporteComisiones calcularComisiones(LocalDate fechaInicio, LocalDate fechaFin);

    /** Reglas vigentes, para mostrarlas en pantalla. */
    List<Regla> listarReglas();
}
