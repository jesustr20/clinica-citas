package com.clinicacitas.fase1;

import com.clinicacitas.apoyo.AppConsola;
import com.clinicacitas.apoyo.Salida;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.clinicacitas.apoyo.Pasos.listarPacientes;
import static com.clinicacitas.apoyo.Pasos.registrarPaciente;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("issue-5")
class Issue05PacientesTest {

    @Test
    void registraUnPacienteValido() {
        AppConsola.sesion(registrarPaciente("12345678", "Ana", "Torres", "987654321"))
                .exigir(1, 0);
    }

    @Test
    void sinPacientesElListadoNoTieneResultados() {
        Salida salida = AppConsola.sesion(listarPacientes()).exigir(0, 0).sinResultados();

        assertEquals(List.of(), salida.registros("PACIENTE"));
    }

    @Test
    void listaLosPacientesEnOrdenDeRegistro() {
        Salida salida = AppConsola.sesion(
                registrarPaciente("87654321", "Luis", "Vega", "912345678"),
                registrarPaciente("12345678", "Ana", "Torres", "987654321"),
                listarPacientes()).exigir(2, 0);

        assertEquals(List.of(
                List.of("87654321", "Luis", "Vega", "912345678"),
                List.of("12345678", "Ana", "Torres", "987654321")),
                salida.registros("PACIENTE"));
    }

    @ParameterizedTest
    @CsvSource({
            "'',       Ana, Torres, 987654321",
            "12345678, '',  Torres, 987654321",
            "12345678, Ana, '',     987654321",
            "12345678, Ana, Torres, ''"
    })
    void rechazaDatosVacios(String documento, String nombres, String apellidos, String telefono) {
        AppConsola.sesion(registrarPaciente(documento, nombres, apellidos, telefono), listarPacientes())
                .exigir(0, 1)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567", "123456789", "1234567a", "abcdefgh"})
    void rechazaDocumentosInvalidos(String documento) {
        AppConsola.sesion(registrarPaciente(documento, "Ana", "Torres", "987654321"), listarPacientes())
                .exigir(0, 1)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {"98765432", "9876543210", "98765432x"})
    void rechazaTelefonosInvalidos(String telefono) {
        AppConsola.sesion(registrarPaciente("12345678", "Ana", "Torres", telefono), listarPacientes())
                .exigir(0, 1)
                .sinResultados();
    }

    @Test
    void despuesDeUnErrorSePuedeSeguirRegistrando() {
        Salida salida = AppConsola.sesion(
                registrarPaciente("123", "Ana", "Torres", "987654321"),
                registrarPaciente("12345678", "Ana", "Torres", "987654321"),
                listarPacientes()).exigir(1, 1);

        assertEquals(1, salida.registros("PACIENTE").size(), salida::toString);
    }
}
