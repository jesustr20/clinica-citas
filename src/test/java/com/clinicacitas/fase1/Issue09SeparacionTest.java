package com.clinicacitas.fase1;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Reglas de estructura del refactor. El comportamiento lo siguen
 * protegiendo los tests de los issues anteriores.
 */
@Tag("issue-9")
class Issue09SeparacionTest {

    private static final Path RAIZ = Path.of("src", "main", "java", "com", "clinicacitas");
    private static final Path CONSOLA = RAIZ.resolve("consola");
    private static final Path DOMINIO = RAIZ.resolve("dominio");
    private static final Path MAIN = RAIZ.resolve("Main.java");

    private static final Pattern ENTRADA_SALIDA =
            Pattern.compile("System\\s*\\.\\s*(in|out|err|console)\\b|\\bScanner\\b|\\bConsole\\b");

    @Test
    void hayClasesDeConsola() {
        assertFalse(clases(CONSOLA).isEmpty(), "El paquete 'consola' no tiene ninguna clase");
    }

    @Test
    void hayClasesDeDominio() {
        assertFalse(clases(DOMINIO).isEmpty(), "El paquete 'dominio' no tiene ninguna clase");
    }

    @Test
    void soloLaConsolaLeeYEscribe() {
        List<Path> infractoras = clases(RAIZ).stream()
                .filter(clase -> !clase.startsWith(CONSOLA) && !clase.equals(MAIN))
                .filter(clase -> ENTRADA_SALIDA.matcher(codigo(clase)).find())
                .toList();

        assertEquals(List.of(), infractoras, "Estas clases usan la consola fuera del paquete 'consola'");
    }

    @Test
    void laLogicaNoDependeDeLaConsola() {
        List<Path> infractoras = clases(RAIZ).stream()
                .filter(clase -> !clase.startsWith(CONSOLA) && !clase.equals(MAIN))
                .filter(clase -> codigo(clase).contains("com.clinicacitas.consola"))
                .toList();

        assertEquals(List.of(), infractoras, "Estas clases dependen del paquete 'consola'");
    }

    @Test
    void mainSoloArrancaLaAplicacion() {
        String main = codigo(MAIN);

        assertFalse(main.contains("Scanner"), "Main no debe leer datos");
        assertFalse(Pattern.compile("\\.\\s*print(ln|f)?\\s*\\(").matcher(main).find(),
                "Main no debe imprimir");
    }

    private static List<Path> clases(Path carpeta) {
        try (Stream<Path> rutas = Files.walk(carpeta)) {
            return rutas
                    .filter(ruta -> ruta.toString().endsWith(".java"))
                    .filter(ruta -> !ruta.endsWith("package-info.java"))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** El código fuente sin comentarios. */
    private static String codigo(Path clase) {
        try {
            return Files.readString(clase).replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*", "");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
