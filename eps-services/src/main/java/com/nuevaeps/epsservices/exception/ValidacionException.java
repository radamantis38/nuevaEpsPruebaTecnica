package com.nuevaeps.epsservices.exception;

import lombok.Getter;

import java.util.Map;

/** Error de validación de reglas de negocio, con el detalle por campo. */
@Getter
public class ValidacionException extends RuntimeException {

    private final Map<String, String> errores;

    public ValidacionException(Map<String, String> errores) {
        super("Datos inválidos");
        this.errores = Map.copyOf(errores);
    }
}
