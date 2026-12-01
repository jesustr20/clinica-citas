package com.clinicacitas.fase1;

import com.clinicacitas.apoyo.AppConsola;
import com.clinicacitas.apoyo.Salida;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static com.clinicacitas.apoyo.Pasos.cambiarEstado;
import static com.clinicacitas.apoyo.Pasos.listarCitas;
import static com.clinicacitas.apoyo.Pasos.registrarMedico;
import static com.clinicacitas.apoyo.Pasos.registrarPaciente;
import static com.clinicacitas.apoyo.Pasos.reservar;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("issue-12")
class Issue12EstadosTest {

    private static final List<String> ANA = registrarPaciente("12345678", "Ana", "Torres", "987654321");
    private static final List<String> CARLA = registrarMedico("100001", "Carla", "Ríos", "PEDIATRIA");
    private static final List<String> RESERVA = reservar("12345678", "100001", "1");

    /** Pasos para llevar la cita 1 por los estados indicados, separados por '>'. */
    private static List<String> recorrido(String estados) {
        List<String> pasos = new ArrayList<>();
        if (estados != null && !estados.isBlank()) {
            for (String estado : estados.split(">")) {
                pasos.addAll(cambiarEstado("1", estado.strip()));
            }
        }
        return pasos;
    }

    private static int cuantos(String estados) {
        return recorrido(estados).size() / cambiarEstado("1", "x").size();
    }

    private static String estadoDe(Salida salida, int indice) {
        return salida.citas(5).get(indice).get(4);
    }

    @ParameterizedTest
    @CsvSource({
            "CONFIRMADA,              CONFIRMADA",
            "CANCELADA,               CANCELADA",
            "CONFIRMADA > ATENDIDA,   ATENDIDA",
            "CONFIRMADA > CANCELADA,  CANCELADA",
            "CONFIRMADA > NO_ASISTIO, NO_ASISTIO"
    })
    void permiteLasTransicionesValidas(String estados, String estadoFinal) {
        Salida salida = AppConsola.sesion(ANA, CARLA, RESERVA, recorrido(estados), listarCitas())
                .exigir(3 + cuantos(estados), 0);

        assertEquals(estadoFinal, estadoDe(salida, 0), salida::toString);
    }

    @ParameterizedTest
    @CsvSource({
            "'',                      ATENDIDA,   PROGRAMADA",
            "'',                      NO_ASISTIO, PROGRAMADA",
            "'',                      PROGRAMADA, PROGRAMADA",
            "CONFIRMADA,              PROGRAMADA, CONFIRMADA",
            "CONFIRMADA,              CONFIRMADA, CONFIRMADA",
            "CANCELADA,               CONFIRMADA, CANCELADA",
            "CANCELADA,               PROGRAMADA, CANCELADA",
            "CANCELADA,               CANCELADA,  CANCELADA",
            "CONFIRMADA > ATENDIDA,   CANCELADA,  ATENDIDA",
            "CONFIRMADA > NO_ASISTIO, ATENDIDA,   NO_ASISTIO"
    })
    void rechazaLasTransicionesInvalidasSinCambiarLaCita(String previos, String intento, String sigueEn) {
        Salida salida = AppConsola.sesion(ANA, CARLA, RESERVA, recorrido(previos),
                        cambiarEstado("1", intento), listarCitas())
                .exigir(3 + cuantos(previos), 1);

        assertEquals(sigueEn, estadoDe(salida, 0), salida::toString);
    }

    @ParameterizedTest
    @ValueSource(strings = {"no asistió", "No Asistio", "  no_asistio "})
    void aceptaVariasFormasDeEscribirElEstado(String escrito) {
        Salida salida = AppConsola.sesion(ANA, CARLA, RESERVA,
                cambiarEstado("1", "confirmada"),
                cambiarEstado("1", escrito),
                listarCitas()).exigir(5, 0);

        assertEquals("NO_ASISTIO", estadoDe(salida, 0), salida::toString);
    }

    @ParameterizedTest
    @ValueSource(strings = {"99", "0", "-1", "", "abc"})
    void rechazaUnaCitaInexistente(String id) {
        AppConsola.sesion(ANA, CARLA, RESERVA, cambiarEstado(id, "CONFIRMADA"))
                .exigir(3, 1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ANULADA", "2"})
    void rechazaUnEstadoDesconocido(String estado) {
        Salida salida = AppConsola.sesion(ANA, CARLA, RESERVA, cambiarEstado("1", estado), listarCitas())
                .exigir(3, 1);

        assertEquals("PROGRAMADA", estadoDe(salida, 0), salida::toString);
    }

    @Test
    void cancelarLiberaElTurno() {
        Salida salida = AppConsola.sesion(ANA, CARLA, RESERVA,
                cambiarEstado("1", "CANCELADA"),
                RESERVA,
                listarCitas()).exigir(5, 0);

        assertEquals(List.of("CANCELADA", "PROGRAMADA"),
                salida.citas(5).stream().map(c -> c.get(4)).toList());
    }

    @ParameterizedTest
    @ValueSource(strings = {"CONFIRMADA", "CONFIRMADA > ATENDIDA", "CONFIRMADA > NO_ASISTIO"})
    void losDemasEstadosMantienenOcupadoElTurno(String estados) {
        AppConsola.sesion(ANA, CARLA, RESERVA, recorrido(estados), RESERVA)
                .exigir(3 + cuantos(estados), 1);
    }

    @Test
    void cambiarUnaCitaNoAfectaALasDemas() {
        Salida salida = AppConsola.sesion(ANA, CARLA, RESERVA,
                reservar("12345678", "100001", "2"),
                cambiarEstado("2", "CONFIRMADA"),
                listarCitas()).exigir(5, 0);

        assertEquals(List.of("PROGRAMADA", "CONFIRMADA"),
                salida.citas(5).stream().map(c -> c.get(4)).toList());
    }
}
