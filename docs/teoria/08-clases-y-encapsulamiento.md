# 08 · Clases, objetos y encapsulamiento

## Clase y objeto

Una **clase** describe un concepto: qué datos tiene (campos) y qué sabe hacer (métodos). Un **objeto** es un ejemplar concreto, creado con `new`.

```mermaid
classDiagram
    class Libro {
        -String isbn
        -String titulo
        -int copiasDisponibles
        +prestar()
        +devolver()
        +copiasDisponibles() int
    }
```

## Constructores e invariantes

Una **invariante** es una condición que un objeto cumple siempre. El constructor la garantiza desde el nacimiento y los métodos la mantienen.

```java
public class CuentaDePuntos {

    private final String titular;
    private int puntos;

    public CuentaDePuntos(String titular) {
        if (titular == null || titular.isBlank()) {
            throw new IllegalArgumentException("El titular es obligatorio");
        }
        this.titular = titular;
        this.puntos = 0;
    }

    public void canjear(int cantidad) {
        if (cantidad <= 0 || cantidad > puntos) {
            throw new IllegalArgumentException("Cantidad no válida: " + cantidad);
        }
        puntos -= cantidad;
    }

    public int puntos() {
        return puntos;
    }
}
```

Con este diseño **es imposible** tener una cuenta sin titular o con saldo negativo, la use quien la use.

- `this` distingue el campo del parámetro.
- `final` en un campo: se asigna una vez.

## Encapsulamiento

Ocultar el estado y ofrecer operaciones con sentido.

| Modificador | Visible desde |
|---|---|
| `private` | la propia clase |
| (ninguno) | el mismo paquete |
| `protected` | paquete y subclases |
| `public` | cualquier sitio |

Empieza por lo más restrictivo.

Un *setter* por cada campo no es encapsular: `setPuntos(-50)` rompe la regla. Prefiere operaciones del negocio (`canjear`, `acumular`) a `setX`.

### Cuidado con devolver colecciones

```java
public List<String> etiquetas() {
    return List.copyOf(etiquetas);   // quien llama no puede alterar la interna
}
```

## Dónde validar

- El objeto protege sus invariantes: es la última barrera.
- La interfaz (consola, web) traduce el error a un mensaje comprensible.

¿Cómo avisar de un dato inválido? Lanzando una excepción con mensaje claro, o devolviendo un resultado que lo describa. Lo importante es que **no se cree** un objeto a medias.

## `static` frente a instancia

Lo `static` pertenece a la clase y se comparte.

```java
private static final int MAXIMO_PRESTAMOS = 3;   // constante: bien
private static List<Libro> libros;               // estado global: problema
```

El estado global mutable dificulta probar y razonar. Crea objetos que contengan el estado y pásalos a quien los necesite.

## `toString`

Útil para depurar. La presentación para la persona usuaria suele vivir fuera de la clase de negocio.

```java
@Override
public String toString() {
    return "CuentaDePuntos[" + titular + ", " + puntos + "]";
}
```

## `null`

`null` significa "ninguna referencia" y llamar a un método sobre él lanza `NullPointerException`. No lo uses como valor normal; valida en la frontera.

## Errores comunes

- Campos públicos.
- Validar en la consola pero no en la clase (cualquier otro código se salta la regla).
- Clases "bolsa de datos" con toda la lógica fuera.
- Todo `static`.

## Buenas prácticas

- Un objeto válido desde que existe.
- `final` por defecto; mutable solo si hace falta.
- Métodos con nombres del lenguaje del negocio.

## Preguntas de repaso

1. ¿Diferencia entre clase y objeto?
2. ¿Qué es una invariante?
3. ¿Por qué un setter público puede romper el encapsulamiento?
4. ¿Qué riesgo tiene devolver la lista interna?
5. ¿Cuándo tiene sentido un campo `static`?
6. ¿Qué ocurre si el constructor lanza una excepción?

<details>
<summary>Respuestas</summary>

1. La clase es la definición; el objeto, un ejemplar en memoria.
2. Una condición que siempre se cumple en un objeto válido.
3. Permite cambiar el estado sin respetar las reglas.
4. Que código externo la modifique saltándose las validaciones.
5. Para constantes o comportamiento que no depende de ningún objeto.
6. El objeto no llega a existir para quien lo creaba.

</details>
