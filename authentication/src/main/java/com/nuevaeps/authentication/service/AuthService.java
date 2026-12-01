package com.nuevaeps.authentication.service;

import com.nuevaeps.authentication.dto.LoginRequest;
import com.nuevaeps.authentication.dto.LoginResponse;
import com.nuevaeps.authentication.dto.RegisterRequest;
import com.nuevaeps.authentication.dto.UsuarioResponse;
import com.nuevaeps.authentication.entity.Usuario;
import com.nuevaeps.authentication.exception.CredencialesInvalidasException;
import com.nuevaeps.authentication.exception.EmailYaRegistradoException;
import com.nuevaeps.authentication.repository.UsuarioRepository;
import com.nuevaeps.authentication.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailYaRegistradoException(email);
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(CredencialesInvalidasException::new);

        String token = jwtService.generarToken(usuario);
        return new LoginResponse(token, "Bearer", jwtService.expiracionEnSegundos(), UsuarioResponse.from(usuario));
    }
}
