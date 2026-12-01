# 07 · Entrada y salida por consola

## Los tres flujos estándar

Todo proceso tiene:

| Flujo | Java | Uso |
|---|---|---|
| Entrada estándar | `System.in` | datos que recibe |
| Salida estándar | `System.out` | resultados |
| Salida de error | `System.err` | diagnósticos |

Pueden venir de un teclado, de un archivo o de otro programa. Tu programa no debería suponer que hay una persona al otro lado: los tests de este proyecto le envían las líneas desde un archivo.

## Imprimir

```java
System.out.println("Bienvenido a la biblioteca");   // con salto de línea
System.out.print("Título: ");                       // sin salto
System.out.println("Quedan %d copias".formatted(copias));
```

Los **text blocks** facilitan textos de varias líneas:

```java
String ayuda = """
        a) Prestar
        b) Devolver
        """;
```

## Leer

`Scanner` es la opción sencilla:

```java
var teclado = new Scanner(System.in);
String titulo = teclado.nextLine();
```

| Método | Lee |
|---|---|
| `nextLine()` | una línea completa, sin el salto |
| `next()` | la siguiente palabra |
| `nextInt()` | un número, **dejando el salto de línea sin consumir** |
| `hasNextLine()` | indica si queda entrada |

### La trampa de `nextInt`

Mezclar `nextInt()` y `nextLine()` provoca lecturas "vacías", y `nextInt()` lanza `InputMismatchException` con texto no numérico sin consumirlo (un bucle de reintento se queda girando). La estrategia robusta: **lee siempre líneas** y conviértelas tú.

```java
String linea = teclado.nextLine().strip();
try {
    int paginas = Integer.parseInt(linea);
} catch (NumberFormatException e) {
    System.out.println("Introduce un número entero");
}
```

`Integer.parseInt` también falla con números fuera de rango.

### Fin de la entrada

La entrada puede acabarse: `Ctrl+Z` y Enter en Windows, `Ctrl+D` en Linux, o el final de un archivo. Entonces `nextLine()` lanza `NoSuchElementException` y `hasNextLine()` devuelve `false`. Un programa profesional lo trata como una salida normal.

### Un solo lector

Crea **un** `Scanner` sobre `System.in` y compártelo. Varios lectores se reparten un búfer y pierden datos. Cerrarlo cierra también `System.in`.

## El bucle de un programa interactivo

```mermaid
flowchart TD
    A[Mostrar opciones] --> B{¿Queda entrada?}
    B -- no --> F[Terminar]
    B -- sí --> C[Leer opción]
    C --> D{¿Cuál es?}
    D -- salir --> F
    D -- válida --> E[Ejecutar] --> A
    D -- inválida --> G[Explicar el error] --> A
```

Compara la opción como texto o conviértela con cuidado; decide qué haces con espacios, vacíos y valores fuera de rango.

## Terminar el programa

Cuando `main` retorna y no quedan hilos, el proceso acaba con **código de salida 0** (éxito). Una excepción sin capturar produce un código distinto de 0. `System.exit` mata la JVM de golpe: evítalo si basta con retornar.

## Codificación y tildes

El texto viaja como bytes. Si quien escribe y quien lee usan codificaciones distintas, `ñ` se convierte en símbolos raros. Desde Java 18 la codificación por defecto es UTF-8, pero la consola de Windows puede usar otra.

- IntelliJ suele mostrarlo bien.
- En PowerShell, si ves caracteres extraños al escribir tildes, investiga `chcp 65001` y la forma de indicar el juego de caracteres al `Scanner`. Es un problema real y habitual.

## Errores comunes

- Bucle infinito cuando se acaba la entrada.
- Mezclar `nextInt` y `nextLine`.
- Reventar con una entrada inesperada.
- Mezclar lectura, reglas y escritura en el mismo método (lo corregirás más adelante).

## Buenas prácticas

- Mensajes de error que digan qué se esperaba.
- Un método pequeño para cada acción del menú.
- Separa "pedir el dato" de "usarlo".

## Preguntas de repaso

1. ¿Qué problema tiene `nextInt()` seguido de `nextLine()`?
2. ¿Cómo sabes que no quedan líneas?
3. ¿Qué lanza `Integer.parseInt("abc")`?
4. ¿Por qué usar un único `Scanner`?
5. ¿Qué significa un código de salida 0?
6. ¿Cuál es la diferencia entre `System.out` y `System.err`?

<details>
<summary>Respuestas</summary>

1. `nextInt` deja el salto de línea, y el `nextLine` siguiente devuelve una cadena vacía.
2. Con `hasNextLine()`.
3. `NumberFormatException`.
4. Cada lector acumula datos en su búfer; otro lector no los vería.
5. Que el programa terminó correctamente.
6. Son flujos separados: resultados frente a diagnósticos, y se pueden redirigir por separado.

</details>
