# Contrato de la consola (Fase 1)

Los tests de la Fase 1 ejecutan la aplicación como un programa aparte: le envían líneas por la entrada estándar y leen lo que imprime. Por eso **solo importa este contrato**. Nombres de clases, métodos y diseño interno son libres.

## Reglas generales

1. Texto en UTF-8. Cada dato se lee en **una línea**.
2. El programa muestra el menú, lee una opción, ejecuta la operación y vuelve al menú.
3. Una operación lee **todos** sus datos en el orden indicado, **después** valida y por último imprime **un único** resultado. No se vuelve a pedir un dato suelto.
4. Los mensajes para pedir datos son libres.
5. Con la opción `0` el programa termina con código de salida 0.
6. Si la entrada se acaba en cualquier momento (fin de archivo), el programa termina limpiamente: código 0, sin trazas de error y sin aplicar la operación incompleta.

## Marcadores reservados

| Marcador | Cuándo se imprime |
|---|---|
| `OK:` | Una operación que cambia datos terminó bien (una vez por operación) |
| `ERROR:` | Opción u operación rechazada (una vez por operación), seguido de la explicación |
| `SIN RESULTADOS` | Una consulta válida no encontró nada |

Los marcadores `OK:`, `ERROR:`, `SIN RESULTADOS`, `PACIENTE |`, `MEDICO |` y `CITA |` no pueden aparecer en el menú ni en los mensajes para pedir datos.

La palabra `Salir` aparece en el menú, una vez cada vez que se muestra, y en ningún otro sitio.

## Menú

| Opción | Operación | Datos, en orden | Issue |
|---|---|---|---|
| 1 | Registrar paciente | documento, nombres, apellidos, teléfono | #5 |
| 2 | Listar pacientes | (ninguno) | #5 |
| 3 | Buscar paciente por documento | documento | #6 |
| 4 | Buscar pacientes por nombre | texto | #6 |
| 5 | Registrar médico | código, nombres, apellidos, especialidad | #8 |
| 6 | Listar médicos por especialidad | especialidad | #8 |
| 7 | Reservar cita | documento, código de médico, turno | #10 |
| 8 | Listar citas | (ninguno) | #10 |
| 9 | Cambiar estado de una cita | id de la cita, nuevo estado | #12 |
| 10 | Reservar cita con detalles | documento, código, turno, motivo, notas, prioridad, canal | #11 |
| 0 | Salir | (ninguno) | #4 |

- Los espacios alrededor del número de opción se ignoran.
- Cualquier otra entrada en el menú produce `ERROR:` y se vuelve a mostrar el menú.
- Una opción todavía no implementada puede responder con el texto que quieras.
- En la opción 10, un dato opcional se omite dejando la línea vacía.
- Al escribir un estado no importan mayúsculas ni tildes, y `NO_ASISTIO` puede escribirse como `no asistió`.

## Formato de los registros

Un registro por línea. Los campos se separan con exactamente ` | ` (espacio, barra, espacio) y no llevan espacios sobrantes.

```text
PACIENTE | documento | nombres | apellidos | telefono
MEDICO | codigo | nombres | apellidos | ESPECIALIDAD
CITA | id | documento | codigo | turno | ESTADO
```

Desde el issue #11 la línea de cita añade cuatro campos al final:

```text
CITA | id | documento | codigo | turno | ESTADO | PRIORIDAD | CANAL | motivo | notas
```

- Los listados respetan el orden de registro.
- Especialidad, estado, prioridad y canal se imprimen en mayúsculas, sin tildes y con guion bajo.
