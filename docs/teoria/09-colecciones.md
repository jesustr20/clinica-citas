# 09 · Colecciones

## Por qué no bastan los arrays

Un array tiene tamaño fijo y pocas operaciones. El *Collections Framework* ofrece estructuras que crecen y expresan intención.

```mermaid
flowchart TD
    C[Collection] --> L["List: con orden y repetidos"]
    C --> S["Set: sin repetidos"]
    C --> Q["Queue / Deque: colas y pilas"]
    M["Map: clave → valor (no es Collection)"]
```

## Elegir

| Necesito | Tipo habitual |
|---|---|
| Secuencia ordenada por inserción, acceso por posición | `ArrayList` |
| Evitar repetidos | `HashSet` |
| Evitar repetidos conservando el orden de llegada | `LinkedHashSet` |
| Buscar por una clave | `HashMap` |
| Buscar por clave **y** recorrer en orden de inserción | `LinkedHashMap` |
| Mantener ordenado por valor | `TreeSet`, `TreeMap` |

**`HashMap` y `HashSet` no garantizan ningún orden.** Que parezca ordenado en tus pruebas es casualidad.

## Declara por la interfaz

```java
List<String> titulos = new ArrayList<>();
Map<String, Libro> catalogo = new LinkedHashMap<>();
```

Así puedes cambiar la implementación sin tocar el resto.

## Operaciones básicas

```java
titulos.add("Ficciones");
titulos.get(0);
titulos.contains("Ficciones");   // recorre la lista
titulos.size();

catalogo.put(isbn, libro);       // sobrescribe si la clave existía
catalogo.putIfAbsent(isbn, libro);
catalogo.get(isbn);              // null si no está
catalogo.containsKey(isbn);
catalogo.values();
```

## Coste

| Operación | `ArrayList` | `HashMap` |
|---|---|---|
| Añadir al final / insertar | rápido | rápido |
| Buscar por contenido / clave | recorre todo (O(n)) | casi inmediato (O(1)) |

Con diez elementos da igual; con un millón no. Elige según cómo vayas a consultar.

## Recorrer y filtrar

```java
List<Libro> disponibles = new ArrayList<>();
for (Libro libro : libros) {
    if (libro.copiasDisponibles() > 0) {
        disponibles.add(libro);
    }
}
```

Con **streams** (se profundizan más adelante):

```java
List<String> titulosCortos = libros.stream()
        .filter(libro -> libro.paginas() < 150)
        .map(Libro::titulo)
        .toList();
```

## Modificar mientras recorres

Quitar elementos dentro de un *for-each* lanza `ConcurrentModificationException`. Usa `removeIf`:

```java
pedidos.removeIf(Pedido::estaVacio);
```

## Colecciones inmutables

```java
List<String> fijos = List.of("A", "B");      // add() lanza excepción
List<Libro> copia = List.copyOf(libros);     // foto independiente
```

`List.of` y `toList()` no admiten modificaciones; `List.of` tampoco `null`.

## Colección vacía, no `null`

Un método que busca varias cosas devuelve una lista vacía cuando no hay ninguna. Quien llama no necesita comprobaciones especiales.

## Errores comunes

- Mantener dos estructuras paralelas que se desincronizan (por ejemplo, tres listas con nombres, precios y stock en lugar de una lista de objetos).
- Confiar en el orden de un `HashMap`.
- Exponer la colección interna.
- Usar como clave un objeto sin `equals`/`hashCode` correctos (siguiente tema).

## Preguntas de repaso

1. ¿Diferencia entre `List` y `Set`?
2. ¿Qué devuelve `get` en un `Map` si la clave no existe?
3. ¿Qué implementación elegirías para buscar por clave y listar en orden de alta?
4. ¿Por qué declarar `List` y no `ArrayList`?
5. ¿Qué pasa si borras dentro de un for-each?
6. ¿Por qué devolver una lista vacía en vez de `null`?

<details>
<summary>Respuestas</summary>

1. `List` conserva orden y admite repetidos; `Set` no admite repetidos.
2. `null`.
3. `LinkedHashMap`.
4. Para depender del contrato y poder cambiar la implementación.
5. `ConcurrentModificationException` (en la mayoría de casos).
6. Evita comprobaciones y errores `NullPointerException`.

</details>
