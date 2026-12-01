# 12 · Pruebas y depuración

## Por qué probar

Un test automático es un ejemplo ejecutable de lo que el código debe hacer. Permite cambiar sin miedo: si algo se rompe, te enteras al momento.

## Niveles

```mermaid
flowchart TB
    A["Pocas: de extremo a extremo / aceptación"] --> B["Algunas: de integración"] --> C["Muchas: unitarias"]
```

- **Unitaria**: una pieza aislada; milisegundos; señala el fallo con precisión.
- **De aceptación**: el sistema por fuera, como los tests de la Fase 1 que escriben en la consola. No dependen del diseño, pero dicen menos sobre dónde está el error.

## JUnit 5

```java
class CarritoTest {

    private Carrito carrito;

    @BeforeEach
    void preparar() {
        carrito = new Carrito();
    }

    @Test
    void unCarritoNuevoEstaVacio() {
        assertTrue(carrito.estaVacio());
    }

    @Test
    void sumaElPrecioDeLosProductos() {
        // preparar
        carrito.agregar(new Producto("lápiz", 120));
        carrito.agregar(new Producto("goma", 80));
        // actuar
        int total = carrito.total();
        // comprobar
        assertEquals(200, total);
    }

    @Test
    void rechazaCantidadesNegativas() {
        assertThrows(IllegalArgumentException.class,
                () -> carrito.agregar(new Producto("lápiz", 120), -1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rechazaNombresVacios(String nombre) {
        assertThrows(IllegalArgumentException.class, () -> new Producto(nombre, 100));
    }
}
```

El orden de `assertEquals` es **esperado, obtenido**.

Estructura *Arrange–Act–Assert*, un comportamiento por test y un nombre que lo describa.

## Cómo leer un test que falla

```text
[ERROR] CarritoTest.sumaElPrecioDeLosProductos:21 expected: <200> but was: <120>
```

Clase, método, línea, esperado y obtenido. Los tests de este proyecto añaden la **salida completa de la aplicación** al mensaje: léela.

1. Lee el nombre: qué comportamiento se esperaba.
2. Mira la entrada que usa.
3. Reproduce a mano esa misma entrada.
4. Corrige y vuelve a ejecutar todos los tests.

## Pensar en casos borde

| Familia | Preguntas |
|---|---|
| Vacío | ¿nada, solo espacios, lista vacía? |
| Límites | ¿el mínimo, el máximo, uno menos, uno más? |
| Formato | ¿signos, decimales, letras, símbolos, tildes? |
| Repetición | ¿dos veces lo mismo? |
| Orden | ¿actuar antes de que exista lo necesario? |
| Tamaño | ¿valores enormes? |
| Interrupción | ¿se corta a mitad? |

## Corregir un bug con método

1. Reproducirlo.
2. Escribir un test que falle por él.
3. Entender la causa (no el síntoma).
4. Corregir.
5. Ver el test pasar y los demás seguir en verde.

El test queda como **prueba de regresión**.

## Depurar con IntelliJ

| Acción | Atajo |
|---|---|
| Poner un punto de interrupción | clic en el margen / `Ctrl+F8` |
| Depurar | `Shift+F9` |
| Avanzar sin entrar | `F8` |
| Entrar en el método | `F7` |
| Salir del método | `Shift+F8` |
| Continuar | `F9` |
| Evaluar una expresión | `Alt+F8` |

También hay puntos de interrupción **condicionales** y **de excepción**. Depurar es contrastar hipótesis: "creo que aquí vale X"; compruébalo.

Para depurar un test, ejecútalo en modo depuración. Si la aplicación corre en un proceso aparte, el depurador del test no entra en ella: depura `Main` y escribe la misma entrada.

## Qué hace buenos a los tests

Rápidos, independientes entre sí, repetibles, claros. Un test que falla "a veces" es un problema que hay que arreglar.

La **cobertura** indica qué se ejecutó, no que esté bien comprobado.

## Errores comunes

- Probar detalles internos y romper tests con cada refactor.
- Tests sin aserciones.
- Compartir estado entre tests.
- Cambiar el test para que pase sin entender por qué fallaba.

## Preguntas de repaso

1. ¿Qué aporta un test automático frente a probar a mano?
2. ¿En qué se diferencian una prueba unitaria y una de aceptación?
3. ¿Qué indica el orden de `assertEquals`?
4. ¿Cuál es el primer paso ante un bug?
5. ¿Qué es una prueba de regresión?
6. Menciona tres familias de casos borde.
7. ¿100 % de cobertura significa sin errores?

<details>
<summary>Respuestas</summary>

1. Se repite siempre igual y al instante, y protege contra roturas futuras.
2. La unitaria aísla una pieza; la de aceptación comprueba el sistema desde fuera.
3. Primero el valor esperado y después el obtenido.
4. Reproducirlo.
5. La que impide que un error ya corregido vuelva sin avisar.
6. Por ejemplo vacíos, límites y formatos inesperados.
7. No.

</details>
