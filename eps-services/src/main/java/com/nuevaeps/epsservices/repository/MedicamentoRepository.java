package com.nuevaeps.epsservices.repository;

import com.nuevaeps.epsservices.entity.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

    List<Medicamento> findAllByOrderByNombreAsc();
}
