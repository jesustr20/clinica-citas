package com.clinicacitas.fase1;

import com.clinicacitas.apoyo.AppConsola;
import com.clinicacitas.apoyo.Salida;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.clinicacitas.apoyo.Pasos.listarCitas;
import static com.clinicacitas.apoyo.Pasos.registrarMedico;
import static com.clinicacitas.apoyo.Pasos.registrarPaciente;
import static com.clinicacitas.apoyo.Pasos.reservar;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("issue-10")
class Issue10ReservaTest {

    private static final List<String> ANA = registrarPaciente("12345678", "Ana", "Torres", "987654321");
    private static final List<String> LUIS = registrarPaciente("87654321", "Luis", "Vega", "912345678");
    private static final List<String> CARLA = registrarMedico("100001", "Carla", "Ríos", "PEDIATRIA");
    private static final List<String> MARIO = registrarMedico("100002", "Mario", "Soto", "CARDIOLOGIA");

    @Test
    void reservaUnaCita() {
        Salida salida = AppConsola.sesion(ANA, CARLA, reservar("12345678", "100001", "3"), listarCitas())
                .exigir(3, 0);

        assertEquals(List.of(List.of("1", "12345678", "100001", "3", "PROGRAMADA")), salida.citas(5));
    }

    @Test
    void sinCitasElListadoNoTieneResultados() {
        AppConsola.sesion(listarCitas()).exigir(0, 0).sinResultados();
    }

    @Test
    void rechazaUnPacienteInexistente() {
        AppConsola.sesion(CARLA, reservar("12345678", "100001", "1"), listarCitas())
                .exigir(1, 1)
                .sinResultados();
    }

    @Test
    void rechazaUnMedicoInexistente() {
        AppConsola.sesion(ANA, reservar("12345678", "100001", "1"), listarCitas())
                .exigir(1, 1)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "17", "-1", "", "abc", "1.5", "99999999999999999999"})
    void rechazaTurnosInvalidos(String turno) {
        AppConsola.sesion(ANA, CARLA, reservar("12345678", "100001", turno), listarCitas())
                .exigir(2, 1)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "16"})
    void aceptaLosTurnosLimite(String turno) {
        AppConsola.sesion(ANA, CARLA, reservar("12345678", "100001", turno))
                .exigir(3, 0);
    }

    @Test
    void unMedicoNoTieneDosCitasEnElMismoTurno() {
        Salida salida = AppConsola.sesion(ANA, LUIS, CARLA,
                reservar("12345678", "100001", "1"),
                reservar("87654321", "100001", "1"),
                listarCitas()).exigir(4, 1);

        assertEquals(1, salida.registros("CITA").size(), salida::toString);
    }

    @Test
    void unPacienteNoTieneDosCitasEnElMismoTurno() {
        Salida salida = AppConsola.sesion(ANA, CARLA, MARIO,
                reservar("12345678", "100001", "1"),
                reservar("12345678", "100002", "1"),
                listarCitas()).exigir(4, 1);

        assertEquals(1, salida.registros("CITA").size(), salida::toString);
    }

    @Test
    void admiteReservasQueNoChocan() {
        Salida salida = AppConsola.sesion(ANA, LUIS, CARLA, MARIO,
                reservar("12345678", "100001", "1"),
                reservar("87654321", "100002", "1"),
                reservar("12345678", "100001", "2"),
                listarCitas()).exigir(7, 0);

        assertEquals(List.of(
                List.of("1", "12345678", "100001", "1", "PROGRAMADA"),
                List.of("2", "87654321", "100002", "1", "PROGRAMADA"),
                List.of("3", "12345678", "100001", "2", "PROGRAMADA")),
                salida.citas(5));
    }

    @Test
    void unaReservaRechazadaNoConsumeIdentificador() {
        Salida salida = AppConsola.sesion(ANA, LUIS, CARLA,
                reservar("12345678", "100001", "1"),
                reservar("87654321", "100001", "1"),
                reservar("87654321", "100001", "2"),
                listarCitas()).exigir(5, 1);

        assertEquals(List.of("1", "2"), salida.registros("CITA").stream().map(c -> c.get(0)).toList());
    }
}
