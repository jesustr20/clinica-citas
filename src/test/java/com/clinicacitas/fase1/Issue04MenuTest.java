package com.clinicacitas.fase1;

import com.clinicacitas.apoyo.AppConsola;
import com.clinicacitas.apoyo.Salida;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("issue-4")
class Issue04MenuTest {

    @Test
    void muestraElMenuYTerminaConCero() {
        AppConsola.sesion().exigir(0, 0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", "   ", "11", "-1", "99999999999999999999", "1.5"})
    void unaOpcionInvalidaMuestraErrorYRepiteElMenu(String opcion) {
        Salida salida = AppConsola.ejecutar(opcion, "0").exigir(0, 1);

        assertTrue(salida.veces("Salir") >= 2, () -> "El menú debe mostrarse otra vez" + salida);
    }

    @Test
    void sigueFuncionandoTrasVariasEntradasInvalidas() {
        AppConsola.ejecutar("x", "y", "z", "0").exigir(0, 3);
    }

    @Test
    void ignoraLosEspaciosAlrededorDeLaOpcion() {
        AppConsola.ejecutar("  0  ").exigir(0, 0);
    }

    @Test
    void siLaEntradaSeAcabaTerminaLimpiamente() {
        AppConsola.ejecutar().terminoBien();
    }
}
