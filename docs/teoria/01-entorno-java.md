# 01 · El entorno Java: JDK, JVM e IntelliJ

## De tu código a un programa en marcha

Un ordenador no entiende Java. El camino tiene dos pasos:

```mermaid
flowchart LR
    A["Hola.java<br/>(código fuente)"] -->|javac| B["Hola.class<br/>(bytecode)"]
    B -->|java| C["JVM"]
    C --> D["Instrucciones de tu CPU"]
```

1. `javac` **compila** el código fuente a *bytecode*, un formato intermedio.
2. La **JVM** (máquina virtual de Java) ejecuta ese bytecode y lo traduce a instrucciones reales. Las partes que se ejecutan mucho las compila en caliente a código nativo (**JIT**).

Por eso el mismo `.class` corre en Windows y en Linux: cambia la JVM, no tu programa. Tu código se escribe en Windows y el CI lo prueba en Linux.

## JDK, JRE y JVM

| Sigla | Qué es | Contiene |
|---|---|---|
| JVM | El motor que ejecuta bytecode | — |
| JRE | Lo necesario para ejecutar | JVM + biblioteca estándar |
| JDK | Lo necesario para desarrollar | JRE + `javac`, `jar`, `jshell`, `jdb`… |

Para programar necesitas un **JDK**. Hay varias distribuciones (Oracle, Eclipse Temurin, Amazon Corretto) construidas desde el mismo proyecto, OpenJDK.

## Versiones

Sale una versión cada seis meses. Algunas son **LTS** (soporte largo): 8, 11, 17, 21, 25. En equipos se fija una versión y todos usan la misma. Este proyecto usa **Java 21**.

Un JDK más nuevo puede compilar para uno anterior (`--release 21`), pero una JVM antigua no puede ejecutar bytecode más nuevo. Ese es el origen del error `UnsupportedClassVersionError`.

## Varios JDK en la misma máquina

Es normal tener varios instalados. Cada herramienta decide cuál usa:

- La terminal usa el primer `java` que encuentra en la variable **`PATH`**.
- Maven y muchas herramientas usan **`JAVA_HOME`**, la carpeta raíz del JDK (no la subcarpeta `bin`).
- IntelliJ usa el JDK configurado en *File → Project Structure → Project SDK*.

Comprobarlo en PowerShell:

```powershell
java -version
```

```powershell
Get-Command java -All
```

```powershell
$env:JAVA_HOME
```

Una variable asignada con `$env:NOMBRE = "valor"` dura solo esa ventana. Para dejarla fija se configura en *Editar las variables de entorno del sistema*, y hay que abrir una terminal nueva.

## Paquetes, clases y classpath

- Un **paquete** agrupa clases y se corresponde con carpetas: la clase `com.tienda.pagos.Cobro` vive en `com/tienda/pagos/Cobro.java`.
- El **classpath** es la lista de carpetas y archivos `.jar` donde la JVM busca clases.
- Para ejecutar una clase se indica su nombre completo, no la ruta del archivo:

```powershell
java -cp target/classes com.tienda.Aplicacion
```

El punto de entrada es un método con esta forma:

```java
package com.tienda;

public class Aplicacion {
    public static void main(String[] args) {
        System.out.println("Tienda abierta");
    }
}
```

## IntelliJ IDEA: lo que conviene dominar

| Acción | Atajo en Windows |
|---|---|
| Buscar cualquier cosa | doble `Shift` |
| Acciones sobre el error bajo el cursor | `Alt+Enter` |
| Renombrar en todo el proyecto | `Shift+F6` |
| Reformatear | `Ctrl+Alt+L` |
| Ejecutar / depurar | `Shift+F10` / `Shift+F9` |
| Ir a la definición | `Ctrl+B` |

Abre el proyecto seleccionando la carpeta que contiene `pom.xml`: IntelliJ lo importa como proyecto Maven.

## Errores comunes

- Apuntar `JAVA_HOME` a `...\bin`.
- Tener IntelliJ con un JDK y la terminal con otro: "en mi IDE compila y en la terminal no".
- Subir al repositorio `.idea/`, `target/` o archivos `.class`.
- Nombrar un archivo distinto de su clase pública.

## Buenas prácticas

- Fija la versión de Java en el proyecto, no en la memoria de cada persona.
- El proyecto debe poder construirse **solo con la terminal**. Si algo depende de un clic en el IDE, el CI no podrá repetirlo.
- Documenta los pasos de instalación y pruébalos como si fueras alguien nuevo.

## Preguntas de repaso

1. ¿Qué diferencia hay entre `javac` y `java`?
2. ¿Por qué un mismo `.class` funciona en dos sistemas operativos?
3. Compilaste con Java 26 sin indicar `--release` y ejecutas con Java 21. ¿Qué pasa?
4. ¿Para qué sirve `JAVA_HOME` y en qué se diferencia de `PATH`?
5. ¿Qué es el classpath?
6. ¿Qué significa que una versión sea LTS?

<details>
<summary>Respuestas</summary>

1. `javac` compila código fuente a bytecode; `java` arranca la JVM y lo ejecuta.
2. Contiene bytecode independiente de la plataforma; cada sistema tiene su propia JVM que lo traduce.
3. Falla con `UnsupportedClassVersionError`: la JVM antigua no entiende esa versión de bytecode.
4. `PATH` decide qué ejecutable se encuentra al escribir un comando; `JAVA_HOME` indica a las herramientas la raíz del JDK que deben usar. Pueden apuntar a versiones distintas.
5. Las ubicaciones donde la JVM y el compilador buscan clases.
6. Que recibe correcciones durante varios años, por lo que es la opción habitual en producción.

</details>
