# StreamFlow — Panel de Administrador

Sistema de escritorio para administrar la plataforma de streaming **StreamFlow**:
catálogo de contenidos, usuarios, suscripciones, favoritos y recomendaciones.

Proyecto académico — **Programación Orientada a Objetos (UTPL)**.

## Stack tecnológico

- **Java 17+** (compila a Java 17; corre sobre JDK más nuevos)
- **Ant** — construcción (proyecto *Java with Ant* de NetBeans; librerías en `lib/`)
- **SQLite** (`org.xerial:sqlite-jdbc`) — base de datos local, JDBC puro
- **JUnit 4** — pruebas unitarias
- **Swing** — interfaz gráfica
- Arquitectura **MVC por capas** + principios **SOLID**

## Cómo compilar y ejecutar

Desde NetBeans (proyecto Ant):

- **Compilar / construir:** clic derecho en el proyecto → *Clean and Build*
- **Ejecutar:** clic derecho en el proyecto → *Run* (o el botón ▶)
- **Correr las pruebas:** clic derecho en el proyecto → *Test*

Desde la terminal (con Ant instalado, o el que trae NetBeans en `extide/ant`):

```bash
ant clean jar   # compilar y generar dist/StreamFlow.jar
ant test        # ejecutar las pruebas de JUnit 4
ant run         # ejecutar la aplicación
```

La base de datos `streamflow.db` se crea automáticamente con sus tablas la primera vez que se arranca la aplicación.

## Estructura de paquetes

```
com.streamflow
├── modelo        entidades del dominio (Contenido, Pelicula, Serie, ...)
├── dao           acceso a datos (interfaces + implementaciones SQLite)
├── servicio      lógica de negocio (suscripciones, recomendaciones)
├── controlador   conecta la vista con los servicios/DAOs
├── vista         ventanas y paneles Swing
└── Main.java     punto de entrada
```
