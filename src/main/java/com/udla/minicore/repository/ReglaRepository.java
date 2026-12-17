package com.udla.minicore.repository;

import com.udla.minicore.model.Regla;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistencia de reglas de comision (parte del Modelo en MVC).
 * Se devuelven ordenadas de MAYOR a menor monto minimo: asi la primera regla
 * que aplique a un total es siempre la mas alta que ese vendedor alcanzo.
 */
public interface ReglaRepository extends JpaRepository<Regla, Long> {

    List<Regla> findAllByOrderByMontoMinimoDesc();
}
