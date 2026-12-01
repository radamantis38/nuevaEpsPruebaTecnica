package com.nuevaeps.authentication.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param secret            clave HMAC compartida con eps-services (mínimo 32 caracteres)
 * @param expirationMinutes vigencia del token
 * @param issuer            emisor que se escribe en el claim "iss"
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, long expirationMinutes, String issuer) {
}
