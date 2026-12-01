package com.nuevaeps.epsservices.dto;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Criterios de consulta del listado de solicitudes.
 *
 * @param busqueda  texto a buscar en el nombre del medicamento (null = sin filtro)
 * @param orden     campo de ordenamiento
 * @param direccion ascendente o descendente
 */
public record FiltroSolicitudes(String busqueda, OrdenSolicitud orden, Sort.Direction direccion, int page, int size) {

    public FiltroSolicitudes {
        busqueda = (busqueda == null || busqueda.isBlank()) ? null : busqueda.trim();
        orden = orden == null ? OrdenSolicitud.FECHA : orden;
        direccion = direccion == null ? Sort.Direction.DESC : direccion;
    }

    public boolean tieneBusqueda() {
        return busqueda != null;
    }

    /** Orden principal más desempates estables (fecha y id) para que la paginación sea determinista. */
    public Pageable pageable() {
        Sort sort = Sort.by(direccion, orden.propiedad());
        if (orden != OrdenSolicitud.FECHA) {
            sort = sort.and(Sort.by(Sort.Direction.DESC, OrdenSolicitud.FECHA.propiedad()));
        }
        sort = sort.and(Sort.by(orden == OrdenSolicitud.FECHA ? direccion : Sort.Direction.DESC, "id"));
        return PageRequest.of(page, size, sort);
    }
}
