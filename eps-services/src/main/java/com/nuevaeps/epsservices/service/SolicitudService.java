package com.nuevaeps.epsservices.service;

import com.nuevaeps.epsservices.dto.FiltroSolicitudes;
import com.nuevaeps.epsservices.dto.PageResponse;
import com.nuevaeps.epsservices.dto.SolicitudRequest;
import com.nuevaeps.epsservices.dto.SolicitudResponse;
import com.nuevaeps.epsservices.entity.Medicamento;
import com.nuevaeps.epsservices.entity.Solicitud;
import com.nuevaeps.epsservices.entity.TipoMedicamento;
import com.nuevaeps.epsservices.exception.RecursoNoEncontradoException;
import com.nuevaeps.epsservices.exception.ValidacionException;
import com.nuevaeps.epsservices.repository.MedicamentoRepository;
import com.nuevaeps.epsservices.repository.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final MedicamentoRepository medicamentoRepository;

    @Transactional
    public SolicitudResponse crear(SolicitudRequest request, Long usuarioId) {
        Medicamento medicamento = medicamentoRepository.findById(request.medicamentoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el medicamento con id " + request.medicamentoId()));

        Solicitud solicitud = new Solicitud();
        solicitud.setUsuarioId(usuarioId);
        solicitud.setMedicamento(medicamento);

        // Los datos adicionales solo aplican (y son obligatorios) para medicamentos NO POS
        if (medicamento.getTipo() == TipoMedicamento.NO_POS) {
            validarDatosNoPos(request);
            solicitud.setNumeroOrden(request.numeroOrden().trim());
            solicitud.setDireccion(request.direccion().trim());
            solicitud.setTelefono(request.telefono().trim());
            solicitud.setCorreo(request.correo().trim().toLowerCase());
        }

        return SolicitudResponse.from(solicitudRepository.save(solicitud));
    }

    @Transactional(readOnly = true)
    public PageResponse<SolicitudResponse> listarPorUsuario(Long usuarioId, FiltroSolicitudes filtro) {
        Pageable pageable = filtro.pageable();
        Page<Solicitud> resultado = filtro.tieneBusqueda()
                ? solicitudRepository.findByUsuarioIdAndMedicamentoNombreContainingIgnoreCase(usuarioId, filtro.busqueda(), pageable)
                : solicitudRepository.findByUsuarioId(usuarioId, pageable);
        return PageResponse.from(resultado.map(SolicitudResponse::from));
    }

    private void validarDatosNoPos(SolicitudRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        requerido(errores, "numeroOrden", request.numeroOrden(), "El número de orden es obligatorio para medicamentos NO POS");
        requerido(errores, "direccion", request.direccion(), "La dirección es obligatoria para medicamentos NO POS");
        requerido(errores, "telefono", request.telefono(), "El teléfono es obligatorio para medicamentos NO POS");
        requerido(errores, "correo", request.correo(), "El correo es obligatorio para medicamentos NO POS");
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    private static void requerido(Map<String, String> errores, String campo, String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            errores.put(campo, mensaje);
        }
    }
}
