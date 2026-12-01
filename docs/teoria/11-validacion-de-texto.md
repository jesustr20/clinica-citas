# 11 · Validar y normalizar texto

## Dos operaciones distintas

- **Normalizar**: llevar una entrada a su forma canónica (quitar espacios sobrantes, unificar mayúsculas).
- **Validar**: decidir si la forma canónica es aceptable.

```mermaid
flowchart LR
    E[Entrada] --> N[Normalizar] --> V{¿Válida?}
    V -- sí --> G[Guardar la forma normalizada]
    V -- no --> R[Rechazar con motivo]
```

El orden importa: si validas antes y normalizas después, puedes guardar algo que no cumple la regla.

## Lista blanca, no lista negra

Describe lo que **sí** se admite. Prohibir caracteres "malos" siempre deja huecos. Es también un principio de seguridad.

## "Vacío" tiene varias formas

| Expresión | `""` | `"   "` |
|---|---|---|
| `isEmpty()` | `true` | `false` |
| `isBlank()` | `true` | `true` |

`strip()` quita espacios Unicode de los extremos; el antiguo `trim()` solo entiende una parte.

## Los parsers son permisivos

Convertir a número **no** es validar un identificador:

| Entrada | `Long.parseLong` |
|---|---|
| `"+42"` | 42 |
| `"-42"` | -42 |
| `"007"` | 7 (se pierden los ceros) |
| dígitos de otros alfabetos | los acepta |

Un código postal, una matrícula o un número de tarjeta son **texto formado por dígitos**, no cantidades.

`Character.isDigit` y `Character.isLetter` son Unicode: aceptan mucho más que `0-9` y `a-z`.

## Expresiones regulares

| Patrón | Significa |
|---|---|
| `[A-Z]` | una letra de ese rango |
| `[0-9]` | un dígito ASCII |
| `\d` | un dígito (ASCII por defecto en Java) |
| `\s` | un espacio en blanco |
| `\p{L}` | una letra de cualquier alfabeto |
| `\p{M}` | una marca combinante (tildes sueltas) |
| `x{3}`, `x{2,5}` | repeticiones exactas o en rango |
| `x+`, `x*`, `x?` | una o más, cero o más, opcional |
| `(?:a|b)` | alternativas |

Ejemplo, un código de estantería como `BX-0042`:

```java
private static final Pattern CODIGO = Pattern.compile("[A-Z]{2}-[0-9]{4}");

boolean valido = CODIGO.matcher(codigo).matches();
```

- `matches()` exige que **todo** el texto encaje; `find()` basta con un trozo.
- En un literal Java la barra se duplica: `"\\d+"`.
- Dentro de `[...]`, el guion se pone al principio o al final para que sea literal.
- Evita repeticiones anidadas como `(a+)+`: pueden tardar muchísimo (ReDoS).

Una expresión regular no tiene por qué expresar todas las reglas. "Longitud máxima" o "al menos una letra" pueden ser comprobaciones aparte, más legibles.

## Unicode: lo que se ve igual puede no serlo

Una `é` puede ser un solo carácter o una `e` seguida de una tilde combinante. Se ven idénticas y `equals` las considera distintas. La clase `java.text.Normalizer` convierte entre formas:

- **NFC**: compone (la forma habitual para guardar).
- **NFD**: descompone en letra base + marcas.

Esto abre la puerta a comparar ignorando diacríticos: descomponer y trabajar sobre las marcas. Piensa con cuidado **qué** marcas quieres ignorar: en español, no todos los signos son opcionales; algunos distinguen letras diferentes. Investiga qué código tiene cada marca combinante.

## Mayúsculas y `Locale`

`toLowerCase()` usa el idioma del sistema; en turco, la `I` se convierte en otra letra. Para comparaciones internas usa `toLowerCase(Locale.ROOT)` o `equalsIgnoreCase`.

## Caracteres que rompen formatos

Si tu salida usa un separador (coma, barra, tabulador), un dato que lo contenga corrompe el formato. O se prohíbe o se escapa. La misma idea explica la inyección SQL y el XSS.

## Un solo lugar

Si dos conceptos comparten una regla, escríbela **una vez**. Reglas duplicadas acaban divergiendo.

## Errores comunes

- Validar el texto sin normalizar.
- Guardar el original después de validar la copia limpia.
- Usar un parser numérico como validador.
- Rechazar nombres legítimos (apóstrofos, guiones, diéresis, nombres de dos letras).

## Preguntas de repaso

1. ¿En qué orden van normalizar y validar?
2. ¿Por qué `isEmpty()` no basta?
3. ¿Qué problema tiene validar un código numérico con `parseInt`?
4. ¿Diferencia entre `matches` y `find`?
5. ¿Por qué dos textos idénticos a la vista pueden no ser iguales?
6. ¿Qué es una validación por lista blanca?

<details>
<summary>Respuestas</summary>

1. Primero normalizar, después validar.
2. No considera vacío un texto formado por espacios.
3. Acepta signos, pierde ceros iniciales, falla por rango y admite dígitos no ASCII.
4. `matches` evalúa el texto completo; `find` busca coincidencias parciales.
5. Pueden usar secuencias Unicode diferentes (compuesta o descompuesta).
6. Aceptar solo lo explícitamente permitido y rechazar el resto.

</details>
