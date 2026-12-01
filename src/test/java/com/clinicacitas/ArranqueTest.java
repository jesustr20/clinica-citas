package com.clinicacitas;

import com.clinicacitas.apoyo.AppConsola;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Test de humo: siempre activo. */
class ArranqueTest {

    @Test
    void laAplicacionArrancaYTermina() {
        var salida = AppConsola.ejecutar("0");

        assertEquals(0, salida.codigo(), salida::toString);
    }
}
