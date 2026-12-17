package com.udla.minicore.repository;

import com.udla.minicore.model.Venta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Persistencia de ventas (parte del Modelo en MVC).
 *
 * FILTRO POR FECHAS: Spring Data JPA lee el nombre del metodo y genera la consulta:
 *   findByFechaBetween(inicio, fin)
 *   -> SELECT * FROM venta WHERE fecha BETWEEN :inicio AND :fin
 * BETWEEN incluye ambos extremos: una venta del dia 'fin' SI entra.
 *
 * @EntityGraph trae el vendedor de cada venta en la misma consulta (JOIN),
 * evitando el problema "N+1" (una consulta extra por cada venta).
 */
public interface VentaRepository extends JpaRepository<Venta, Long> {

    @EntityGraph(attributePaths = "vendedor")
    List<Venta> findByFechaBetweenOrderByFechaAsc(LocalDate inicio, LocalDate fin);
}
