package com.nuevaeps.epsservices;

import com.nuevaeps.epsservices.entity.Medicamento;
import com.nuevaeps.epsservices.entity.Solicitud;
import com.nuevaeps.epsservices.entity.TipoMedicamento;

import java.time.LocalDateTime;

/** Datos de prueba reutilizables. */
public final class TestData {

    private TestData() {
    }

    public static Medicamento medicamento(Long id, String nombre, TipoMedicamento tipo) {
        Medicamento m = new Medicamento();
        m.setId(id);
        m.setCodigo("MED-" + id);
        m.setNombre(nombre);
        m.setPresentacion("Tableta - caja x 30");
        m.setTipo(tipo);
        return m;
    }

    public static Medicamento pos() {
        return medicamento(1L, "Acetaminofén 500 mg", TipoMedicamento.POS);
    }

    public static Medicamento noPos() {
        return medicamento(101L, "Adalimumab 40 mg", TipoMedicamento.NO_POS);
    }

    public static Solicitud solicitud(Long id, Long usuarioId, Medicamento medicamento) {
        Solicitud s = new Solicitud();
        s.setId(id);
        s.setUsuarioId(usuarioId);
        s.setMedicamento(medicamento);
        s.setFechaCreacion(LocalDateTime.of(2026, 1, 1, 10, 0));
        return s;
    }
}
