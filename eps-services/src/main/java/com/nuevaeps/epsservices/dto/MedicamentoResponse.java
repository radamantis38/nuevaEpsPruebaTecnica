package com.nuevaeps.epsservices.dto;

import com.nuevaeps.epsservices.entity.Medicamento;
import com.nuevaeps.epsservices.entity.TipoMedicamento;

public record MedicamentoResponse(Long id, String codigo, String nombre, String presentacion, TipoMedicamento tipo) {

    public static MedicamentoResponse from(Medicamento m) {
        return new MedicamentoResponse(m.getId(), m.getCodigo(), m.getNombre(), m.getPresentacion(), m.getTipo());
    }
}
