# clinica-citas

Sistema de gestión de citas médicas construido como **proyecto de aprendizaje de largo plazo**: de practicante a senior con perfil backend/DevOps. Empieza como un programa de consola en Java 21 sin frameworks y crece fase a fase hasta tener base de datos, API, seguridad, despliegue, nube y front.

## Mapa de fases

| Fase | Tema | Issues | Versión |
|---|---|---|---|
| 0 | Setup, Git y CI | 3 | v0.1.0 |
| 1 | Bases de Java y POO en consola | 9 | v0.2.0 |
| 2 | Lógica de agenda y `java.time` | 9 | v0.3.0 |
| 3 | Archivos, excepciones y refactor a capas | 7 | v0.4.0 |
| 4 | SQL, JDBC y PostgreSQL | 8 | v0.5.0 |
| 5 | API HTTP con `HttpServer`, REST y OpenAPI | 9 | v0.6.0 |
| 6 | Seguridad | 8 | v0.7.0 |
| 7 | Concurrencia y rendimiento | 8 | v0.8.0 |
| 8 | Calidad y observabilidad | 8 | v0.9.0 |
| 9 | DevOps: Docker, CI/CD, entornos y deploy en Render | 9 | v0.10.0 |
| 10 | AWS con Terraform y Floci | 8 | v0.11.0 |
| 11 | Front en TypeScript puro | 6 | v0.12.0 |
| 12 | Front en Angular | 8 | v0.13.0 |

Meta realista: terminar al menos la Fase 5.

## Requisitos

- JDK 21
- Maven (el issue #1 añade el Maven Wrapper)
- Git y, opcionalmente, GitHub CLI

## Construir y probar

```powershell
mvn test
```

```powershell
java -cp target/classes com.clinicacitas.Main
```

### Tests por issue

Los tests de issues que no se han empezado están desactivados mediante la propiedad `tests.pendientes` del `pom.xml`. **Al empezar un issue, quita su etiqueta de esa lista**: sus tests fallarán hasta que lo implementes.

Para ver todos, incluidos los pendientes:

```powershell
mvn test "-Dtests.pendientes=ninguno"
```

## Forma de trabajar

1. Elige el siguiente issue y lee la teoría que enlaza.
2. Crea `feature/<número>-<descripción>` desde `develop`.
3. Implementa, haz commits pequeños y abre un PR hacia `develop` con `Closes #N`.
4. Pide revisión.
5. Al cerrar la fase: PR de `develop` a `main` y tag de versión.

`main` está protegida (solo vía PR y con el CI en verde). `develop` es la rama por defecto.

## Documentación

| Carpeta o archivo | Contenido |
|---|---|
| [docs/teoria](docs/teoria/README.md) | Teoría por tema |
| [docs/especificacion](docs/especificacion/README.md) | Reglas y contratos independientes del lenguaje |
| [docs/adr](docs/adr/README.md) | Decisiones de arquitectura |
| [docs/PROGRESO.md](docs/PROGRESO.md) | Estado actual |
| [PLAN_MAESTRO.md](PLAN_MAESTRO.md) | Plan completo |
