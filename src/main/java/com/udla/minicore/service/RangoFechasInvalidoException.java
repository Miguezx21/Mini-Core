package com.udla.minicore.service;

/** Se lanza cuando la fecha de inicio es posterior a la fecha de fin. */
public class RangoFechasInvalidoException extends RuntimeException {

    public RangoFechasInvalidoException() {
        super("La fecha de inicio no puede ser posterior a la fecha de fin.");
    }
}
