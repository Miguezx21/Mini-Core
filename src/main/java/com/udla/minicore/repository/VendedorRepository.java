package com.udla.minicore.repository;

import com.udla.minicore.model.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Persistencia de vendedores (parte del Modelo en MVC). */
public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    List<Vendedor> findAllByOrderByNombreAsc();
}
