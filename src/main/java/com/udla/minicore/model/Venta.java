package com.udla.minicore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MODELO (M de MVC) - tabla "venta".
 * Cada venta pertenece a UN vendedor (N:1) -> columna vendedor_id (llave foranea).
 *
 * Se usa BigDecimal para el dinero: double tiene errores de redondeo
 * (0.1 + 0.2 = 0.30000000000000004), inaceptable para calcular comisiones.
 * Se usa LocalDate (sin hora) porque el filtro es por dias: asi una venta del
 * ultimo dia del rango siempre entra, sin importar la hora.
 */
@Entity
@Table(name = "venta")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendedor_id", nullable = false)
    private Vendedor vendedor;

    protected Venta() {
        // Constructor vacio exigido por JPA.
    }

    public Venta(LocalDate fecha, BigDecimal monto, Vendedor vendedor) {
        this.fecha = fecha;
        this.monto = monto;
        this.vendedor = vendedor;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public Vendedor getVendedor() {
        return vendedor;
    }
}
