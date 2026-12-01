package com.nuevaeps.epsservices.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FiltroSolicitudesTest {

    @Test
    @DisplayName("valores nulos o vacíos toman los valores por defecto")
    void valoresPorDefecto() {
        var filtro = new FiltroSolicitudes("   ", null, null, 0, 10);

        assertThat(filtro.busqueda()).isNull();
        assertThat(filtro.tieneBusqueda()).isFalse();
        assertThat(filtro.orden()).isEqualTo(OrdenSolicitud.FECHA);
        assertThat(filtro.direccion()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    @DisplayName("ordenar por fecha usa el id como desempate en la misma dirección")
    void ordenPorFecha() {
        Pageable pageable = new FiltroSolicitudes(null, OrdenSolicitud.FECHA, Sort.Direction.ASC, 2, 5).pageable();

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort()).containsExactly(
                Sort.Order.asc("fechaCreacion"), Sort.Order.asc("id"));
    }

    @Test
    @DisplayName("ordenar por medicamento desempata por la fecha más reciente")
    void ordenPorMedicamento() {
        Pageable pageable = new FiltroSolicitudes("ibu", OrdenSolicitud.MEDICAMENTO, Sort.Direction.ASC, 0, 10).pageable();

        assertThat(pageable.getSort()).containsExactly(
                Sort.Order.asc("medicamento.nombre"), Sort.Order.desc("fechaCreacion"), Sort.Order.desc("id"));
    }

    @Test
    @DisplayName("convierte el parámetro de orden sin importar mayúsculas y rechaza valores desconocidos")
    void conversionDeOrden() {
        assertThat(OrdenSolicitud.from(" Tipo ")).isEqualTo(OrdenSolicitud.TIPO);
        assertThatThrownBy(() -> OrdenSolicitud.from("password")).isInstanceOf(IllegalArgumentException.class);
    }
}
