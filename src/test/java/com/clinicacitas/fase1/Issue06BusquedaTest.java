package com.clinicacitas.fase1;

import com.clinicacitas.apoyo.AppConsola;
import com.clinicacitas.apoyo.Salida;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.clinicacitas.apoyo.Pasos.buscarPorDocumento;
import static com.clinicacitas.apoyo.Pasos.buscarPorNombre;
import static com.clinicacitas.apoyo.Pasos.listarPacientes;
import static com.clinicacitas.apoyo.Pasos.registrarPaciente;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("issue-6")
class Issue06BusquedaTest {

    private static final List<String> ANA = registrarPaciente("12345678", "Ana", "Torres", "987654321");
    private static final List<String> LUIS = registrarPaciente("87654321", "Luis", "Torrealba", "912345678");
    private static final List<String> ROSA = registrarPaciente("11112222", "Rosa", "Vega", "955555555");

    @Test
    void encuentraUnPacientePorDocumento() {
        Salida salida = AppConsola.sesion(ANA, LUIS, buscarPorDocumento("87654321")).exigir(2, 0);

        assertEquals(List.of(List.of("87654321", "Luis", "Torrealba", "912345678")),
                salida.registros("PACIENTE"));
    }

    @Test
    void unDocumentoInexistenteNoTieneResultados() {
        Salida salida = AppConsola.sesion(ANA, buscarPorDocumento("00000000"))
                .exigir(1, 0)
                .sinResultados();

        assertEquals(List.of(), salida.registros("PACIENTE"));
    }

    @Test
    void rechazaUnDocumentoDuplicadoYConservaElOriginal() {
        Salida salida = AppConsola.sesion(
                ANA,
                registrarPaciente("12345678", "Otra", "Persona", "900000000"),
                listarPacientes()).exigir(1, 1);

        assertEquals(List.of(List.of("12345678", "Ana", "Torres", "987654321")),
                salida.registros("PACIENTE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ana", "ana", "TORRES", "orre", "ana tor", "Ana Torres"})
    void buscaPorPartesDelNombreSinDistinguirMayusculas(String texto) {
        Salida salida = AppConsola.sesion(ANA, ROSA, buscarPorNombre(texto)).exigir(2, 0);

        assertEquals(List.of(List.of("12345678", "Ana", "Torres", "987654321")),
                salida.registros("PACIENTE"));
    }

    @Test
    void devuelveTodasLasCoincidenciasEnOrdenDeRegistro() {
        Salida salida = AppConsola.sesion(ANA, ROSA, LUIS, buscarPorNombre("torre")).exigir(3, 0);

        assertEquals(List.of("12345678", "87654321"),
                salida.registros("PACIENTE").stream().map(p -> p.get(0)).toList());
    }

    @Test
    void unaBusquedaSinCoincidenciasNoTieneResultados() {
        Salida salida = AppConsola.sesion(ANA, buscarPorNombre("zzz"))
                .exigir(1, 0)
                .sinResultados();

        assertEquals(List.of(), salida.registros("PACIENTE"));
    }

    @Test
    void unaBusquedaVaciaEsUnError() {
        Salida salida = AppConsola.sesion(ANA, buscarPorNombre("")).exigir(1, 1);

        assertEquals(List.of(), salida.registros("PACIENTE"));
    }
}
