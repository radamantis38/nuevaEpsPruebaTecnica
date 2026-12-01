package com.nuevaeps.epsservices.controller;

import com.nuevaeps.epsservices.dto.MedicamentoResponse;
import com.nuevaeps.epsservices.service.MedicamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/medicamentos")
@RequiredArgsConstructor
public class MedicamentoController {

    private final MedicamentoService medicamentoService;

    @GetMapping
    public List<MedicamentoResponse> listar() {
        return medicamentoService.listar();
    }
}
