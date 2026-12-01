package com.nuevaeps.epsservices.service;

import com.nuevaeps.epsservices.dto.MedicamentoResponse;
import com.nuevaeps.epsservices.repository.MedicamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;

    @Transactional(readOnly = true)
    public List<MedicamentoResponse> listar() {
        return medicamentoRepository.findAllByOrderByNombreAsc().stream()
                .map(MedicamentoResponse::from)
                .toList();
    }
}
