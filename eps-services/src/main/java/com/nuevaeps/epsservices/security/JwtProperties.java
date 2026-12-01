package com.nuevaeps.epsservices.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param secret clave HMAC compartida con el módulo de autenticación (mínimo 32 caracteres)
 * @param issuer emisor esperado en el claim "iss"
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, String issuer) {
}
