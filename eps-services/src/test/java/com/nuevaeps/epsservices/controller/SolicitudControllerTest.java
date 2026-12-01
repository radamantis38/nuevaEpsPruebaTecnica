package com.nuevaeps.epsservices.controller;

import com.nuevaeps.epsservices.TestData;
import com.nuevaeps.epsservices.dto.FiltroSolicitudes;
import com.nuevaeps.epsservices.dto.MedicamentoResponse;
import com.nuevaeps.epsservices.dto.OrdenSolicitud;
import com.nuevaeps.epsservices.dto.PageResponse;
import com.nuevaeps.epsservices.dto.SolicitudRequest;
import com.nuevaeps.epsservices.dto.SolicitudResponse;
import com.nuevaeps.epsservices.exception.RecursoNoEncontradoException;
import com.nuevaeps.epsservices.exception.ValidacionException;
import com.nuevaeps.epsservices.security.JsonAuthenticationEntryPoint;
import com.nuevaeps.epsservices.security.SecurityConfig;
import com.nuevaeps.epsservices.service.MedicamentoService;
import com.nuevaeps.epsservices.service.SolicitudService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({SolicitudController.class, MedicamentoController.class})
@Import({SecurityConfig.class, JsonAuthenticationEntryPoint.class})
class SolicitudControllerTest {

    private static final long USUARIO_ID = 7L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SolicitudService solicitudService;

    @MockitoBean
    private MedicamentoService medicamentoService;

    /** Simula un JWT válido emitido por el módulo de autenticación. */
    private static RequestPostProcessor usuarioAutenticado() {
        return jwt().jwt(j -> j.subject("ana@test.com").claim("userId", USUARIO_ID).claim("nombre", "Ana"));
    }

    private static SolicitudResponse respuestaNoPos() {
        return new SolicitudResponse(50L, MedicamentoResponse.from(TestData.noPos()),
                "ORD-1", "Calle 1", "3001234567", "ana@test.com", LocalDateTime.of(2026, 1, 1, 10, 0));
    }

    @Nested
    @DisplayName("Seguridad")
    class Seguridad {

        @Test
        @DisplayName("401 en JSON si no se envía token")
        void sinToken() throws Exception {
            mockMvc.perform(get("/solicitudes"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string("WWW-Authenticate", "Bearer"))
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.mensaje").exists());

            verifyNoInteractions(solicitudService);
        }

        @Test
        @DisplayName("401 si el token no es válido")
        void tokenInvalido() throws Exception {
            mockMvc.perform(get("/medicamentos").header("Authorization", "Bearer token-falso"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));

            verifyNoInteractions(medicamentoService);
        }
    }

    @Nested
    @DisplayName("GET /medicamentos")
    class Medicamentos {

        @Test
        @DisplayName("200 con el listado de medicamentos")
        void listar() throws Exception {
            when(medicamentoService.listar()).thenReturn(List.of(
                    MedicamentoResponse.from(TestData.pos()), MedicamentoResponse.from(TestData.noPos())));

            mockMvc.perform(get("/medicamentos").with(usuarioAutenticado()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].tipo").value("POS"))
                    .andExpect(jsonPath("$[1].tipo").value("NO_POS"));
        }
    }

    @Nested
    @DisplayName("POST /solicitudes")
    class Crear {

        @Test
        @DisplayName("201 y la solicitud se asocia al usuario del token")
        void creaSolicitud() throws Exception {
            when(solicitudService.crear(any(SolicitudRequest.class), eq(USUARIO_ID))).thenReturn(respuestaNoPos());

            mockMvc.perform(post("/solicitudes").with(usuarioAutenticado())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"medicamentoId":101,"numeroOrden":"ORD-1","direccion":"Calle 1",
                                     "telefono":"3001234567","correo":"ana@test.com"}
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(50))
                    .andExpect(jsonPath("$.medicamento.tipo").value("NO_POS"))
                    .andExpect(jsonPath("$.numeroOrden").value("ORD-1"));

            verify(solicitudService).crear(any(SolicitudRequest.class), eq(USUARIO_ID));
        }

        @Test
        @DisplayName("400 si no se selecciona medicamento o los formatos son inválidos")
        void formatoInvalido() throws Exception {
            mockMvc.perform(post("/solicitudes").with(usuarioAutenticado())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"telefono":"abc","correo":"no-es-correo"}
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.mensaje").value("Datos inválidos"))
                    .andExpect(jsonPath("$.errores.medicamentoId").value("Debe seleccionar un medicamento"))
                    .andExpect(jsonPath("$.errores.telefono").exists())
                    .andExpect(jsonPath("$.errores.correo").value("El correo no tiene un formato válido"));

            verifyNoInteractions(solicitudService);
        }

        @Test
        @DisplayName("400 con los campos faltantes cuando el medicamento es NO POS")
        void noPosSinDatos() throws Exception {
            when(solicitudService.crear(any(SolicitudRequest.class), eq(USUARIO_ID)))
                    .thenThrow(new ValidacionException(Map.of("numeroOrden", "El número de orden es obligatorio para medicamentos NO POS")));

            mockMvc.perform(post("/solicitudes").with(usuarioAutenticado())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"medicamentoId\":101}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.numeroOrden").value("El número de orden es obligatorio para medicamentos NO POS"));
        }

        @Test
        @DisplayName("404 si el medicamento no existe")
        void medicamentoNoExiste() throws Exception {
            when(solicitudService.crear(any(SolicitudRequest.class), eq(USUARIO_ID)))
                    .thenThrow(new RecursoNoEncontradoException("No existe el medicamento con id 999"));

            mockMvc.perform(post("/solicitudes").with(usuarioAutenticado())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"medicamentoId\":999}"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.mensaje").value("No existe el medicamento con id 999"));
        }
    }

    @Nested
    @DisplayName("GET /solicitudes")
    class Listar {

        @Test
        @DisplayName("200 con la página solicitada del usuario autenticado")
        void listaPaginada() throws Exception {
            when(solicitudService.listarPorUsuario(USUARIO_ID, new FiltroSolicitudes(null, OrdenSolicitud.FECHA, Sort.Direction.DESC, 1, 5)))
                    .thenReturn(new PageResponse<>(List.of(respuestaNoPos()), 1, 5, 6, 2, false, true));

            mockMvc.perform(get("/solicitudes").param("page", "1").param("size", "5").with(usuarioAutenticado()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(50))
                    .andExpect(jsonPath("$.page").value(1))
                    .andExpect(jsonPath("$.totalElements").value(6))
                    .andExpect(jsonPath("$.totalPages").value(2))
                    .andExpect(jsonPath("$.last").value(true));
        }

        @Test
        @DisplayName("por defecto: página 0, 10 por página, más recientes primero y sin búsqueda")
        void valoresPorDefecto() throws Exception {
            when(solicitudService.listarPorUsuario(eq(USUARIO_ID), any(FiltroSolicitudes.class)))
                    .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0, true, true));

            mockMvc.perform(get("/solicitudes").with(usuarioAutenticado()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isEmpty());

            verify(solicitudService).listarPorUsuario(USUARIO_ID,
                    new FiltroSolicitudes(null, OrdenSolicitud.FECHA, Sort.Direction.DESC, 0, 10));
        }

        @Test
        @DisplayName("envía al servicio la búsqueda y el orden recibidos")
        void busquedaYOrden() throws Exception {
            when(solicitudService.listarPorUsuario(eq(USUARIO_ID), any(FiltroSolicitudes.class)))
                    .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0, true, true));

            mockMvc.perform(get("/solicitudes").param("q", "insulina").param("sort", "MEDICAMENTO").param("dir", "asc")
                            .with(usuarioAutenticado()))
                    .andExpect(status().isOk());

            verify(solicitudService).listarPorUsuario(USUARIO_ID,
                    new FiltroSolicitudes("insulina", OrdenSolicitud.MEDICAMENTO, Sort.Direction.ASC, 0, 10));
        }

        @Test
        @DisplayName("400 si el campo de orden o la dirección no son válidos")
        void ordenInvalido() throws Exception {
            mockMvc.perform(get("/solicitudes").param("sort", "password").param("dir", "arriba").with(usuarioAutenticado()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.sort").value("Orden no válido: use fecha, medicamento o tipo"))
                    .andExpect(jsonPath("$.errores.dir").value("Dirección no válida: use asc o desc"));

            verifyNoInteractions(solicitudService);
        }

        @Test
        @DisplayName("400 si page o size están fuera de rango")
        void parametrosFueraDeRango() throws Exception {
            mockMvc.perform(get("/solicitudes").param("page", "-1").param("size", "100").with(usuarioAutenticado()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.page").value("La página debe ser 0 o mayor"))
                    .andExpect(jsonPath("$.errores.size").value("El tamaño máximo es 50"));

            verifyNoInteractions(solicitudService);
        }

        @Test
        @DisplayName("400 si page no es numérico")
        void parametroNoNumerico() throws Exception {
            mockMvc.perform(get("/solicitudes").param("page", "abc").with(usuarioAutenticado()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.page").exists());
        }
    }
}
