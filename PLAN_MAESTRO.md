# PLAN_MAESTRO.md — clinica-citas

Sistema de gestión de citas médicas. Proyecto de aprendizaje de largo plazo: Jesús escribe todo el código; Claude prepara estructura, enunciados, teoría, tests y revisiones (ver CLAUDE.md).

## 1. Repo
Crear `TU_USUARIO/clinica-citas` (público) en la carpeta actual, que ya contiene CLAUDE.md y PLAN_MAESTRO.md (conservarlos y commitearlos). Incluir:
- `pom.xml` (Java 21, JUnit 5), estructura de paquetes vacía, un `Main` que compile.
- README con el objetivo del proyecto y el mapa de fases.
- `.gitignore` para Java, Maven e IntelliJ.
- Workflow de GitHub Actions que corra `mvn test` en cada push y PR.
- `docs/PROGRESO.md` inicial.

## 2. Ramas
`main` (protegida, solo vía PR) y `develop`. Trabajo en `feature/<numero>-<descripcion>` con PR hacia `develop`. Al cerrar cada fase, PR de `develop` a `main` y tag de versión.

## 3. Labels
- Nivel: practicante, junior, semi-senior, senior.
- Tipo: feature, bug, refactor, cambio-requisito, devops, docs, frontend.
- Fase: fase-0 a fase-12.

## 4. Milestones (~100 issues)
| Fase | Tema | Issues |
|---|---|---|
| 0 | Setup, Git y CI | 3 |
| 1 | Bases de Java y POO en consola | 9 |
| 2 | Lógica de agenda y java.time | 9 |
| 3 | Archivos, excepciones y refactor a capas | 7 |
| 4 | SQL, JDBC y PostgreSQL | 8 |
| 5 | API HTTP con HttpServer del JDK, REST y OpenAPI | 9 |
| 6 | Seguridad | 8 |
| 7 | Concurrencia y rendimiento | 8 |
| 8 | Calidad y observabilidad | 8 |
| 9 | DevOps: Docker, CI/CD, entornos y deploy en Render | 9 |
| 10 | AWS con Terraform y emulador local Floci | 8 |
| 11 | Front en TypeScript puro, sin frameworks | 6 |
| 12 | Reescritura del front en Angular | 8 |

## 5. Tablero
Un GitHub Project con columnas Por hacer, En progreso, En revisión y Hecho, con el workflow integrado que mueve a Hecho los issues cerrados.

## 6. Issues
- Fases 0 y 1: detallados al 100%. Cada uno con contexto de negocio, requisitos, criterios de aceptación, casos borde, temas que practica, enlaces a la teoría, estimación (S/M/L) y la indicación de usar `Closes #N` en el PR.
- Fases 2 a 12: solo título y resumen corto. Se detallan al empezar cada fase según el código real.
- Mezclar tipos y subir la dificultad de forma progresiva. Los bugs surgen de tests nuevos que descubren casos que el código no cubría.

## 7. Tests
- JUnit solo para la fase actual. Verifican comportamiento sin imponer la implementación y fallan hasta que Jesús implemente.
- Desde la Fase 5: tests de aceptación HTTP en formato neutro al lenguaje (por ejemplo Hurl) en `tests/aceptacion/`.

## 8. Teoría
`docs/teoria/`, un Markdown por tema numerado en orden de aprendizaje, y `docs/teoria/README.md` como índice por fase. Solo los temas de la fase actual se escriben completos. Cada archivo:
- Explicación desde cero que llegue a nivel profesional.
- Ejemplos con un dominio distinto a la clínica (nunca la solución de un issue).
- Errores comunes y buenas prácticas.
- Diagramas en Mermaid cuando ayuden.
- 5 a 10 preguntas de repaso con respuestas en un bloque `<details>`.
Cada issue enlaza los archivos que hay que leer antes de resolverlo.

## 9. Arquitectura y patrones
Introducirlos de forma progresiva y solo cuando el código lo justifique, preferentemente con issues de tipo cambio-requisito que hagan evidente el problema antes de la solución.
- Fases 1-2 sin arquitectura formal. Fase 3: capas. Fase 4: repositorio. Fase 5: hexagonal. Fase 8: nociones de Clean Architecture y DDD básico.
- Patrones: Builder, State y Strategy (1-2); Factory, Template Method y Singleton (3); Repository, Unit of Work y DTO (4); Front Controller, Chain of Responsibility e inyección de dependencias manual (5); Observer, Decorator y Adapter (7-8).
- Cada arquitectura y patrón tiene su teoría: el problema que resuelve, cuándo usarlo y cuándo NO.
- Solo en teoría (sin implementar): microservicios, event-driven y CQRS, explicando cuándo convienen.

## 10. Especificación independiente del lenguaje
`docs/especificacion/` con reglas de negocio, contrato OpenAPI (desde la Fase 5) y esquema SQL, sin depender de Java. Objetivo: reimplementar el proyecto en otro lenguaje reusando la especificación y los tests de aceptación.

## 11. ADRs
`docs/adr/`. Cada decisión de arquitectura relevante la escribe Jesús como ADR; Claude le pide escribirla cuando corresponde y la revisa.

## 12. DevOps y cloud
- Fase 9: Docker, docker-compose (app + PostgreSQL), CI/CD completo, entornos dev/staging/prod con variables de entorno y deploy en Render.
- Fase 10: Terraform contra Floci (emulador local de AWS, MIT, sin cuenta) como servicio en docker-compose con versión fijada (nunca latest). S3 para documentos adjuntos, SQS para notificaciones de citas y Lambda (Java) para recordatorios. La teoría incluye las diferencias entre un emulador y AWS real. Al final, deploy real opcional con créditos gratuitos de AWS, alertas de presupuesto y destruyendo todo al terminar.

## 13. Front (consume la API de la Fase 5)
- Fase 11, TypeScript puro: HTML, CSS y TypeScript compilado con tsc, sin frameworks ni librerías. Pocas pantallas a propósito (login, lista de citas, crear cita). Temas: fetch y async/await, DOM, formularios con validación, login con token, router simple propio, estado, errores de la API y CORS. Objetivo: sentir los problemas que resuelve un framework.
- Fase 12, Angular: reescribir el mismo front y ampliarlo. Componentes, plantillas y data binding, signals, servicios e inyección de dependencias, routing, formularios reactivos, HttpClient, interceptores para el token, RxJS y tests de componentes. Cada issue indica qué problema de la Fase 11 resuelve el concepto que introduce.
- Teoría previa a la Fase 11: HTML semántico, CSS (Flexbox, Grid, responsive), JavaScript a fondo (arrays, objetos, DOM, callbacks, promesas, async/await, módulos), TypeScript (tipos, interfaces, clases, genéricos, decoradores), Node.js y npm.
- Agregar al CI un job para el front (build y tests).

## Niveles de ayuda (chat)
1. Pista, sin código. 2. Repaso del tema con otro ejemplo. 3. Revisión del intento. 4. Solución, solo si de verdad se trabó, y luego la reescribe él.

## Meta realista
Terminar al menos la Fase 5.
