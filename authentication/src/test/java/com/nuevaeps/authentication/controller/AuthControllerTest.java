package com.nuevaeps.authentication.controller;

import com.nuevaeps.authentication.dto.LoginRequest;
import com.nuevaeps.authentication.dto.LoginResponse;
import com.nuevaeps.authentication.dto.RegisterRequest;
import com.nuevaeps.authentication.dto.UsuarioResponse;
import com.nuevaeps.authentication.exception.CredencialesInvalidasException;
import com.nuevaeps.authentication.exception.EmailYaRegistradoException;
import com.nuevaeps.authentication.security.SecurityConfig;
import com.nuevaeps.authentication.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    private static final UsuarioResponse USUARIO =
            new UsuarioResponse(1L, "Ana Pérez", "ana@test.com", LocalDateTime.of(2026, 1, 1, 10, 0));

    private ResultActions postJson(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Nested
    @DisplayName("POST /auth/register")
    class Register {

        @Test
        @DisplayName("201 con el usuario creado y sin exponer la contraseña")
        void registroExitoso() throws Exception {
            when(authService.registrar(any(RegisterRequest.class))).thenReturn(USUARIO);

            postJson("/auth/register", """
                    {"nombre":"Ana Pérez","email":"ana@test.com","password":"Secreta123!"}
                    """)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.nombre").value("Ana Pérez"))
                    .andExpect(jsonPath("$.email").value("ana@test.com"))
                    .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        @DisplayName("400 con el error de cada campo inválido y sin llamar al servicio")
        void datosInvalidos() throws Exception {
            postJson("/auth/register", """
                    {"nombre":"","email":"no-es-correo","password":"123"}
                    """)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.mensaje").value("Datos inválidos"))
                    .andExpect(jsonPath("$.errores.nombre").value("El nombre es obligatorio"))
                    .andExpect(jsonPath("$.errores.email").value("El correo no tiene un formato válido"))
                    .andExpect(jsonPath("$.errores.password").value(
                            "La contraseña debe tener entre 8 y 72 caracteres, una letra mayúscula, una letra minúscula, un carácter especial"));

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("400 si el cuerpo no es un JSON válido")
        void jsonMalformado() throws Exception {
            postJson("/auth/register", "{esto no es json")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.mensaje").value("El cuerpo de la petición no es válido"));

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("409 si el correo ya está registrado")
        void emailDuplicado() throws Exception {
            when(authService.registrar(any(RegisterRequest.class)))
                    .thenThrow(new EmailYaRegistradoException("ana@test.com"));

            postJson("/auth/register", """
                    {"nombre":"Ana","email":"ana@test.com","password":"Secreta123!"}
                    """)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.mensaje").value("Ya existe un usuario registrado con el correo ana@test.com"));
        }
    }

    @Nested
    @DisplayName("POST /auth/login")
    class Login {

        @Test
        @DisplayName("200 con el token y los datos del usuario")
        void loginExitoso() throws Exception {
            when(authService.login(any(LoginRequest.class)))
                    .thenReturn(new LoginResponse("jwt-token", "Bearer", 3600, USUARIO));

            postJson("/auth/login", """
                    {"email":"ana@test.com","password":"secreta123"}
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value("jwt-token"))
                    .andExpect(jsonPath("$.tipo").value("Bearer"))
                    .andExpect(jsonPath("$.expiraEnSegundos").value(3600))
                    .andExpect(jsonPath("$.usuario.email").value("ana@test.com"));
        }

        @Test
        @DisplayName("400 si faltan el correo y la contraseña")
        void camposObligatorios() throws Exception {
            postJson("/auth/login", "{}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.email").value("El correo es obligatorio"))
                    .andExpect(jsonPath("$.errores.password").value("La contraseña es obligatoria"));

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("401 con credenciales incorrectas")
        void credencialesInvalidas() throws Exception {
            when(authService.login(any(LoginRequest.class))).thenThrow(new CredencialesInvalidasException());

            postJson("/auth/login", """
                    {"email":"ana@test.com","password":"incorrecta"}
                    """)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
        }

        @Test
        @DisplayName("500 con mensaje genérico ante un error inesperado")
        void errorInesperado() throws Exception {
            when(authService.login(any(LoginRequest.class))).thenThrow(new RuntimeException("fallo de BD"));

            postJson("/auth/login", """
                    {"email":"ana@test.com","password":"secreta123"}
                    """)
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.mensaje").value("Error interno del servidor"));
        }
    }
}
