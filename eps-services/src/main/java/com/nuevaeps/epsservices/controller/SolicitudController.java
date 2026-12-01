package com.nuevaeps.epsservices.controller;

import com.nuevaeps.epsservices.dto.FiltroSolicitudes;
import com.nuevaeps.epsservices.dto.OrdenSolicitud;
import com.nuevaeps.epsservices.dto.PageResponse;
import com.nuevaeps.epsservices.dto.SolicitudRequest;
import com.nuevaeps.epsservices.dto.SolicitudResponse;
import com.nuevaeps.epsservices.security.UsuarioActual;
import com.nuevaeps.epsservices.service.SolicitudService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {

    private final SolicitudService solicitudService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudResponse crear(@Valid @RequestBody SolicitudRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return solicitudService.crear(request, UsuarioActual.from(jwt).id());
    }

    /**
     * Solicitudes del usuario autenticado, paginadas.
     * Permite buscar por nombre de medicamento (q) y ordenar por fecha, medicamento o tipo.
     */
    @GetMapping
    public PageResponse<SolicitudResponse> listar(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "La página debe ser 0 o mayor") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "El tamaño mínimo es 1")
            @Max(value = 50, message = "El tamaño máximo es 50") int size,
            @RequestParam(required = false) @Size(max = 100, message = "La búsqueda no puede superar 100 caracteres") String q,
            @RequestParam(defaultValue = "fecha")
            @Pattern(regexp = "(?i)fecha|medicamento|tipo", message = "Orden no válido: use fecha, medicamento o tipo") String sort,
            @RequestParam(defaultValue = "desc")
            @Pattern(regexp = "(?i)asc|desc", message = "Dirección no válida: use asc o desc") String dir,
            @AuthenticationPrincipal Jwt jwt) {
        var filtro = new FiltroSolicitudes(q, OrdenSolicitud.from(sort), Sort.Direction.fromString(dir), page, size);
        return solicitudService.listarPorUsuario(UsuarioActual.from(jwt).id(), filtro);
    }
}
