package com.udla.minicore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * MODELO (M de MVC) - tabla "regla".
 *
 * Cada regla dice: "si el total vendido en el rango es mayor o igual a
 * montoMinimo, la comision es porcentaje % del total".
 * Ejemplo: montoMinimo = 1000, porcentaje = 5  ->  >= $1000 cobra 5 %.
 */
@Entity
@Table(name = "regla")
public class Regla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String nombre;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "monto_minimo", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoMinimo;

    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentaje;

    protected Regla() {
        // Constructor vacio exigido por JPA.
    }

    public Regla(String nombre, BigDecimal montoMinimo, BigDecimal porcentaje) {
        this.nombre = nombre;
        this.montoMinimo = montoMinimo;
        this.porcentaje = porcentaje;
    }

    /** true si el total vendido alcanza el minimo de esta regla. */
    public boolean aplicaA(BigDecimal totalVendido) {
        return totalVendido.compareTo(montoMinimo) >= 0;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getMontoMinimo() {
        return montoMinimo;
    }

    public BigDecimal getPorcentaje() {
        return porcentaje;
    }
}
