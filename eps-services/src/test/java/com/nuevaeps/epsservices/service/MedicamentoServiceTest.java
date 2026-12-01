package com.nuevaeps.epsservices.service;

import com.nuevaeps.epsservices.TestData;
import com.nuevaeps.epsservices.dto.MedicamentoResponse;
import com.nuevaeps.epsservices.entity.TipoMedicamento;
import com.nuevaeps.epsservices.repository.MedicamentoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicamentoServiceTest {

    @Mock
    private MedicamentoRepository medicamentoRepository;

    @InjectMocks
    private MedicamentoService medicamentoService;

    @Test
    @DisplayName("lista los medicamentos del repositorio convertidos a DTO")
    void listaMedicamentos() {
        when(medicamentoRepository.findAllByOrderByNombreAsc()).thenReturn(List.of(TestData.pos(), TestData.noPos()));

        List<MedicamentoResponse> resultado = medicamentoService.listar();

        assertThat(resultado).extracting(MedicamentoResponse::nombre)
                .containsExactly("Acetaminofén 500 mg", "Adalimumab 40 mg");
        assertThat(resultado).extracting(MedicamentoResponse::tipo)
                .containsExactly(TipoMedicamento.POS, TipoMedicamento.NO_POS);
    }

    @Test
    @DisplayName("devuelve una lista vacía si no hay medicamentos")
    void listaVacia() {
        when(medicamentoRepository.findAllByOrderByNombreAsc()).thenReturn(List.of());

        assertThat(medicamentoService.listar()).isEmpty();
    }
}
