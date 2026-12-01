# Registros de decisiones de arquitectura (ADR)

Un ADR explica **una** decisión relevante: el contexto, lo que se decidió y lo que cuesta. Los escribe Jesús; la revisión es parte del PR.

## Convenciones

- Archivo: `NNNN-titulo-corto.md`, numerado desde `0001`.
- Estados: Propuesto, Aceptado, Reemplazado por NNNN.
- Un ADR aceptado no se reescribe: si la decisión cambia, se crea otro.

## Plantilla

```markdown
# NNNN. Título de la decisión

- Estado:
- Fecha:

## Contexto
¿Qué problema o fuerza obliga a decidir?

## Opciones consideradas

## Decisión

## Consecuencias
Lo que mejora, lo que empeora y lo que queda pendiente.
```

## Pendientes

- `0001`: uso de JUnit 5 como primera librería del proyecto.
