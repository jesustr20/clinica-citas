# 17 · Patrón State

## Máquinas de estados

Muchas cosas tienen un **ciclo de vida**: un número finito de estados y reglas sobre cómo pasar de uno a otro. Un reproductor de música:

```mermaid
stateDiagram-v2
    [*] --> Detenido
    Detenido --> Reproduciendo: reproducir
    Reproduciendo --> EnPausa: pausar
    EnPausa --> Reproduciendo: reproducir
    Reproduciendo --> Detenido: detener
    EnPausa --> Detenido: detener
```

Dibujar el diagrama y la **tabla de transiciones** antes de programar descubre casos olvidados:

| Estado \ Acción | reproducir | pausar | detener |
|---|---|---|---|
| Detenido | Reproduciendo | ✗ | ✗ |
| Reproduciendo | ✗ | EnPausa | Detenido |
| EnPausa | Reproduciendo | ✗ | Detenido |

Cada celda es una decisión y un posible test.

## El problema

Con banderas:

```java
boolean reproduciendo;
boolean enPausa;   // ¿y si ambas son true?
```

Con condicionales: cada método repite un `switch` sobre el estado, y añadir uno nuevo obliga a revisarlos todos. Olvidar uno es un bug silencioso.

Primera mejora: un `enum` (imposible estar en dos estados a la vez).

## El patrón

Cada estado es un objeto que sabe qué se puede hacer desde él.

```mermaid
classDiagram
    class Reproductor {
        -Estado estado
        +reproducir()
        +pausar()
    }
    class Estado {
        <<interface>>
        +reproducir() Estado
        +pausar() Estado
    }
    Reproductor --> Estado
    Estado <|.. Detenido
    Estado <|.. Reproduciendo
    Estado <|.. EnPausa
```

```java
public interface Estado {
    default Estado reproducir() {
        throw new IllegalStateException("No se puede reproducir ahora");
    }

    default Estado pausar() {
        throw new IllegalStateException("No se puede pausar ahora");
    }
}

public final class Detenido implements Estado {
    @Override
    public Estado reproducir() {
        return new Reproduciendo();
    }
}

public final class Reproductor {
    private Estado estado = new Detenido();

    public void reproducir() {
        estado = estado.reproducir();
    }

    public void pausar() {
        estado = estado.pausar();
    }
}
```

- El **contexto** delega; no pregunta en qué estado está.
- Por defecto todo está prohibido; cada estado habilita lo suyo.
- Si una operación falla, el estado no cambia.

## Variantes

| Enfoque | Bueno cuando |
|---|---|
| Enum + tabla de transiciones permitidas | solo importa si se puede pasar de A a B |
| Enum con métodos por constante | poco comportamiento por estado |
| Interfaz/sealed con una clase por estado | cada estado tiene comportamiento o datos propios |

Elige la más simple que cumpla y sé capaz de justificarlo.

## Preguntas que el estado debe responder

A veces otras reglas dependen del estado ("¿esta plaza sigue ocupada?"). Es mejor preguntárselo al estado (`ocupaPlaza()`) que comparar nombres en varios sitios.

## State frente a Strategy

Estructura parecida, intención distinta: en **State** el objeto cambia de comportamiento solo, al transicionar; en **Strategy** quien lo usa elige un algoritmo.

## Cuándo NO

- Dos estados y una regla trivial.
- Si el patrón multiplica clases vacías sin aclarar nada.

## Errores comunes

- Cambiar el estado desde fuera con un setter, saltándose las reglas.
- Olvidar los estados finales y las transiciones a sí mismo.
- Cambiar el estado antes de comprobar que la operación es válida.

## Preguntas de repaso

1. ¿Qué es una máquina de estados?
2. ¿Qué riesgo tienen varias banderas booleanas?
3. ¿Qué hace el contexto en el patrón State?
4. ¿Qué es un estado final?
5. ¿En qué se diferencia de Strategy?
6. ¿Cuándo bastaría un enum?
7. ¿Para qué sirve la tabla de transiciones?

<details>
<summary>Respuestas</summary>

1. Un conjunto finito de estados con transiciones definidas.
2. Permiten combinaciones imposibles.
3. Delega el comportamiento en el estado actual y guarda el siguiente.
4. Uno del que no se puede salir.
5. En State las transiciones cambian el comportamiento; en Strategy se elige desde fuera.
6. Cuando el comportamiento por estado es mínimo.
7. Para cubrir todas las combinaciones y derivar los tests.

</details>
