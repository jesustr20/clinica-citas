package com.clinicacitas.fase1;

import com.clinicacitas.apoyo.AppConsola;
import com.clinicacitas.apoyo.Salida;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.clinicacitas.apoyo.Pasos.listarMedicos;
import static com.clinicacitas.apoyo.Pasos.registrarMedico;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("issue-8")
class Issue08MedicosTest {

    @Test
    void registraYListaUnMedico() {
        Salida salida = AppConsola.sesion(
                registrarMedico("100001", "Carla", "Ríos", "pediatria"),
                listarMedicos("PEDIATRIA")).exigir(1, 0);

        assertEquals(List.of(List.of("100001", "Carla", "Ríos", "PEDIATRIA")),
                salida.registros("MEDICO"));
    }

    @Test
    void listaSoloLosMedicosDeLaEspecialidadEnOrdenDeRegistro() {
        Salida salida = AppConsola.sesion(
                registrarMedico("100003", "Elena", "Paz", "CARDIOLOGIA"),
                registrarMedico("100002", "Mario", "Soto", "DERMATOLOGIA"),
                registrarMedico("100001", "Carla", "Ríos", "CARDIOLOGIA"),
                listarMedicos("CARDIOLOGIA")).exigir(3, 0);

        assertEquals(List.of("100003", "100001"),
                salida.registros("MEDICO").stream().map(m -> m.get(0)).toList());
    }

    @ParameterizedTest
    @CsvSource({
            "medicina general, MEDICINA_GENERAL",
            "MEDICINA_GENERAL, MEDICINA_GENERAL",
            "Medicina General, MEDICINA_GENERAL",
            "Pediatría,        PEDIATRIA",
            "cardiología,      CARDIOLOGIA",
            "'  Dermatologia ', DERMATOLOGIA"
    })
    void aceptaVariasFormasDeEscribirLaEspecialidad(String escrita, String esperada) {
        Salida salida = AppConsola.sesion(
                registrarMedico("100001", "Carla", "Ríos", escrita),
                listarMedicos(esperada)).exigir(1, 0);

        assertEquals(List.of(List.of("100001", "Carla", "Ríos", esperada)), salida.registros("MEDICO"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "neurologia", "1", "medicina"})
    void rechazaEspecialidadesDesconocidas(String especialidad) {
        AppConsola.sesion(
                registrarMedico("100001", "Carla", "Ríos", especialidad),
                listarMedicos(especialidad)).exigir(0, 2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "10000", "1000001", "10000a", "+10000"})
    void rechazaCodigosInvalidos(String codigo) {
        AppConsola.sesion(
                        registrarMedico(codigo, "Carla", "Ríos", "PEDIATRIA"),
                        listarMedicos("PEDIATRIA"))
                .exigir(0, 1)
                .sinResultados();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "Carla4", "Car|la"})
    void aplicaLasMismasReglasDeNombreQueEnPacientes(String nombres) {
        AppConsola.sesion(
                        registrarMedico("100001", nombres, "Ríos", "PEDIATRIA"),
                        listarMedicos("PEDIATRIA"))
                .exigir(0, 1)
                .sinResultados();
    }

    @Test
    void rechazaUnCodigoDuplicadoAunqueCambieLaEspecialidad() {
        Salida salida = AppConsola.sesion(
                registrarMedico("100001", "Carla", "Ríos", "PEDIATRIA"),
                registrarMedico("100001", "Mario", "Soto", "CARDIOLOGIA"),
                listarMedicos("CARDIOLOGIA")).exigir(1, 1).sinResultados();

        assertEquals(List.of(), salida.registros("MEDICO"));
    }

    @Test
    void unaEspecialidadSinMedicosNoTieneResultados() {
        AppConsola.sesion(listarMedicos("CARDIOLOGIA")).exigir(0, 0).sinResultados();
    }
}
