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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String EMAIL = "ana@test.com";
    private static final String PASSWORD = "secreta123";
    private static final String HASH = "$2a$10$hashDePrueba";

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private static Usuario usuarioGuardado() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Ana Pérez");
        usuario.setEmail(EMAIL);
        usuario.setPassword(HASH);
        usuario.setFechaCreacion(LocalDateTime.of(2026, 1, 1, 10, 0));
        return usuario;
    }

    @Nested
    @DisplayName("registrar")
    class Registrar {

        @Test
        @DisplayName("guarda el usuario con la contraseña cifrada y los datos normalizados")
        void registraUsuarioNuevo() {
            RegisterRequest request = new RegisterRequest("  Ana Pérez ", "  ANA@Test.com ", PASSWORD);
            when(usuarioRepository.existsByEmailIgnoreCase(EMAIL)).thenReturn(false);
            when(passwordEncoder.encode(PASSWORD)).thenReturn(HASH);
            when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
                Usuario u = inv.getArgument(0);
                u.setId(1L);
                u.setFechaCreacion(LocalDateTime.of(2026, 1, 1, 10, 0));
                return u;
            });

            UsuarioResponse response = authService.registrar(request);

            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(usuarioRepository).save(captor.capture());
            Usuario guardado = captor.getValue();
            assertThat(guardado.getNombre()).isEqualTo("Ana Pérez");
            assertThat(guardado.getEmail()).isEqualTo(EMAIL);
            assertThat(guardado.getPassword()).isEqualTo(HASH).isNotEqualTo(PASSWORD);

            assertThat(response.id()).isEqualTo(1L);
            assertThat(response.nombre()).isEqualTo("Ana Pérez");
            assertThat(response.email()).isEqualTo(EMAIL);
            assertThat(response.fechaCreacion()).isNotNull();
        }

        @Test
        @DisplayName("lanza EmailYaRegistradoException si el correo ya existe y no guarda nada")
        void rechazaEmailDuplicado() {
            RegisterRequest request = new RegisterRequest("Ana", EMAIL, PASSWORD);
            when(usuarioRepository.existsByEmailIgnoreCase(EMAIL)).thenReturn(true);

            assertThatThrownBy(() -> authService.registrar(request))
                    .isInstanceOf(EmailYaRegistradoException.class)
                    .hasMessageContaining(EMAIL);

            verify(passwordEncoder, never()).encode(anyString());
            verify(usuarioRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("devuelve el token y los datos del usuario con credenciales válidas")
        void loginExitoso() {
            Usuario usuario = usuarioGuardado();
            when(usuarioRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(usuario));
            when(passwordEncoder.matches(PASSWORD, HASH)).thenReturn(true);
            when(jwtService.generarToken(usuario)).thenReturn("jwt-token");
            when(jwtService.expiracionEnSegundos()).thenReturn(3600L);

            LoginResponse response = authService.login(new LoginRequest(" " + EMAIL + " ", PASSWORD));

            assertThat(response.token()).isEqualTo("jwt-token");
            assertThat(response.tipo()).isEqualTo("Bearer");
            assertThat(response.expiraEnSegundos()).isEqualTo(3600L);
            assertThat(response.usuario().id()).isEqualTo(1L);
            assertThat(response.usuario().email()).isEqualTo(EMAIL);
        }

        @Test
        @DisplayName("lanza CredencialesInvalidasException si el usuario no existe")
        void usuarioNoExiste() {
            when(usuarioRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(new LoginRequest(EMAIL, PASSWORD)))
                    .isInstanceOf(CredencialesInvalidasException.class);

            verify(passwordEncoder, never()).matches(anyString(), anyString());
            verify(jwtService, never()).generarToken(any());
        }

        @Test
        @DisplayName("lanza CredencialesInvalidasException si la contraseña no coincide")
        void passwordIncorrecta() {
            when(usuarioRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(usuarioGuardado()));
            when(passwordEncoder.matches("otraClave1", HASH)).thenReturn(false);

            assertThatThrownBy(() -> authService.login(new LoginRequest(EMAIL, "otraClave1")))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage("Correo o contraseña incorrectos");

            verify(jwtService, never()).generarToken(any());
        }
    }
}
