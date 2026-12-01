# 15 · Inmutabilidad y patrón Builder

## Inmutabilidad

Un objeto inmutable no cambia tras crearse. Ventajas: no hay modificaciones sorpresa, es seguro compartirlo (también entre hilos) y sus invariantes solo se comprueban una vez.

Receta: campos `private final`, sin setters, clase `final` o record, y **copias defensivas** de lo mutable. Para "cambiarlo" se crea otro.

## El problema: constructores que crecen

Una tienda de pizzas:

```java
new Pizza("mediana", "fina", null, true, false, null, 2);
```

- ¿Qué significa cada `true`?
- Dos parámetros del mismo tipo se intercambian sin que el compilador lo note.
- Las sobrecargas (**constructores telescópicos**) se multiplican con cada opción.

Alternativa con setters: el objeto queda mutable y puede usarse **a medio construir**.

## Builder

Un objeto auxiliar acumula las opciones y crea el producto completo y válido de una vez.

```java
public final class Pizza {

    private final String tamano;
    private final String masa;
    private final List<String> extras;

    private Pizza(Constructor c) {
        this.tamano = c.tamano;
        this.masa = c.masa;
        this.extras = List.copyOf(c.extras);
    }

    public static Constructor deTamano(String tamano) {
        return new Constructor(tamano);
    }

    public static final class Constructor {

        private final String tamano;                     // obligatorio
        private String masa = "tradicional";             // valor por defecto
        private final List<String> extras = new ArrayList<>();

        private Constructor(String tamano) {
            this.tamano = tamano;
        }

        public Constructor masa(String masa) {
            this.masa = masa;
            return this;
        }

        public Constructor extra(String extra) {
            extras.add(extra);
            return this;
        }

        public Pizza construir() {
            if (extras.size() > 5) {
                throw new IllegalStateException("Máximo 5 extras");
            }
            return new Pizza(this);
        }
    }
}
```

```java
Pizza pizza = Pizza.deTamano("grande")
        .masa("fina")
        .extra("albahaca")
        .construir();
```

```mermaid
sequenceDiagram
    participant C as Cliente
    participant B as Builder
    participant P as Producto
    C->>B: datos obligatorios
    C->>B: opciones (encadenadas)
    C->>B: construir()
    B->>B: validar
    B->>P: new
    B-->>C: objeto inmutable y válido
```

Piezas clave:

1. Lo obligatorio se pide al crear el builder.
2. Lo opcional tiene valor por defecto en **un solo lugar**.
3. La validación ocurre al construir.
4. El producto no tiene constructor público.

Dato: si una entrada llega vacía, decide quién traduce "vacío" a "usar el valor por defecto".

En la biblioteca estándar verás esta idea en `HttpRequest.newBuilder()` y `StringBuilder`.

## Cuándo usarlo

- Muchos parámetros, varios opcionales.
- Construcción por pasos con validación conjunta.

## Cuándo NO

- Dos o tres campos obligatorios: un constructor o un record es más claro.
- Si solo añade ceremonia. Cada patrón tiene un coste: más código que mantener.

Con records, una alternativa sencilla para pocas opciones son los métodos de fábrica estáticos con nombre.

## Un camino de creación

Si hay varias formas de crear lo mismo desde fuera, todas deberían pasar por el mismo punto para compartir reglas y valores por defecto.

## Errores comunes

- Builder que permite construir objetos inválidos.
- Reutilizar un builder y compartir su lista interna con varios productos.
- Valores por defecto repetidos en varios sitios.

## Preguntas de repaso

1. ¿Qué ventajas tiene un objeto inmutable?
2. ¿Qué es un constructor telescópico?
3. ¿Por qué no resolverlo con setters?
4. ¿Dónde se validan las reglas en un builder?
5. ¿Por qué copiar la lista en el constructor del producto?
6. ¿Cuándo no usarías Builder?

<details>
<summary>Respuestas</summary>

1. Previsible, seguro de compartir y siempre válido.
2. Una cadena de sobrecargas con cada vez más parámetros.
3. El objeto queda mutable y puede existir incompleto.
4. Al construir el producto (o en su constructor).
5. Para que cambios posteriores en el builder no alteren el producto.
6. Con pocos campos obligatorios.

</details>
