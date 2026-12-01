package com.nuevaeps.authentication.security;

import com.nuevaeps.authentication.entity.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "clave-de-pruebas-con-mas-de-32-caracteres";

    private static NimbusJwtDecoder decoder(String secret) {
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private static Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(7L);
        usuario.setNombre("Ana Pérez");
        usuario.setEmail("ana@test.com");
        return usuario;
    }

    @Test
    @DisplayName("genera un token firmado con los claims del usuario y la expiración configurada")
    void generaTokenConClaims() {
        JwtService service = new JwtService(new JwtProperties(SECRET, 60, "eps-authentication"));

        Jwt jwt = decoder(SECRET).decode(service.generarToken(usuario()));

        assertThat(jwt.getSubject()).isEqualTo("ana@test.com");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("eps-authentication");
        assertThat(jwt.getClaimAsString("nombre")).isEqualTo("Ana Pérez");
        assertThat(((Number) jwt.getClaim("userId")).longValue()).isEqualTo(7L);
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(60));
        assertThat(service.expiracionEnSegundos()).isEqualTo(3600);
    }

    @Test
    @DisplayName("un token firmado con otra clave no se puede validar")
    void tokenNoValidaConOtraClave() {
        JwtService service = new JwtService(new JwtProperties(SECRET, 60, "eps-authentication"));
        String token = service.generarToken(usuario());

        assertThatThrownBy(() -> decoder("otra-clave-distinta-tambien-de-32-caracteres").decode(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("rechaza claves de menos de 32 caracteres")
    void rechazaClaveCorta() {
        assertThatThrownBy(() -> new JwtService(new JwtProperties("corta", 60, "eps-authentication")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32");
    }
}
