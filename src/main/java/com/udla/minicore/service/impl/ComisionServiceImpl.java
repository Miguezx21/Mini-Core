package com.udla.minicore.service.impl;

import com.udla.minicore.model.Regla;
import com.udla.minicore.model.Vendedor;
import com.udla.minicore.model.Venta;
import com.udla.minicore.repository.ReglaRepository;
import com.udla.minicore.repository.VendedorRepository;
import com.udla.minicore.repository.VentaRepository;
import com.udla.minicore.service.ComisionService;
import com.udla.minicore.service.ComisionVendedor;
import com.udla.minicore.service.RangoFechasInvalidoException;
import com.udla.minicore.service.ReporteComisiones;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MINI-CORE: aqui vive toda la logica de negocio (Fat Service, Skinny Controller).
 *
 * Algoritmo:
 *   1. Validar que fechaInicio <= fechaFin.
 *   2. Traer de la BD solo las ventas dentro del rango (filtro en SQL, no en memoria).
 *   3. Agrupar esas ventas por vendedor y sumar sus montos.
 *   4. Para cada vendedor, buscar la regla MAS ALTA cuyo monto minimo alcanzo.
 *   5. comision = totalVendido * porcentaje / 100   (redondeado a 2 decimales).
 */
@Service
@Transactional(readOnly = true)
public class ComisionServiceImpl implements ComisionService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final VendedorRepository vendedorRepository;
    private final VentaRepository ventaRepository;
    private final ReglaRepository reglaRepository;

    // Inyeccion por constructor: campos final y facil de probar con mocks.
    public ComisionServiceImpl(VendedorRepository vendedorRepository,
                               VentaRepository ventaRepository,
                               ReglaRepository reglaRepository) {
        this.vendedorRepository = vendedorRepository;
        this.ventaRepository = ventaRepository;
        this.reglaRepository = reglaRepository;
    }

    @Override
    public ReporteComisiones calcularComisiones(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio.isAfter(fechaFin)) {
            throw new RangoFechasInvalidoException();
        }

        // Paso 2: filtro por fechas en la base de datos.
        List<Venta> ventas = ventaRepository.findByFechaBetweenOrderByFechaAsc(fechaInicio, fechaFin);

        // Paso 3: agrupar por id de vendedor.
        Map<Long, List<Venta>> ventasPorVendedor = ventas.stream()
                .collect(Collectors.groupingBy(venta -> venta.getVendedor().getId()));

        // Reglas de mayor a menor: la primera que aplique es la mas alta alcanzada.
        List<Regla> reglas = reglaRepository.findAllByOrderByMontoMinimoDesc();

        // Se recorren TODOS los vendedores: quien no vendio aparece con $0 (dato util para el negocio).
        List<ComisionVendedor> comisiones = vendedorRepository.findAllByOrderByNombreAsc().stream()
                .map(vendedor -> calcularParaVendedor(
                        vendedor, ventasPorVendedor.getOrDefault(vendedor.getId(), List.of()), reglas))
                .toList();

        return new ReporteComisiones(
                fechaInicio,
                fechaFin,
                comisiones,
                ventas,
                sumar(comisiones.stream().map(ComisionVendedor::totalVendido).toList()),
                sumar(comisiones.stream().map(ComisionVendedor::comision).toList()));
    }

    @Override
    public List<Regla> listarReglas() {
        return reglaRepository.findAllByOrderByMontoMinimoDesc();
    }

    private ComisionVendedor calcularParaVendedor(Vendedor vendedor, List<Venta> ventas, List<Regla> reglas) {
        BigDecimal total = sumar(ventas.stream().map(Venta::getMonto).toList());

        // Paso 4: primera regla (la mas alta) cuyo minimo alcanza el total.
        Optional<Regla> regla = reglas.stream()
                .filter(r -> r.aplicaA(total))
                .findFirst();

        // Paso 5: calcular la comision (0 si no alcanzo ninguna regla).
        BigDecimal comision = regla
                .map(r -> total.multiply(r.getPorcentaje()).divide(CIEN, 2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO.setScale(2));

        return new ComisionVendedor(
                vendedor.getNombre(),
                ventas.size(),
                total,
                regla.map(Regla::getNombre).orElse(null),
                regla.map(Regla::getPorcentaje).orElse(null),
                comision);
    }

    private static BigDecimal sumar(List<BigDecimal> valores) {
        return valores.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
