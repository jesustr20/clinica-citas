package com.clinicacitas.apoyo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Resultado de una ejecución, leído según docs/especificacion/consola.md. */
public record Salida(int codigo, String texto) {

    public int oks() {
        return veces("OK:");
    }

    public int errores() {
        return veces("ERROR:");
    }

    public int veces(String fragmento) {
        int total = 0;
        for (int i = texto.indexOf(fragmento); i >= 0; i = texto.indexOf(fragmento, i + fragmento.length())) {
            total++;
        }
        return total;
    }

    /** Campos de cada línea de registro de ese tipo, sin incluir el tipo. */
    public List<List<String>> registros(String tipo) {
        String marca = tipo + " | ";
        List<List<String>> resultado = new ArrayList<>();
        for (String linea : texto.split("\\R")) {
            int inicio = linea.indexOf(marca);
            if (inicio >= 0) {
                String campos = linea.substring(inicio + marca.length());
                resultado.add(Arrays.asList(campos.split(" \\| ", -1)));
            }
        }
        return resultado;
    }

    /** Las citas recortadas a sus primeros campos, para tolerar campos añadidos más adelante. */
    public List<List<String>> citas(int campos) {
        return registros("CITA").stream()
                .map(cita -> {
                    assertTrue(cita.size() >= campos, () -> "Faltan campos en la cita " + cita + this);
                    return cita.subList(0, campos);
                })
                .toList();
    }

    public Salida terminoBien() {
        assertEquals(0, codigo, () -> "Código de salida distinto de 0" + this);
        assertFalse(texto.contains("Exception"), () -> "Apareció una traza de error" + this);
        assertTrue(texto.contains("Salir"), () -> "No se mostró el menú" + this);
        return this;
    }

    /** Comprueba que terminó bien y cuántas operaciones se aceptaron y rechazaron. */
    public Salida exigir(int oksEsperados, int erroresEsperados) {
        terminoBien();
        assertEquals(oksEsperados, oks(), () -> "Número de 'OK:' inesperado" + this);
        assertEquals(erroresEsperados, errores(), () -> "Número de 'ERROR:' inesperado" + this);
        return this;
    }

    public Salida sinResultados() {
        assertTrue(texto.contains("SIN RESULTADOS"), () -> "Se esperaba 'SIN RESULTADOS'" + this);
        return this;
    }

    @Override
    public String toString() {
        return "\n----- salida de la aplicación (código " + codigo + ") -----\n" + texto + "\n-----";
    }
}
