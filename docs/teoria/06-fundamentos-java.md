# 06 · Fundamentos del lenguaje

## Tipos

Java es de **tipado estático**: cada variable tiene un tipo conocido al compilar.

| Primitivo | Contiene |
|---|---|
| `int`, `long` | enteros (32 y 64 bits) |
| `double` | decimales binarios aproximados |
| `boolean` | `true` / `false` |
| `char` | una unidad UTF-16 |

El resto son **tipos de referencia** (`String`, arrays, tus clases): la variable guarda una referencia a un objeto, o `null`.

```java
int unidades = 3;
double precio = 4.50;
String titulo = "Rayuela";
var autores = new String[] {"Cortázar"};   // var: el compilador deduce el tipo
```

Para dinero no uses `double` (`0.1 + 0.2 != 0.3`); usa `BigDecimal` o enteros en céntimos.

Los enteros **desbordan en silencio**: `Integer.MAX_VALUE + 1` es negativo.

## Operadores

- Aritméticos: `+ - * / %`. La división entre enteros trunca: `7 / 2 == 3`.
- Comparación: `== != < <= > >=`.
- Lógicos: `&& || !`, con **cortocircuito**: en `a != null && a.length() > 0` la segunda parte solo se evalúa si la primera es cierta.

## Strings

Son **inmutables**: cada método devuelve uno nuevo.

```java
String entrada = "  Hola  ";
entrada.strip();                  // se pierde: no modifica 'entrada'
String limpia = entrada.strip();  // "Hola"
```

| Método | Para qué |
|---|---|
| `length()`, `isEmpty()`, `isBlank()` | tamaño y vacío |
| `strip()` | quitar espacios de los extremos |
| `contains`, `startsWith`, `indexOf` | buscar |
| `toUpperCase`, `toLowerCase` | cambiar mayúsculas (indica `Locale` si es para comparar) |
| `split`, `String.join` | partir y unir |
| `formatted` | construir texto: `"%s x%d".formatted(titulo, 2)` |

**Compara contenido con `equals`**, nunca con `==`, que compara referencias.

Para construir texto dentro de un bucle usa `StringBuilder`.

## Control de flujo

```java
if (stock == 0) {
    avisar();
} else if (stock < 5) {
    reponer();
} else {
    vender();
}
```

`switch` moderno, con flechas y sin `break`:

```java
String estante = switch (genero) {
    case "novela", "poesía" -> "A";
    case "ensayo" -> "B";
    default -> "C";
};
```

Como **expresión** devuelve un valor y el compilador exige cubrir todos los casos.

Bucles:

```java
for (int i = 0; i < 10; i++) { }
for (String autor : autores) { }
while (quedanPedidos()) { }
do { intentar(); } while (!listo);
```

`break` sale del bucle más cercano; `continue` salta a la siguiente vuelta. Dentro de un `switch` en un bucle, piensa bien de cuál sales.

## Métodos

```java
static double totalConImpuesto(double base, double tasa) {
    if (base < 0) {
        throw new IllegalArgumentException("La base no puede ser negativa");
    }
    return base * (1 + tasa);
}
```

Java pasa **siempre por valor**. Con objetos, el valor copiado es la referencia: puedes modificar el objeto, pero reasignar el parámetro no afecta a quien llamó.

## Excepciones (introducción)

Cuando algo impide continuar se lanza una excepción. Si nadie la captura, el programa termina mostrando una **traza**.

```java
try {
    int cantidad = Integer.parseInt(texto);
} catch (NumberFormatException e) {
    System.out.println("Eso no es un número");
}
```

Lee la traza de arriba abajo: tipo, mensaje y la primera línea que sea **tu** código. Se estudian a fondo en la Fase 3.

## Convenciones

- Clases `PascalCase`, métodos y variables `camelCase`, constantes `MAYUSCULAS_CON_GUION`.
- Los nombres dicen la intención: `diasDeRetraso`, no `d`.
- Evita "números mágicos": dales nombre con una constante.

## Errores comunes

- Comparar `String` con `==`.
- Olvidar que `strip()` y compañía devuelven un valor.
- Capturar `Exception` y no hacer nada.
- Métodos largos que hacen varias cosas.

## Preguntas de repaso

1. ¿Diferencia entre un tipo primitivo y uno de referencia?
2. ¿Cuánto vale `9 / 4`? ¿Y `9 % 4`?
3. ¿Por qué `a == b` puede ser falso con dos textos iguales?
4. ¿Qué es el cortocircuito?
5. ¿Qué ventaja tiene el `switch` como expresión?
6. ¿Puede un método cambiar a qué objeto apunta la variable de quien llama?
7. ¿Qué pasa con `Integer.parseInt("12 ")`?

<details>
<summary>Respuestas</summary>

1. El primitivo guarda el valor; la referencia apunta a un objeto y puede ser `null`.
2. `2` y `1`.
3. `==` compara si son el mismo objeto, no si tienen el mismo contenido.
4. `&&` y `||` no evalúan el segundo operando si el primero ya decide el resultado.
5. Devuelve un valor, no hay caídas accidentales y obliga a cubrir todos los casos.
6. No: se pasa una copia de la referencia.
7. Lanza `NumberFormatException` por el espacio.

</details>
