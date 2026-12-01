package com.nuevaeps.epsservices.service;

import com.nuevaeps.epsservices.TestData;
import com.nuevaeps.epsservices.dto.FiltroSolicitudes;
import com.nuevaeps.epsservices.dto.OrdenSolicitud;
import com.nuevaeps.epsservices.dto.PageResponse;
import com.nuevaeps.epsservices.dto.SolicitudRequest;
import com.nuevaeps.epsservices.dto.SolicitudResponse;
import com.nuevaeps.epsservices.entity.Solicitud;
import com.nuevaeps.epsservices.exception.RecursoNoEncontradoException;
import com.nuevaeps.epsservices.exception.ValidacionException;
import com.nuevaeps.epsservices.repository.MedicamentoRepository;
import com.nuevaeps.epsservices.repository.SolicitudRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    private static final Long USUARIO_ID = 7L;

    @Mock
    private SolicitudRepository solicitudRepository;

    @Mock
    private MedicamentoRepository medicamentoRepository;

    @InjectMocks
    private SolicitudService solicitudService;

    private void simularGuardado() {
        when(solicitudRepository.save(any(Solicitud.class))).thenAnswer(inv -> {
            Solicitud s = inv.getArgument(0);
            s.setId(50L);
            s.setFechaCreacion(LocalDateTime.of(2026, 1, 1, 10, 0));
            return s;
        });
    }

    private Solicitud capturarGuardada() {
        ArgumentCaptor<Solicitud> captor = ArgumentCaptor.forClass(Solicitud.class);
        verify(solicitudRepository).save(captor.capture());
        return captor.getValue();
    }

    @Nested
    @DisplayName("crear")
    class Crear {

        @Test
        @DisplayName("POS: guarda la solicitud sin datos adicionales aunque se envíen")
        void creaSolicitudPos() {
            when(medicamentoRepository.findById(1L)).thenReturn(Optional.of(TestData.pos()));
            simularGuardado();
            var request = new SolicitudRequest(1L, "ORD-1", "Calle 1", "3001234567", "a@b.com");

            SolicitudResponse response = solicitudService.crear(request, USUARIO_ID);

            Solicitud guardada = capturarGuardada();
            assertThat(guardada.getUsuarioId()).isEqualTo(USUARIO_ID);
            assertThat(guardada.getMedicamento().getId()).isEqualTo(1L);
            assertThat(guardada.getNumeroOrden()).isNull();
            assertThat(guardada.getDireccion()).isNull();
            assertThat(guardada.getTelefono()).isNull();
            assertThat(guardada.getCorreo()).isNull();
            assertThat(response.id()).isEqualTo(50L);
            assertThat(response.medicamento().nombre()).isEqualTo("Acetaminofén 500 mg");
        }

        @Test
        @DisplayName("NO POS: guarda los datos adicionales normalizados")
        void creaSolicitudNoPos() {
            when(medicamentoRepository.findById(101L)).thenReturn(Optional.of(TestData.noPos()));
            simularGuardado();
            var request = new SolicitudRequest(101L, " ORD-2026-1 ", " Calle 10 # 5-20 ", "3001234567", " Ana@Test.com ");

            SolicitudResponse response = solicitudService.crear(request, USUARIO_ID);

            Solicitud guardada = capturarGuardada();
            assertThat(guardada.getNumeroOrden()).isEqualTo("ORD-2026-1");
            assertThat(guardada.getDireccion()).isEqualTo("Calle 10 # 5-20");
            assertThat(guardada.getTelefono()).isEqualTo("3001234567");
            assertThat(guardada.getCorreo()).isEqualTo("ana@test.com");
            assertThat(response.numeroOrden()).isEqualTo("ORD-2026-1");
        }

        @Test
        @DisplayName("NO POS: rechaza la solicitud si faltan los datos adicionales y no guarda nada")
        void noPosSinDatos() {
            when(medicamentoRepository.findById(101L)).thenReturn(Optional.of(TestData.noPos()));
            var request = new SolicitudRequest(101L, null, "  ", null, "");

            assertThatThrownBy(() -> solicitudService.crear(request, USUARIO_ID))
                    .isInstanceOfSatisfying(ValidacionException.class, ex ->
                            assertThat(ex.getErrores()).containsOnlyKeys("numeroOrden", "direccion", "telefono", "correo"));

            verify(solicitudRepository, never()).save(any());
        }

        @Test
        @DisplayName("NO POS: informa solo los campos que faltan")
        void noPosDatosParciales() {
            when(medicamentoRepository.findById(101L)).thenReturn(Optional.of(TestData.noPos()));
            var request = new SolicitudRequest(101L, "ORD-1", "Calle 1", null, "a@b.com");

            assertThatThrownBy(() -> solicitudService.crear(request, USUARIO_ID))
                    .isInstanceOfSatisfying(ValidacionException.class, ex ->
                            assertThat(ex.getErrores()).containsOnlyKeys("telefono"));
        }

        @Test
        @DisplayName("lanza RecursoNoEncontradoException si el medicamento no existe")
        void medicamentoNoExiste() {
            when(medicamentoRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> solicitudService.crear(new SolicitudRequest(999L, null, null, null, null), USUARIO_ID))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessageContaining("999");

            verify(solicitudRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("listarPorUsuario")
    class Listar {

        @Test
        @DisplayName("sin búsqueda consulta todas las del usuario con la paginación y el orden del filtro")
        void listaPaginada() {
            var solicitudes = List.of(
                    TestData.solicitud(3L, USUARIO_ID, TestData.noPos()),
                    TestData.solicitud(2L, USUARIO_ID, TestData.pos()));
            when(solicitudRepository.findByUsuarioId(eq(USUARIO_ID), any(Pageable.class)))
                    .thenAnswer(inv -> new PageImpl<>(solicitudes, inv.getArgument(1), 7));
            var filtro = new FiltroSolicitudes(null, OrdenSolicitud.FECHA, Sort.Direction.DESC, 1, 2);

            PageResponse<SolicitudResponse> pagina = solicitudService.listarPorUsuario(USUARIO_ID, filtro);

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(solicitudRepository).findByUsuarioId(eq(USUARIO_ID), captor.capture());
            assertThat(captor.getValue()).isEqualTo(filtro.pageable());
            verify(solicitudRepository, never())
                    .findByUsuarioIdAndMedicamentoNombreContainingIgnoreCase(any(), any(), any());

            assertThat(pagina.content()).extracting(SolicitudResponse::id).containsExactly(3L, 2L);
            assertThat(pagina.page()).isEqualTo(1);
            assertThat(pagina.size()).isEqualTo(2);
            assertThat(pagina.totalElements()).isEqualTo(7);
            assertThat(pagina.totalPages()).isEqualTo(4);
            assertThat(pagina.first()).isFalse();
            assertThat(pagina.last()).isFalse();
        }

        @Test
        @DisplayName("con búsqueda filtra por nombre de medicamento (texto sin espacios sobrantes)")
        void listaConBusqueda() {
            when(solicitudRepository.findByUsuarioIdAndMedicamentoNombreContainingIgnoreCase(
                    eq(USUARIO_ID), eq("adali"), any(Pageable.class)))
                    .thenAnswer(inv -> new PageImpl<>(
                            List.of(TestData.solicitud(3L, USUARIO_ID, TestData.noPos())), inv.getArgument(2), 1));
            var filtro = new FiltroSolicitudes("  adali ", OrdenSolicitud.MEDICAMENTO, Sort.Direction.ASC, 0, 10);

            PageResponse<SolicitudResponse> pagina = solicitudService.listarPorUsuario(USUARIO_ID, filtro);

            verify(solicitudRepository, never()).findByUsuarioId(any(), any());
            assertThat(pagina.content()).singleElement()
                    .extracting(r -> r.medicamento().nombre()).isEqualTo("Adalimumab 40 mg");
        }

        @Test
        @DisplayName("devuelve una página vacía si el usuario no tiene solicitudes")
        void sinSolicitudes() {
            when(solicitudRepository.findByUsuarioId(eq(USUARIO_ID), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

            PageResponse<SolicitudResponse> pagina = solicitudService.listarPorUsuario(
                    USUARIO_ID, new FiltroSolicitudes(null, null, null, 0, 10));

            assertThat(pagina.content()).isEmpty();
            assertThat(pagina.totalElements()).isZero();
        }
    }
}
