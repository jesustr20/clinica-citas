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

/** Casos que se colaban en el registro y la búsqueda. */
@Tag("issue-7")
class Issue07ValidacionesTest {

    @ParameterizedTest
    @ValueSource(strings = {"   ", "\t", " \t "})
    void unNombreSoloConEspaciosEstaVacio(String nombres) {
        AppConsola.sesion(registrarPaciente("12345678", nombres, "Torres", "987654321"), listarPacientes())
                .exigir(0, 1)
                .sinResultados();
    }

    @Test
    void recortaLosEspaciosDeLosExtremos() {
        Salida salida = AppConsola.sesion(
                registrarPaciente("  12345678 ", "  Ana ", " Torres\t", " 987654321  "),
                listarPacientes()).exigir(1, 0);

        assertEquals(List.of(List.of("12345678", "Ana", "Torres", "987654321")),
                salida.registros("PACIENTE"));
    }

    @Test
    void guardaVariosEspaciosSeguidosComoUno() {
        Salida salida = AppConsola.sesion(
                registrarPaciente("12345678", "María    José", "De   la  Cruz", "987654321"),
                listarPacientes()).exigir(1, 0);

        assertEquals(List.of(List.of("12345678", "María José", "De la Cruz", "987654321")),
                salida.registros("PACIENTE"));
    }

    @Test
    void losEspaciosNoPermitenDuplicarUnDocumento() {
        Salida salida = AppConsola.sesion(
                registrarPaciente("12345678", "Ana", "Torres", "987654321"),
                registrarPaciente(" 12345678 ", "Ana", "Torres", "987654321"),
                listarPacientes()).exigir(1, 1);

        assertEquals(1, salida.registros("PACIENTE").size(), salida::toString);
    }

    @Test
    void conservaLosCerosALaIzquierda() {
        Salida salida = AppConsola.sesion(
                registrarPaciente("00012345", "Ana", "Torres", "987654321"),
                buscarPorDocumento("00012345")).exigir(1, 0);

        assertEquals(List.of(List.of("00012345", "Ana", "Torres", "987654321")),
                salida.registros("PACIENTE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "+1234567",
            "-1234567",
            "1234 567",
            "1234.567",
            "١٢٣٤٥٦٧٨" // ocho dígitos arábigo-índicos
    })
    void elDocumentoSoloAdmiteDigitos(String documento) {
        AppConsola.sesion(registrarPaciente(documento, "Ana", "Torres", "987654321"), listarPacientes())
                .exigir(0, 1)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {"+98765432", "-98765432", "987 65432"})
    void elTelefonoSoloAdmiteDigitos(String telefono) {
        AppConsola.sesion(registrarPaciente("12345678", "Ana", "Torres", telefono), listarPacientes())
                .exigir(0, 1)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ana3", "Ana | Torres", "Ana|", "123", "---", "'", "Ana_María", "@na",
            "Abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwxy" // 51 caracteres
    })
    void rechazaNombresYApellidosInvalidos(String valor) {
        AppConsola.sesion(
                        registrarPaciente("12345678", valor, "Torres", "987654321"),
                        registrarPaciente("87654321", "Ana", valor, "987654321"),
                        listarPacientes())
                .exigir(0, 2)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "O'Brien", "Pérez-Gómez", "Ñahui", "Güiraldes", "Li",
            "Abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwx" // 50 caracteres
    })
    void aceptaNombresLegitimos(String apellidos) {
        AppConsola.sesion(registrarPaciente("12345678", "Ana", apellidos, "987654321"))
                .exigir(1, 0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"jose", "JOSÉ", "nuñez", "  José    Núñez  ", "guiraldes"})
    void laBusquedaIgnoraTildesDieresisYEspaciosSobrantes(String texto) {
        Salida salida = AppConsola.sesion(
                registrarPaciente("12345678", "José", "Núñez Güiraldes", "987654321"),
                buscarPorNombre(texto)).exigir(1, 0);

        assertEquals(1, salida.registros("PACIENTE").size(), salida::toString);
    }

    @Test
    void laEnieNoEsUnaEneConTilde() {
        Salida salida = AppConsola.sesion(
                registrarPaciente("12345678", "Ana", "Peña", "987654321"),
                buscarPorNombre("pena")).exigir(1, 0).sinResultados();

        assertEquals(List.of(), salida.registros("PACIENTE"));
    }

    @Test
    void unaBusquedaSoloConEspaciosEsUnError() {
        AppConsola.sesion(
                registrarPaciente("12345678", "Ana", "Torres", "987654321"),
                buscarPorNombre("    ")).exigir(1, 1);
    }

    @Test
    void siLaEntradaSeAcabaAMitadDeUnRegistroTerminaLimpiamente() {
        Salida salida = AppConsola.ejecutar("1", "12345678").terminoBien();

        assertEquals(0, salida.oks(), salida::toString);
    }
}
