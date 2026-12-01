package com.nuevaeps.epsservices.dto;

import java.util.Locale;

/** Campos por los que se puede ordenar el listado de solicitudes (lista blanca). */
public enum OrdenSolicitud {
    FECHA("fechaCreacion"),
    MEDICAMENTO("medicamento.nombre"),
    TIPO("medicamento.tipo");

    private final String propiedad;

    OrdenSolicitud(String propiedad) {
        this.propiedad = propiedad;
    }

    public String propiedad() {
        return propiedad;
    }

    public static OrdenSolicitud from(String valor) {
        return valueOf(valor.trim().toUpperCase(Locale.ROOT));
    }
}
