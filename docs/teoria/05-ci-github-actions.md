# 05 · Integración continua con GitHub Actions

## Qué es la integración continua

Integrar los cambios a menudo y **verificar cada uno automáticamente** en una máquina limpia. Detecta pronto el "en mi ordenador funciona". La *entrega continua* (CD) va un paso más allá y despliega; llegará en la Fase 9.

## Conceptos

```mermaid
flowchart TB
    E["Evento (push, pull_request)"] --> W["Workflow (.github/workflows/*.yml)"]
    W --> J["Job (corre en un runner)"]
    J --> S1["Step: action (uses)"]
    J --> S2["Step: comando (run)"]
```

- **Runner**: máquina virtual desechable. Empieza vacía en cada job.
- **Action**: paso reutilizable (`actions/checkout`).
- Los jobs corren en paralelo salvo que declaren dependencia con `needs`.
- Si un step falla (código de salida distinto de 0), los siguientes se saltan.

## YAML en dos minutos

- La indentación con espacios define la estructura. Nunca tabuladores.
- `clave: valor` para mapas, `- elemento` para listas.
- Pon entre comillas los valores ambiguos: `'21'`, `'1.10'`.
- `|` permite varios renglones literales.

## Ejemplo comentado

```yaml
name: Verificación

on:
  push:
    branches: [main]
  pull_request:

jobs:
  construir:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v7
      - uses: actions/setup-node@v6
        with:
          node-version: '24'
      - name: Probar
        run: npm test
```

(El ejemplo es de un proyecto Node a propósito: abre el workflow de este repositorio y compáralos.)

## Condiciones de ejecución

Por defecto un step solo corre si todo lo anterior fue bien. Se cambia con `if`:

| Expresión | El step corre |
|---|---|
| `success()` | si todo fue bien (por defecto) |
| `failure()` | solo si algo falló |
| `always()` | siempre, incluso cancelado |
| `!cancelled()` | si falló o no, pero no si se canceló |

Esto es clave cuando quieres información **precisamente** cuando algo sale mal.

## Artefactos

El runner se destruye al terminar. Para conservar archivos (informes, paquetes) se suben como **artefactos** con `actions/upload-artifact`, indicando `name` y `path`, y opcionalmente `retention-days`.

## Caché

Descargar dependencias en cada ejecución es lento. `actions/setup-java` con `cache: maven` guarda el repositorio local entre ejecuciones, usando como clave el contenido de los `pom.xml`.

## Leer un fallo

1. Pestaña **Actions** (o la lista de checks del PR).
2. Abre el job rojo y el primer step que falló.
3. Busca el **primer** error, no el último.
4. Reprodúcelo en local con el mismo comando.

```powershell
gh run list --limit 5
```

```powershell
gh run view --log-failed
```

## Badges

Cada workflow ofrece una imagen con su estado:

```text
https://github.com/<usuario>/<repo>/actions/workflows/<archivo>.yml/badge.svg
```

Se inserta en Markdown como cualquier imagen, enlazando a la página del workflow. El parámetro `?branch=` elige la rama.

## Checks obligatorios

Una rama protegida puede exigir que un job concreto pase. Se identifica por el **nombre del job**: si lo renombras, la protección queda esperando un check que nunca llega.

## Seguridad

- Declara `permissions` mínimos.
- Los secretos van en *Settings → Secrets*, nunca en el YAML ni en los logs.
- Una action de terceros ejecuta código con acceso a tu repositorio: usa fuentes fiables y fija versiones.

## Errores comunes

- Scripts sin permiso de ejecución en Linux (`Permission denied`).
- Diferencias entre Windows y Linux: mayúsculas en nombres de archivo, separadores de ruta, finales de línea.
- Tests que dependen del orden, la hora o la máquina.
- Reintentar hasta que salga verde en lugar de investigar.

## Buenas prácticas

- El CI ejecuta los mismos comandos que usas en local.
- Rápido: unos pocos minutos.
- Un `main` rojo es prioridad.

## Preguntas de repaso

1. ¿Qué es un runner y qué conserva entre ejecuciones?
2. ¿Qué diferencia hay entre `uses` y `run`?
3. ¿Por qué un step que sube informes podría no ejecutarse cuando más lo necesitas?
4. ¿Para qué sirve la caché?
5. ¿Qué pasa si renombras un job que es check obligatorio?
6. Un test pasa en Windows y falla en el CI. Menciona dos causas posibles.

<details>
<summary>Respuestas</summary>

1. Una máquina temporal; no conserva nada salvo lo que guardes como caché o artefacto.
2. `uses` ejecuta una action reutilizable; `run`, comandos de terminal.
3. Porque si los tests fallan, los steps siguientes se saltan salvo que indiques una condición con `if`.
4. Para no descargar las dependencias cada vez.
5. Los PR quedan bloqueados esperando un check con el nombre antiguo.
6. Mayúsculas en rutas, finales de línea, separadores, codificación, zona horaria o permisos.

</details>
