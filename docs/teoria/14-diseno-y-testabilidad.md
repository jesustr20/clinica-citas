# 14 · Responsabilidad única, interfaces y testabilidad

## El síntoma

Un programa que empieza en `main` acaba mezclando menú, lectura, validación, reglas y almacenamiento. Consecuencias: cuesta entenderlo, un cambio rompe otra cosa y no se puede probar sin escribir en el teclado.

## Responsabilidad única

Cada clase debe tener **un motivo para cambiar**. Pregunta: "¿qué tipo de decisión me obligaría a editar esto?".

| Decisión que cambia | Dónde debería vivir |
|---|---|
| El texto de un menú | interfaz |
| Cuántos libros puede llevar un socio | reglas del negocio |
| Dónde se guardan los datos | almacenamiento |

## Dirección de las dependencias

```mermaid
flowchart LR
    M[Main: ensambla] --> C[Consola]
    M --> D[Dominio]
    C --> D
```

La interfaz conoce al negocio; **el negocio no conoce la interfaz**. Así puedes cambiar consola por web sin tocar las reglas.

Señal de alarma: una clase de negocio que imprime o lee.

## Devolver, no imprimir

```java
// Difícil de probar: el resultado se va a la pantalla
void calcularMulta(Prestamo p) {
    System.out.println("Multa: " + p.diasDeRetraso() * 2);
}

// Fácil de probar y reutilizable
int multa(Prestamo p) {
    return p.diasDeRetraso() * 2;
}
```

¿Y los rechazos? El negocio comunica el motivo (excepción propia o un objeto resultado) y la interfaz lo convierte en mensaje.

## Interfaces

Una interfaz define **qué** se puede hacer sin decir cómo.

```java
public interface Notificador {
    void enviar(String destinatario, String mensaje);
}

public class NotificadorPorCorreo implements Notificador {
    @Override
    public void enviar(String destinatario, String mensaje) { /* ... */ }
}
```

## Inyectar dependencias

En vez de crear lo que necesita, una clase **lo recibe**:

```java
public class ServicioDeAvisos {

    private final Notificador notificador;

    public ServicioDeAvisos(Notificador notificador) {
        this.notificador = notificador;
    }

    public void avisarRetraso(Socio socio) {
        notificador.enviar(socio.correo(), "Tienes un préstamo vencido");
    }
}
```

En un test se entrega un doble que registra los mensajes:

```java
var enviados = new ArrayList<String>();
var servicio = new ServicioDeAvisos((destino, texto) -> enviados.add(destino));
```

Lo mismo vale para la entrada y salida: Java ofrece `InputStream` y `PrintStream`; en un test pueden ser `ByteArrayInputStream` y un `PrintStream` sobre un `ByteArrayOutputStream`.

El lugar donde se crean y conectan los objetos (la **raíz de composición**) suele ser `main`.

No crees una interfaz para todo: hazlo cuando haya varias implementaciones, necesites sustituir algo en tests o quieras frenar una dependencia.

## Refactorizar

Cambiar la estructura **sin cambiar el comportamiento**.

1. Tests en verde antes de empezar.
2. Un paso pequeño (extraer método, mover clase, renombrar).
3. Ejecutar tests.
4. Commit.
5. Repetir.

IntelliJ: `Ctrl+Alt+M` extraer método, `F6` mover, `Shift+F6` renombrar, `Ctrl+Alt+Shift+T` menú de refactors.

## Malos olores

Método largo, clase que lo sabe todo, código duplicado, listas largas de parámetros, `static` por todas partes, un cambio pequeño que obliga a tocar muchos archivos.

## Cuándo no

No diseñes para necesidades imaginarias. Primero lo simple que funciona; la estructura aparece cuando el problema la pide.

## Preguntas de repaso

1. ¿Qué significa "un motivo para cambiar"?
2. ¿Quién debe depender de quién entre interfaz y negocio?
3. ¿Por qué devolver valores en lugar de imprimir?
4. ¿Qué es inyectar una dependencia?
5. ¿Qué es la raíz de composición?
6. ¿Qué distingue un refactor de una funcionalidad?
7. ¿Cuándo es excesiva una interfaz?

<details>
<summary>Respuestas</summary>

1. Que la clase se ocupa de un solo tipo de decisión.
2. La interfaz depende del negocio.
3. Se puede comprobar y reutilizar desde cualquier interfaz.
4. Entregarle desde fuera lo que necesita en lugar de que lo cree.
5. El punto donde se construyen y conectan los objetos.
6. El refactor no cambia el comportamiento observable.
7. Cuando hay una sola implementación y no aporta sustitución ni límite.

</details>
