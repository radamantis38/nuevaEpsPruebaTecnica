package com.nuevaeps.authentication.dto;

import com.nuevaeps.authentication.entity.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(Long id, String nombre, String email, LocalDateTime fechaCreacion) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getFechaCreacion());
    }
}
