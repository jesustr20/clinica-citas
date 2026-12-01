# 04 · Flujo de trabajo: ramas, PR y versiones

## Por qué acordar un flujo

Git permite casi cualquier forma de trabajar. Un equipo necesita acordar una para que la rama principal esté siempre sana y cada cambio quede revisado y explicado.

## Ramas de este proyecto

```mermaid
gitGraph
    commit id: "inicio"
    branch develop
    commit id: "base"
    branch feature/7-xyz
    commit
    commit
    checkout develop
    merge feature/7-xyz
    checkout main
    merge develop tag: "v0.1.0"
```

| Rama | Papel |
|---|---|
| `main` | Lo publicado. Protegida: solo se cambia con un pull request y con el CI en verde |
| `develop` | Integración del trabajo en curso. Rama por defecto del repositorio |
| `feature/<número>-<descripción>` | Un issue, una rama, vida corta |

Es una variante simplificada de *Git Flow*. Otra opción muy usada es *trunk-based development*: una sola rama principal y ramas de horas, apoyada en buenos tests.

## El ciclo de un cambio

```mermaid
flowchart LR
    I[Issue] --> R[Rama desde develop] --> C[Commits] --> P[Pull request] --> CI[CI + revisión]
    CI -->|cambios pedidos| C
    CI -->|aprobado| M[Merge] --> X[Issue cerrado]
```

```powershell
git switch develop
```

```powershell
git pull
```

```powershell
git switch -c feature/15-exportar-informes
```

```powershell
git push -u origin feature/15-exportar-informes
```

```powershell
gh pr create --base develop
```

### Cerrar issues automáticamente

Escribir `Closes #15` en la descripción del PR enlaza el PR con el issue y lo cierra **al fusionar en la rama por defecto**. Aquí esa rama es `develop`.

## Un buen pull request

- Pequeño: se revisa bien lo que cabe en la cabeza.
- Descripción con **qué** cambia, **por qué** y **cómo se probó**.
- Revisado antes por ti: lee tu propio diff.
- Sin cambios ajenos al issue.

GitHub rellena la descripción desde una **plantilla** si existe el archivo `.github/pull_request_template.md`. Un archivo `CONTRIBUTING.md` explica a cualquiera cómo colaborar.

Recibir comentarios es parte del trabajo: responde cada uno, con un cambio o con un argumento.

## Mensajes de commit: Conventional Commits

```text
<tipo>(<ámbito opcional>): <resumen en presente>

<cuerpo opcional: por qué se hizo>
```

| Tipo | Uso |
|---|---|
| `feat` | Funcionalidad nueva |
| `fix` | Corrección de un error |
| `refactor` | Cambia el diseño sin cambiar el comportamiento |
| `test` | Pruebas |
| `docs` | Documentación |
| `ci` / `build` | Pipeline y construcción |
| `chore` | Tareas de mantenimiento |

Ejemplo: `fix(carrito): evita totales negativos con cupones`.

Un cambio incompatible se marca con `!` (`feat!: ...`) o con un pie `BREAKING CHANGE:`.

## Formas de fusionar un PR

| Opción | Resultado en la historia |
|---|---|
| Merge commit | Conserva todos los commits y añade uno de unión |
| Squash | Un solo commit por PR |
| Rebase | Commits en línea recta, sin unión |

Elige una y sé consistente. Con *squash* hacia una rama de integración la historia es muy legible; entre `develop` y `main` conviene el merge commit para que no diverjan.

## Protección de ramas

GitHub puede exigir pull request, checks en verde y aprobaciones, y bloquear los `push` directos o forzados. Es una barrera técnica contra errores humanos, no una desconfianza.

## Versiones: SemVer y tags

`MAYOR.MENOR.PARCHE`

- **MAYOR**: cambios incompatibles.
- **MENOR**: funcionalidad compatible.
- **PARCHE**: correcciones.

Con `0.x.y` todo se considera todavía inestable. Un **tag** marca un commit de forma permanente:

```powershell
git tag -a v0.3.0 -m "Fase 3"
```

```powershell
git push origin v0.3.0
```

## Errores comunes

- Crear la rama desde una `develop` desactualizada.
- PR gigantes que mezclan refactor, funcionalidad y formato.
- Seguir usando una rama ya fusionada.
- Resolver un conflicto sin volver a ejecutar los tests.

## Buenas prácticas

- Una rama por issue y bórrala al fusionar.
- Integra `develop` en tu rama antes de pedir revisión.
- El mensaje explica la intención; el diff ya muestra el detalle.

## Preguntas de repaso

1. ¿Desde qué rama se crea una `feature`?
2. ¿Qué condición debe darse para que `Closes #N` cierre el issue?
3. ¿Qué diferencia hay entre `feat` y `refactor`?
4. ¿Cuándo sube el número MENOR?
5. ¿Qué aporta proteger una rama?
6. ¿Por qué son preferibles los PR pequeños?

<details>
<summary>Respuestas</summary>

1. Desde `develop` actualizada.
2. Que el PR se fusione en la rama por defecto del repositorio.
3. `feat` cambia lo que el sistema hace; `refactor` cambia cómo está hecho sin alterar el comportamiento.
4. Al añadir funcionalidad compatible con la anterior.
5. Impide cambios sin revisión ni pruebas y la pérdida accidental de historia.
6. Se revisan mejor, generan menos conflictos y es más fácil localizar y revertir un fallo.

</details>
