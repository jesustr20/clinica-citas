# PROGRESO

## Estado actual (2026-11-30)

- **Fase actual:** 0 (Setup, Git y CI)
- **Issues cerrados:** ninguno
- **Siguiente paso:** [#1 Preparar y documentar el entorno de desarrollo](https://github.com/jesustr20/clinica-citas/issues/1)

## Enlaces

- Repositorio: https://github.com/jesustr20/clinica-citas
- Tablero: https://github.com/users/jesustr20/projects/3/views/2

## Hecho en el montaje

- Maven con Java 21 y JUnit 5, `Main` vacío, paquetes `consola` y `dominio`, CI, `.gitignore` y `.gitattributes`.
- Ramas `main` (protegida) y `develop` (por defecto).
- Labels, 13 milestones y 100 issues (#1-#12 detallados; #13-#100 con título y resumen).
- Project con columnas Por hacer, En progreso, En revisión y Hecho.
- Especificación de la Fase 1 en `docs/especificacion/`.
- Teoría completa de las Fases 0 y 1 (`docs/teoria/`, temas 01-17).
- Tests JUnit de la Fase 1.

## Decisiones

- La teoría y los tests de la Fase 1 se escribieron durante el montaje, a petición de Jesús. **No hace falta "preparar la Fase 1"**; la regla de preparar fase por fase vuelve a aplicar desde la Fase 2.
- `develop` es la rama por defecto para que `Closes #N` cierre los issues al fusionar.
- `main` exige PR y el check `test` en verde, con 0 aprobaciones; la regla aplica también a administradores.
- Los tests de la Fase 1 son de caja negra: ejecutan la aplicación y siguen `docs/especificacion/consola.md`. El diseño interno es libre, salvo los paquetes `consola` y `dominio` desde #9.
- Los tests pendientes se excluyen con la propiedad `tests.pendientes` del `pom.xml`; cada issue quita su etiqueta. Así el CI está en verde desde el principio.
- Builder (#11) y State (#12) entran en la Fase 1; Strategy pasa a la Fase 2 (#20).

## Avisos

- Los tests de la Fase 1 no se han probado contra una solución (no se escribe código de solución). Si un test parece contradecir la especificación, se revisa el test.
- Tres comprobaciones de `Issue09SeparacionTest` pasan con el proyecto vacío; las otras dos fallan hasta hacer el refactor.
- El JDK por defecto de la máquina es el 26; usar el 21 (lo resuelve #1).

## Pendiente

- ADR `0001` (JUnit 5), a cargo de Jesús: pedirlo durante la Fase 0.
- Al cerrar la Fase 0: PR de `develop` a `main` y tag `v0.1.0`.
