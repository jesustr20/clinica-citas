package com.clinicacitas.fase1;

import com.clinicacitas.apoyo.AppConsola;
import com.clinicacitas.apoyo.Salida;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static com.clinicacitas.apoyo.Pasos.listarCitas;
import static com.clinicacitas.apoyo.Pasos.registrarMedico;
import static com.clinicacitas.apoyo.Pasos.registrarPaciente;
import static com.clinicacitas.apoyo.Pasos.reservar;
import static com.clinicacitas.apoyo.Pasos.reservarConDetalles;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("issue-11")
class Issue11DetallesTest {

    private static final List<String> ANA = registrarPaciente("12345678", "Ana", "Torres", "987654321");
    private static final List<String> CARLA = registrarMedico("100001", "Carla", "Ríos", "PEDIATRIA");

    private static List<String> detalle(String turno, String motivo, String notas, String prioridad, String canal) {
        return reservarConDetalles("12345678", "100001", turno, motivo, notas, prioridad, canal);
    }

    @Test
    void guardaTodosLosDetalles() {
        Salida salida = AppConsola.sesion(ANA, CARLA,
                detalle("1", "Control anual", "Traer análisis", "URGENTE", "WEB"),
                listarCitas()).exigir(3, 0);

        assertEquals(List.of(List.of("1", "12345678", "100001", "1", "PROGRAMADA",
                "URGENTE", "WEB", "Control anual", "Traer análisis")), salida.registros("CITA"));
    }

    @Test
    void losDetallesOmitidosTomanSuValorPorDefecto() {
        Salida salida = AppConsola.sesion(ANA, CARLA, detalle("1", "", "", "", ""), listarCitas())
                .exigir(3, 0);

        assertEquals(List.of(List.of("1", "12345678", "100001", "1", "PROGRAMADA",
                "NORMAL", "PRESENCIAL", "-", "-")), salida.registros("CITA"));
    }

    @Test
    void laReservaRapidaUsaLosValoresPorDefecto() {
        Salida salida = AppConsola.sesion(ANA, CARLA, reservar("12345678", "100001", "1"), listarCitas())
                .exigir(3, 0);

        assertEquals(List.of(List.of("1", "12345678", "100001", "1", "PROGRAMADA",
                "NORMAL", "PRESENCIAL", "-", "-")), salida.registros("CITA"));
    }

    @Test
    void permiteIndicarSoloAlgunosDetalles() {
        Salida salida = AppConsola.sesion(ANA, CARLA, detalle("1", "", "Alergia", "", "web"), listarCitas())
                .exigir(3, 0);

        assertEquals(List.of(List.of("1", "12345678", "100001", "1", "PROGRAMADA",
                "NORMAL", "WEB", "-", "Alergia")), salida.registros("CITA"));
    }

    @ParameterizedTest
    @CsvSource({
            "urgente, Teléfono,   URGENTE, TELEFONO",
            "Normal,  presencial, NORMAL,  PRESENCIAL"
    })
    void prioridadYCanalNoDistinguenMayusculasNiTildes(String prioridad, String canal,
                                                       String prioridadEsperada, String canalEsperado) {
        Salida salida = AppConsola.sesion(ANA, CARLA, detalle("1", "", "", prioridad, canal), listarCitas())
                .exigir(3, 0);

        assertEquals(List.of(prioridadEsperada, canalEsperado),
                salida.registros("CITA").get(0).subList(5, 7));
    }

    @ParameterizedTest
    @CsvSource({
            "ALTA,    WEB",
            "URGENTE, FAX"
    })
    void rechazaPrioridadOCanalDesconocidos(String prioridad, String canal) {
        AppConsola.sesion(ANA, CARLA, detalle("1", "", "", prioridad, canal), listarCitas())
                .exigir(2, 1)
                .sinResultados();
    }

    @Test
    void aceptaLasLongitudesLimite() {
        AppConsola.sesion(ANA, CARLA, detalle("1", "m".repeat(100), "n".repeat(250), "", ""))
                .exigir(3, 0);
    }

    @Test
    void rechazaTextosDemasiadoLargos() {
        AppConsola.sesion(ANA, CARLA,
                        detalle("1", "m".repeat(101), "", "", ""),
                        detalle("2", "", "n".repeat(251), "", ""),
                        listarCitas())
                .exigir(2, 2)
                .sinResultados();
    }

    @Test
    void rechazaElSeparadorDentroDeUnTexto() {
        AppConsola.sesion(ANA, CARLA,
                        detalle("1", "dolor | fiebre", "", "", ""),
                        detalle("2", "", "a|b", "", ""),
                        listarCitas())
                .exigir(2, 2)
                .sinResultados();
    }

    @Test
    void lasDosFormasDeReservarCompartenReglasEIdentificadores() {
        Salida salida = AppConsola.sesion(ANA, CARLA,
                detalle("1", "", "", "URGENTE", ""),
                reservar("12345678", "100001", "1"),
                reservar("12345678", "100001", "2"),
                detalle("2", "", "", "", ""),
                listarCitas()).exigir(4, 2);

        assertEquals(List.of("1", "2"), salida.registros("CITA").stream().map(c -> c.get(0)).toList());
    }
}
