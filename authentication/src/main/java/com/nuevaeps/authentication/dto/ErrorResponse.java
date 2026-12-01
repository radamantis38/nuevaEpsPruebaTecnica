package com.nuevaeps.authentication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String mensaje,
        Map<String, String> errores
) {
    public static ErrorResponse of(int status, String mensaje) {
        return new ErrorResponse(LocalDateTime.now(), status, mensaje, null);
    }

    public static ErrorResponse of(int status, String mensaje, Map<String, String> errores) {
        return new ErrorResponse(LocalDateTime.now(), status, mensaje, errores);
    }
}
