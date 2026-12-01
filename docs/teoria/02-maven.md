# 02 · Maven

## El problema que resuelve

Compilar a mano un proyecto con cientos de clases, descargar bibliotecas, ejecutar los tests y empaquetar, siempre igual y en cualquier máquina, no es viable. Maven es una **herramienta de construcción**: describes el proyecto en `pom.xml` y ella hace el trabajo.

## Convención sobre configuración

Si respetas esta estructura, casi no hay que configurar nada:

```text
proyecto/
├── pom.xml
└── src/
    ├── main/java/        código de la aplicación
    ├── main/resources/   archivos que viajan con ella
    ├── test/java/        código de pruebas
    └── test/resources/
```

Todo lo generado va a `target/`, que se puede borrar siempre.

## El POM

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>

    <!-- Coordenadas: identifican el artefacto de forma única -->
    <groupId>com.tienda</groupId>
    <artifactId>inventario</artifactId>
    <version>1.0.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.14.5</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

- `SNAPSHOT` significa "versión en desarrollo, puede cambiar".
- `scope` limita dónde se usa una dependencia: `test` solo en pruebas, `compile` (por defecto) en todo, `runtime` solo al ejecutar.
- Las **dependencias transitivas** (las que necesitan tus dependencias) llegan solas. Se descargan a `~/.m2/repository` y se reutilizan.

## El ciclo de vida

Al pedir una fase, se ejecutan también todas las anteriores:

```mermaid
flowchart LR
    validate --> compile --> test --> package --> verify --> install --> deploy
```

| Comando | Qué consigue |
|---|---|
| `mvn compile` | Compila el código principal |
| `mvn test` | Además compila y ejecuta los tests |
| `mvn package` | Además genera el `.jar` |
| `mvn clean` | Borra `target/` (ciclo aparte) |

Cada fase la ejecuta un **plugin**: `maven-compiler-plugin` compila y `maven-surefire-plugin` corre los tests. Fijar sus versiones hace la construcción reproducible.

Opciones útiles:

```powershell
mvn test "-Dtest=CarritoTest"
```

```powershell
mvn -q clean package
```

En PowerShell las opciones `-D` van entre comillas para que no se partan por el punto.

## Etiquetas de tests en este proyecto

Los tests llevan `@Tag("issue-N")`. La propiedad `tests.pendientes` del `pom.xml` lista las etiquetas que **no** se ejecutan todavía.

- Al empezar un issue, quitas su etiqueta de la lista.
- Para ejecutar absolutamente todo:

```powershell
mvn test "-Dtests.pendientes=ninguno"
```

Informes detallados: `target/surefire-reports/`.

## Maven Wrapper

El *wrapper* son unos pequeños scripts (`mvnw`, `mvnw.cmd`) y un archivo de propiedades que viven en el repositorio y descargan **la versión exacta de Maven** que el proyecto necesita. Ventajas: nadie tiene que instalar Maven y todos (también el CI) usan la misma versión.

Se genera con el plugin `wrapper` de Maven, ejecutado una vez desde cualquier instalación (IntelliJ trae una incluida, en la ventana *Maven → Execute Maven Goal*). Investiga qué archivos crea y cuáles deben ir a Git.

Detalle importante entre sistemas: en Linux un script necesita **permiso de ejecución**. Windows no lo tiene en cuenta, pero Git guarda ese permiso y puedes fijarlo con `git update-index --chmod=+x <archivo>`.

## Errores comunes

- Ejecutar `mvn` en una carpeta sin `pom.xml`.
- Confiar en resultados viejos de `target/`: ante algo inexplicable, `mvn clean test`.
- Versiones distintas de Java entre Maven (`JAVA_HOME`) y el IDE. `mvn -version` muestra cuál usa.
- Usar `-DskipTests` para "arreglar" una construcción.

## Buenas prácticas

- Cada dependencia es código ajeno que mantener: añádela solo si se justifica (aquí, con un ADR).
- Repite versiones una sola vez, con propiedades.
- La construcción debe pasar desde cero en una máquina limpia.

## Preguntas de repaso

1. ¿Qué ejecuta `mvn package` además de empaquetar?
2. ¿Qué significan `groupId`, `artifactId` y `version`?
3. ¿Qué implica `<scope>test</scope>`?
4. ¿Qué problema resuelve el wrapper?
5. ¿Para qué sirve `clean`?
6. ¿Dónde mirarías por qué falló un test?

<details>
<summary>Respuestas</summary>

1. Todas las fases anteriores: validar, compilar, compilar tests y ejecutarlos.
2. Organización, nombre del artefacto y versión; juntos lo identifican de forma única.
3. La dependencia solo está disponible al compilar y ejecutar los tests; no viaja con la aplicación.
4. Que cada persona y servidor use la misma versión de Maven sin instalarla a mano.
5. Borra `target/` para construir sin restos anteriores.
6. En la salida de la consola y en `target/surefire-reports/`.

</details>
