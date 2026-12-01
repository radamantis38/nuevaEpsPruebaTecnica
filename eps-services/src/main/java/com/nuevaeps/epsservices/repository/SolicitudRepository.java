package com.nuevaeps.epsservices.repository;

import com.nuevaeps.epsservices.entity.Solicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    @EntityGraph(attributePaths = "medicamento")
    Page<Solicitud> findByUsuarioId(Long usuarioId, Pageable pageable);

    /** Búsqueda parcial e insensible a mayúsculas por nombre de medicamento. */
    @EntityGraph(attributePaths = "medicamento")
    Page<Solicitud> findByUsuarioIdAndMedicamentoNombreContainingIgnoreCase(Long usuarioId, String nombre, Pageable pageable);
}
