# 13 · Enums, records y composición

## Enums: un conjunto cerrado de valores

Usar texto para categorías permite errores (`"Novela"`, `"novella"`). Un `enum` hace que solo existan los valores válidos y que el compilador los verifique.

```java
public enum Genero {
    NOVELA("Estante A"),
    POESIA("Estante B"),
    ENSAYO("Estante C");

    private final String estante;

    Genero(String estante) {
        this.estante = estante;
    }

    public String estante() {
        return estante;
    }
}
```

| Operación | Resultado |
|---|---|
| `Genero.values()` | todos, en orden de declaración |
| `Genero.valueOf("NOVELA")` | la constante; **lanza excepción** si no coincide exactamente |
| `genero.name()` | su nombre |
| `a == b` | comparación correcta entre enums |

Como `valueOf` es estricto, la entrada de una persona hay que normalizarla y manejar el caso desconocido. No uses `ordinal()` para guardar o comparar: cambia si reordenas.

`EnumMap` y `EnumSet` son colecciones eficientes para enums.

En un `switch` expresión sobre un enum, si cubres todas las constantes no necesitas `default`, y al añadir una nueva el compilador te avisa.

## Records: datos inmutables

```java
public record Isbn(String valor) {
    public Isbn {
        if (valor == null || !valor.matches("[0-9]{13}")) {
            throw new IllegalArgumentException("ISBN no válido: " + valor);
        }
    }
}
```

Un record genera constructor, accesores (`valor()`), `equals`, `hashCode` y `toString`. El **constructor compacto** valida o normaliza.

La inmutabilidad es superficial: si un componente es una lista, cópiala (`List.copyOf`).

### ¿Record o clase?

| Record | Clase |
|---|---|
| transporta datos, igualdad por valor | tiene identidad propia |
| no cambia | su estado evoluciona con reglas |

Envolver un dato en un tipo propio (`Isbn` en vez de `String`) evita pasar un teléfono donde va un código y concentra la validación.

## Composición: objetos que usan objetos

```mermaid
classDiagram
    Prestamo --> Socio
    Prestamo --> Libro
    Libro --> Genero
```

```java
public record Prestamo(int numero, Socio socio, Libro libro) { }
```

Un préstamo **tiene** un socio y un libro. Guardar la referencia al objeto (o su identificador) evita copiar datos que luego quedan desactualizados.

## Reglas que involucran varios objetos

"Un socio no puede tener más de tres préstamos" no puede comprobarlo un préstamo aislado: necesita ver todos. Esa regla pertenece a quien administra el conjunto (un registro o servicio), que:

1. localiza las entidades;
2. comprueba las reglas;
3. solo entonces crea y guarda.

Si algo falla, no debe quedar nada a medias, ni gastarse un número correlativo.

## Identificadores correlativos

Un contador que vive en el administrador y avanza **cuando la operación tiene éxito**. Más adelante lo generará la base de datos.

## Composición antes que herencia

Combinar objetos ("tiene un") suele ser más flexible que heredar ("es un"). La herencia se estudia en el tema 16.

## Errores comunes

- Comparar categorías con texto libre.
- Dejar que `valueOf` reviente con la entrada de la persona usuaria.
- Records con listas mutables.
- Repartir una regla entre varias clases sin un responsable.

## Preguntas de repaso

1. ¿Qué ventaja tiene un enum sobre un `String`?
2. ¿Qué pasa con `Genero.valueOf("novela")`?
3. ¿Qué genera un record automáticamente?
4. ¿Para qué sirve el constructor compacto?
5. ¿Cuándo usarías una clase en vez de un record?
6. ¿Quién debe comprobar una regla que afecta a varios objetos?

<details>
<summary>Respuestas</summary>

1. Solo admite valores válidos y el compilador lo verifica.
2. Lanza `IllegalArgumentException`.
3. Constructor, accesores, `equals`, `hashCode` y `toString`.
4. Validar o normalizar los componentes al construir.
5. Cuando hay identidad y estado que cambia.
6. El objeto que administra el conjunto involucrado.

</details>
