package com.nuevaeps.authentication.validation;

import com.nuevaeps.authentication.dto.RegisterRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordSeguraValidatorTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private static List<String> erroresPassword(String password) {
        return validator.validate(new RegisterRequest("Ana", "ana@test.com", password)).stream()
                .filter(v -> v.getPropertyPath().toString().equals("password"))
                .map(ConstraintViolation::getMessage)
                .toList();
    }

    @ParameterizedTest(name = "\"{0}\" es válida")
    @ValueSource(strings = {"Secreta123!", "Abcdef1#", "Ñandú2026*", "P@ssw0rd-Muy-Larga-Pero-Valida"})
    @DisplayName("acepta contraseñas que cumplen todas las reglas")
    void aceptaContrasenasValidas(String password) {
        assertThat(erroresPassword(password)).isEmpty();
    }

    @ParameterizedTest(name = "\"{0}\" → falta: {1}")
    @CsvSource(delimiter = '|', value = {
            "Ab1!       | entre 8 y 72 caracteres",
            "secreta123!| una letra mayúscula",
            "SECRETA123!| una letra minúscula",
            "Secretaaa! | un número",
            "Secreta1234| un carácter especial",
            "Secreta 12!| ningún espacio",
    })
    @DisplayName("indica la regla que no se cumple")
    void indicaReglaIncumplida(String password, String faltante) {
        assertThat(erroresPassword(password.strip()))
                .singleElement()
                .asString()
                .startsWith("La contraseña debe tener")
                .contains(faltante);
    }

    @Test
    @DisplayName("rechaza contraseñas de más de 72 caracteres (límite de BCrypt)")
    void rechazaDemasiadoLarga() {
        assertThat(erroresPassword("Aa1!" + "x".repeat(69)))
                .singleElement().asString().contains("entre 8 y 72 caracteres");
    }

    @Test
    @DisplayName("lista todas las reglas incumplidas en un solo mensaje")
    void listaTodasLasReglas() {
        assertThat(erroresPassword("abc")).containsExactly(
                "La contraseña debe tener entre 8 y 72 caracteres, una letra mayúscula, un número, un carácter especial");
    }

    @Test
    @DisplayName("una contraseña vacía solo reporta que es obligatoria")
    void vaciaSoloObligatoria() {
        assertThat(erroresPassword("")).containsExactly("La contraseña es obligatoria");
    }
}
