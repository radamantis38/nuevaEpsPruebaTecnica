package com.nuevaeps.epsservices.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Los campos numeroOrden, direccion, telefono y correo son opcionales a nivel de formato;
 * su obligatoriedad depende del tipo de medicamento (NO POS) y se valida en el servicio.
 */
public record SolicitudRequest(
        @NotNull(message = "Debe seleccionar un medicamento")
        @Positive(message = "El medicamento no es válido")
        Long medicamentoId,

        @Size(max = 50, message = "El número de orden no puede superar 50 caracteres")
        String numeroOrden,

        @Size(max = 200, message = "La dirección no puede superar 200 caracteres")
        String direccion,

        @Pattern(regexp = "^(\\+?\\d{7,15})?$", message = "El teléfono debe tener entre 7 y 15 dígitos (puede iniciar con +)")
        String telefono,

        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 150, message = "El correo no puede superar 150 caracteres")
        String correo
) {
}
