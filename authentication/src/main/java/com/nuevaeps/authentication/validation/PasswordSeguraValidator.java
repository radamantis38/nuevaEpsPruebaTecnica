package com.nuevaeps.authentication.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.List;

public class PasswordSeguraValidator implements ConstraintValidator<PasswordSegura, String> {

    static final int MIN = 8;
    static final int MAX = 72;

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isBlank()) {
            return true;
        }

        List<String> faltantes = new ArrayList<>();
        if (password.length() < MIN || password.length() > MAX) {
            faltantes.add("entre " + MIN + " y " + MAX + " caracteres");
        }
        if (password.chars().noneMatch(Character::isUpperCase)) {
            faltantes.add("una letra mayúscula");
        }
        if (password.chars().noneMatch(Character::isLowerCase)) {
            faltantes.add("una letra minúscula");
        }
        if (password.chars().noneMatch(Character::isDigit)) {
            faltantes.add("un número");
        }
        if (password.chars().allMatch(Character::isLetterOrDigit)) {
            faltantes.add("un carácter especial");
        }
        if (password.chars().anyMatch(Character::isWhitespace)) {
            faltantes.add("ningún espacio");
        }

        if (faltantes.isEmpty()) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("La contraseña debe tener " + String.join(", ", faltantes))
                .addConstraintViolation();
        return false;
    }
}
