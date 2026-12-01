# 10 · Igualdad, hashCode y Optional

## Identidad frente a igualdad

```java
var a = new Matricula("ABC-123");
var b = new Matricula("ABC-123");
a == b;        // false: dos objetos distintos
a.equals(b);   // depende de cómo se haya definido equals
```

Por defecto `equals` se comporta como `==`. Tú decides qué significa "ser el mismo" para tu concepto.

## Entidades y valores

| Tipo | Es igual cuando… | Ejemplo |
|---|---|---|
| **Entidad** | coincide su identificador, aunque cambien otros datos | un vehículo identificado por su matrícula |
| **Valor** | coinciden todos sus datos | un importe con moneda |

## El contrato de `equals`

Reflexivo, simétrico, transitivo, consistente, y `x.equals(null)` es `false`.

Y la regla de oro: **si dos objetos son iguales, tienen el mismo `hashCode`**. Lo contrario no es obligatorio.

```java
public final class Vehiculo {

    private final String matricula;
    private String color;

    // constructor omitido

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        return otro instanceof Vehiculo v && matricula.equals(v.matricula);
    }

    @Override
    public int hashCode() {
        return matricula.hashCode();
    }
}
```

## Cómo usa esto un `HashMap`

```mermaid
flowchart LR
    K[clave] -->|hashCode| B[cubeta]
    B -->|equals entre los de esa cubeta| V[valor]
```

Si redefines `equals` sin `hashCode`, dos claves "iguales" caen en cubetas distintas y el mapa no las encuentra.

Si cambias un campo que participa en el hash **después** de guardar el objeto, se vuelve irrecuperable. Por eso la identidad debe ser inmutable.

IntelliJ genera estos métodos (`Alt+Insert`), pero **tú** eliges los campos. Los `record` los generan usando todos sus componentes.

## La normalización va antes

`"abc-123"` y `" ABC-123 "` son textos distintos. Si para el negocio son lo mismo, conviértelos a una forma única al crear el objeto.

## Optional

Representa "puede que haya un resultado, puede que no" de forma explícita en la firma.

```java
public Optional<Vehiculo> buscar(String matricula) {
    return Optional.ofNullable(vehiculos.get(matricula));
}
```

Consumirlo:

```java
buscar("ABC-123").ifPresentOrElse(
        vehiculo -> mostrar(vehiculo),
        () -> avisarNoEncontrado());

String color = buscar("ABC-123")
        .map(Vehiculo::color)
        .orElse("desconocido");

Vehiculo obligatorio = buscar("ABC-123")
        .orElseThrow(() -> new IllegalStateException("No existe"));
```

| Úsalo | No lo uses |
|---|---|
| como retorno de una búsqueda que puede fallar | como campo de una clase |
| | como parámetro |
| | para envolver colecciones (devuelve una vacía) |

`get()` sin comprobar es el mismo problema que `null` con otro nombre.

## Detectar duplicados

La regla "no puede haber dos con la misma clave" la debe garantizar **quien administra el conjunto**, no quien introduce los datos. Un `Map` por la clave la hace natural; recuerda que `put` sobrescribe en silencio.

## Errores comunes

- `equals(Vehiculo otro)` en lugar de `equals(Object)`: no sobrescribe nada. Usa siempre `@Override`.
- `hashCode` ausente o con campos distintos de los de `equals`.
- Igualdad basada en campos que cambian.
- `Optional.of(null)`, que lanza excepción.

## Preguntas de repaso

1. ¿Diferencia entre `==` y `equals`?
2. ¿Qué exige el contrato entre `equals` y `hashCode`?
3. ¿Qué ocurre si falta `hashCode`?
4. ¿Cómo se compara una entidad?
5. ¿Qué hace `put` con una clave existente?
6. ¿Cuándo devolverías un `Optional`?
7. ¿Para qué sirve `@Override`?

<details>
<summary>Respuestas</summary>

1. `==` compara referencias; `equals`, la igualdad definida por la clase.
2. Objetos iguales deben tener el mismo hash.
3. Los `HashMap` y `HashSet` no reconocen objetos iguales.
4. Por su identificador.
5. Sustituye el valor y devuelve el anterior.
6. Cuando una búsqueda de un único elemento puede no encontrar nada.
7. Hace que el compilador verifique que realmente se sobrescribe un método.

</details>
