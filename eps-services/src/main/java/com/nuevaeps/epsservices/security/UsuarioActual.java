package com.nuevaeps.epsservices.security;

import org.springframework.security.oauth2.jwt.Jwt;

/** Datos del usuario autenticado, extraídos del JWT emitido por el módulo de autenticación. */
public record UsuarioActual(Long id, String email, String nombre) {

    public static UsuarioActual from(Jwt jwt) {
        Object userId = jwt.getClaim("userId");
        if (!(userId instanceof Number numero)) {
            throw new IllegalArgumentException("El token no contiene el claim userId");
        }
        return new UsuarioActual(numero.longValue(), jwt.getSubject(), jwt.getClaimAsString("nombre"));
    }
}
