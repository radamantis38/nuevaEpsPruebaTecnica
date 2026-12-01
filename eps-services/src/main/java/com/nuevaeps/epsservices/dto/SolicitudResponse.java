package com.nuevaeps.epsservices.dto;

import com.nuevaeps.epsservices.entity.Solicitud;

import java.time.LocalDateTime;

public record SolicitudResponse(
        Long id,
        MedicamentoResponse medicamento,
        String numeroOrden,
        String direccion,
        String telefono,
        String correo,
        LocalDateTime fechaCreacion
) {
    public static SolicitudResponse from(Solicitud s) {
        return new SolicitudResponse(
                s.getId(),
                MedicamentoResponse.from(s.getMedicamento()),
                s.getNumeroOrden(),
                s.getDireccion(),
                s.getTelefono(),
                s.getCorreo(),
                s.getFechaCreacion());
    }
}
