# Reglas de negocio (Fase 1)

Entre paréntesis, el issue en el que cada regla pasa a ser obligatoria.

## Reglas generales para los datos de texto

- Los datos obligatorios no pueden estar vacíos (#5).
- Los espacios al inicio y al final de cualquier dato se ignoran (#7).
- Un dato formado solo por espacios o tabuladores está vacío (#7).
- El carácter `|` no está permitido en ningún dato (#7, #11).

## Paciente

| Dato | Regla |
|---|---|
| documento | Exactamente 8 dígitos (#5). Solo `0`-`9` ASCII: sin signos, espacios intermedios ni dígitos de otros alfabetos (#7). Los ceros a la izquierda forman parte del documento (#7). Único (#6). |
| nombres | Obligatorio (#5). Solo letras (incluidas tildes, `ñ` y `ü`), espacios, apóstrofos y guiones; al menos una letra; máximo 50 caracteres; varios espacios seguidos se guardan como uno (#7). |
| apellidos | Mismas reglas que nombres. |
| teléfono | Exactamente 9 dígitos (#5), solo `0`-`9` ASCII (#7). |

## Búsqueda de pacientes

- Por documento: coincidencia exacta (#6).
- Por nombre: el texto buscado aparece dentro de `nombres apellidos`, sin distinguir mayúsculas (#6). Una búsqueda vacía es un error (#6).
- La búsqueda por nombre ignora tildes, diéresis y espacios sobrantes (#7). La `ñ` es una letra distinta de la `n`: buscar `pena` no encuentra `Peña` (#7).

## Médico (#8)

| Dato | Regla |
|---|---|
| código | Exactamente 6 dígitos. Único. |
| nombres, apellidos | Mismas reglas que en paciente. |
| especialidad | `MEDICINA_GENERAL`, `PEDIATRIA`, `CARDIOLOGIA` o `DERMATOLOGIA`. Al escribirla no importan mayúsculas ni tildes, y el guion bajo puede escribirse como espacio. |

## Cita

### Reserva (#10)

- El paciente y el médico deben existir.
- El turno es un número entero de 1 a 16. Las fechas reales llegan en la Fase 2.
- Un médico no puede tener dos citas activas en el mismo turno.
- Un paciente no puede tener dos citas activas en el mismo turno.
- Cada cita recibe un identificador correlativo desde 1. Una reserva rechazada no consume identificador.
- Una cita nueva queda `PROGRAMADA`.

### Datos opcionales (#11)

| Dato | Valores | Si no se indica |
|---|---|---|
| motivo | Hasta 100 caracteres | `-` |
| notas | Hasta 250 caracteres | `-` |
| prioridad | `NORMAL`, `URGENTE` | `NORMAL` |
| canal | `PRESENCIAL`, `TELEFONO`, `WEB` | `PRESENCIAL` |

En prioridad y canal no importan mayúsculas ni tildes. Un valor inválido rechaza la reserva completa.

### Ciclo de vida (#12)

```mermaid
stateDiagram-v2
    [*] --> PROGRAMADA
    PROGRAMADA --> CONFIRMADA
    PROGRAMADA --> CANCELADA
    CONFIRMADA --> ATENDIDA
    CONFIRMADA --> CANCELADA
    CONFIRMADA --> NO_ASISTIO
    ATENDIDA --> [*]
    CANCELADA --> [*]
    NO_ASISTIO --> [*]
```

- Cualquier otra transición se rechaza y la cita no cambia, incluida la transición al mismo estado.
- `ATENDIDA`, `CANCELADA` y `NO_ASISTIO` son finales.
- Una cita está **activa** si no está `CANCELADA`: solo cancelar libera el turno.
