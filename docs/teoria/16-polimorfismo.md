# 16 · Polimorfismo

## La idea

**Un mismo mensaje, comportamientos distintos** según el objeto que lo recibe. Quien llama no necesita saber cuál es.

```mermaid
classDiagram
    class MetodoDeEnvio {
        <<interface>>
        +coste(int gramos) int
    }
    MetodoDeEnvio <|.. EnvioNormal
    MetodoDeEnvio <|.. EnvioUrgente
    MetodoDeEnvio <|.. RecogidaEnTienda
```

```java
public interface MetodoDeEnvio {
    int coste(int gramos);
}

public class EnvioUrgente implements MetodoDeEnvio {
    @Override
    public int coste(int gramos) {
        return 900 + gramos / 100 * 20;
    }
}
```

```java
int total = metodo.coste(paquete.gramos());   // no hay if ni switch
```

La decisión de qué código ejecutar se toma en ejecución (**despacho dinámico**).

## Herencia

```java
public abstract class Publicacion {
    protected final String titulo;

    protected Publicacion(String titulo) {
        this.titulo = titulo;
    }

    public abstract int diasDePrestamo();

    public String etiqueta() {
        return titulo + " (" + diasDePrestamo() + " días)";
    }
}

public class Revista extends Publicacion {
    public Revista(String titulo) {
        super(titulo);
    }

    @Override
    public int diasDePrestamo() {
        return 7;
    }
}
```

| | Interfaz | Clase abstracta |
|---|---|---|
| Estado propio | no | sí |
| Cuántas se pueden usar | varias | una |
| Propósito | un contrato | compartir base común |

Las interfaces pueden tener métodos `default`.

## Sustitución (Liskov)

Un subtipo debe poder usarse donde se espera el tipo base **sin sorpresas**. Si una subclase lanza "operación no soportada" donde el contrato promete funcionar, la jerarquía está mal pensada.

## Composición antes que herencia

La herencia acopla fuertemente: un cambio en la base afecta a todas las hijas. Úsala cuando haya una relación "es un" real y estable; si solo quieres reutilizar código, compón.

## Condicionales repetidos

```java
// el mismo switch aparece en coste(), plazo(), descripción()...
switch (tipo) { case NORMAL -> ...; case URGENTE -> ...; }
```

Si cada tipo nuevo obliga a buscar todos esos `switch`, el polimorfismo reúne todo lo de un tipo en un solo sitio (principio **abierto/cerrado**: añadir sin modificar).

Un `switch` aislado sobre un enum está bien. El problema es la repetición.

## Jerarquías cerradas: `sealed`

```java
public sealed interface Pago permits Efectivo, Tarjeta { }
public record Efectivo(int importe) implements Pago { }
public record Tarjeta(String ultimosDigitos) implements Pago { }

String texto = switch (pago) {
    case Efectivo e -> "Efectivo " + e.importe();
    case Tarjeta t -> "Tarjeta " + t.ultimosDigitos();
};
```

El compilador comprueba que cubres todos los casos.

## Enums con comportamiento

Cada constante puede implementar un método:

```java
public enum Talla {
    CHICA { int centimetros() { return 90; } },
    GRANDE { int centimetros() { return 110; } };

    abstract int centimetros();
}
```

## Errores comunes

- Preguntar `instanceof` en cadena para decidir qué hacer.
- Jerarquías profundas.
- Subclases que anulan lo que heredan.
- Llamar desde un constructor a un método sobrescribible.

## Preguntas de repaso

1. ¿Qué es el polimorfismo?
2. ¿Cuándo usarías una clase abstracta en lugar de una interfaz?
3. ¿Qué exige el principio de sustitución?
4. ¿Qué indica un `switch` repetido sobre el mismo tipo?
5. ¿Qué aporta `sealed`?
6. ¿Por qué preferir composición?

<details>
<summary>Respuestas</summary>

1. Que objetos distintos respondan de forma propia a la misma operación.
2. Cuando los subtipos comparten estado o implementación base.
3. Que un subtipo funcione donde se espera el tipo base sin romper sus promesas.
4. Que ese comportamiento quizá debería vivir en cada tipo.
5. Un conjunto cerrado de implementaciones que el compilador puede verificar.
6. Acopla menos y permite combinar comportamientos.

</details>
