package com.clinicacitas.apoyo;

import com.clinicacitas.Main;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * Ejecuta la aplicación en un proceso aparte, como lo haría una persona:
 * le entrega líneas por la entrada estándar y recoge todo lo que imprime.
 * Así los tests no dependen del diseño interno.
 */
public final class AppConsola {

    private static final int SEGUNDOS_MAXIMOS = 10;
    private static final int BYTES_MAXIMOS = 200_000;

    private AppConsola() {
    }

    /** Ejecuta los pasos y al final elige la opción 0. */
    @SafeVarargs
    public static Salida sesion(List<String>... pasos) {
        List<String> lineas = new ArrayList<>();
        for (List<String> paso : pasos) {
            lineas.addAll(paso);
        }
        lineas.add("0");
        return correr(lineas);
    }

    /** Ejecuta exactamente estas líneas; después la entrada se acaba. */
    public static Salida ejecutar(String... lineas) {
        return correr(List.of(lineas));
    }

    private static Salida correr(List<String> lineas) {
        try {
            Path entrada = Files.createTempFile("clinica-entrada", ".txt");
            Path salida = Files.createTempFile("clinica-salida", ".txt");
            try {
                StringBuilder texto = new StringBuilder();
                lineas.forEach(linea -> texto.append(linea).append('\n'));
                Files.writeString(entrada, texto, StandardCharsets.UTF_8);

                Process proceso = new ProcessBuilder(
                        Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                        "-Dfile.encoding=UTF-8",
                        "-Dstdin.encoding=UTF-8",
                        "-Dstdout.encoding=UTF-8",
                        "-Dstderr.encoding=UTF-8",
                        "-cp", rutaDeClases(),
                        Main.class.getName())
                        .redirectInput(entrada.toFile())
                        .redirectOutput(salida.toFile())
                        .redirectErrorStream(true)
                        .start();

                if (!proceso.waitFor(SEGUNDOS_MAXIMOS, TimeUnit.SECONDS)) {
                    proceso.destroyForcibly().waitFor();
                    fail("La aplicación no terminó en " + SEGUNDOS_MAXIMOS
                            + " segundos (¿bucle infinito?). Entrada: " + lineas);
                }
                try (InputStream flujo = Files.newInputStream(salida)) {
                    String impreso = new String(flujo.readNBytes(BYTES_MAXIMOS), StandardCharsets.UTF_8);
                    return new Salida(proceso.exitValue(), impreso);
                }
            } finally {
                Files.deleteIfExists(entrada);
                Files.deleteIfExists(salida);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Test interrumpido", e);
        }
    }

    private static String rutaDeClases() {
        try {
            return Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
