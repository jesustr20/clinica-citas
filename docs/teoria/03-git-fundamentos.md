# 03 · Git: fundamentos

## Qué es

Git es un **control de versiones distribuido**: guarda la historia de un proyecto como una serie de fotografías (*commits*). Cada copia del repositorio tiene la historia completa. GitHub es un servicio que aloja repositorios; no es Git.

## Las tres zonas

```mermaid
flowchart LR
    W["Directorio de trabajo<br/>(tus archivos)"] -->|git add| S["Área de preparación<br/>(staging)"]
    S -->|git commit| R["Repositorio local<br/>(historia)"]
    R -->|git push| O["Remoto (GitHub)"]
    O -->|git fetch| R
```

La zona de preparación permite elegir **qué** entra en cada commit, aunque hayas tocado más cosas.

```powershell
git status
```

```powershell
git diff
```

```powershell
git diff --staged
```

`diff` muestra lo no preparado; `diff --staged`, lo que se va a confirmar.

## Commits

Un commit contiene la fotografía, autor, fecha, mensaje y una referencia a su commit **padre**. Se identifica con un hash. Un buen commit hace **una sola cosa** y se entiende por su mensaje.

```powershell
git add src/main/java/com/tienda/Carrito.java
```

```powershell
git commit -m "feat: calcula el total del carrito"
```

```powershell
git log --oneline --graph --all
```

## Ramas

Una rama es un **puntero móvil** a un commit. Crear una rama es instantáneo. `HEAD` indica en cuál estás.

```mermaid
gitGraph
    commit
    commit
    branch feature
    commit
    commit
    checkout main
    commit
    merge feature
```

```powershell
git switch -c feature/42-descuentos
```

```powershell
git switch main
```

## Integrar cambios

- **Fast-forward**: la rama destino no avanzó; Git solo mueve el puntero.
- **Merge commit**: ambas avanzaron; se crea un commit con dos padres.
- **Rebase**: reescribe tus commits encima de otra base. Deja historia lineal, pero **no lo hagas con commits que otras personas ya tienen**.

## Conflictos

Aparecen cuando dos ramas cambian las mismas líneas (o una borra lo que otra edita). Git marca el archivo:

```text
<<<<<<< HEAD
precio base: 100
=======
precio base: 120
>>>>>>> feature/subida-precios
```

Resolver es **decidir** el resultado correcto, no elegir un lado a ciegas:

1. Abre el archivo y deja el contenido final, sin marcadores.
2. Compila y ejecuta los tests.
3. `git add <archivo>` y `git commit`.

Para abandonar: `git merge --abort`. IntelliJ ofrece una vista de tres columnas muy útil.

## Remotos

| Comando | Efecto |
|---|---|
| `git clone` | Copia un repositorio |
| `git fetch` | Descarga novedades sin tocar tu trabajo |
| `git pull` | `fetch` + integrar en tu rama |
| `git push -u origin rama` | Publica la rama y la enlaza |

## Deshacer

| Situación | Herramienta |
|---|---|
| Descartar cambios sin preparar de un archivo | `git restore <archivo>` (se pierden) |
| Quitar de staging | `git restore --staged <archivo>` |
| Corregir el último commit **no publicado** | `git commit --amend` |
| Revertir un commit publicado | `git revert <hash>` (crea uno nuevo) |
| Guardar a medias para cambiar de rama | `git stash` / `git stash pop` |
| Recuperar algo "perdido" | `git reflog` |

`git reset --hard` y `git push --force` destruyen trabajo: entiende qué harán antes de usarlos.

## Errores comunes

- `git add .` sin revisar y subir secretos o archivos generados.
- Mensajes como "cambios" o "arreglos".
- Trabajar directamente sobre la rama principal.
- Creer que borrar un secreto en un commit nuevo lo elimina: sigue en la historia. Hay que **revocarlo**.

## Buenas prácticas

- Revisa `git status` y `git diff --staged` antes de cada commit.
- Commits pequeños y frecuentes.
- Actualiza tu rama a menudo para que los conflictos sean pequeños.
- Mantén un `.gitignore` correcto.

## Preguntas de repaso

1. ¿Para qué sirve el área de preparación?
2. ¿Qué es una rama técnicamente?
3. ¿Diferencia entre `fetch` y `pull`?
4. ¿Cuándo no se debe hacer rebase?
5. ¿Cómo deshaces un commit que ya está en el remoto?
6. ¿Por qué se produce un conflicto?
7. Subiste una contraseña. ¿Basta con borrarla en otro commit?

<details>
<summary>Respuestas</summary>

1. Para seleccionar qué cambios forman el próximo commit.
2. Un puntero a un commit que avanza con cada nuevo commit.
3. `fetch` solo descarga; `pull` además integra en la rama actual.
4. Cuando los commits ya se compartieron y otras personas pueden tener trabajo sobre ellos.
5. Con `git revert`, que añade un commit inverso sin reescribir la historia.
6. Porque dos líneas de historia cambiaron lo mismo y Git no puede decidir.
7. No. Queda en la historia; hay que revocar la contraseña y después limpiar si procede.

</details>
