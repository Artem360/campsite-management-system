# Campsite Management System

A Java coursework project for Data Structures and Algorithms 1. The application
will manage campsites, camping areas, plots, guests and bookings using custom
linked data structures and a JavaFX interface.

## Current progress

Step 1 provides the Maven configuration, a JavaFX startup window, a custom singly
linked list and 16 JUnit tests. The window demonstrates adding, viewing and
clearing list values. It does not create actual campsites or bookings yet.

## Requirements

- JDK 17 or newer (not only a Java Runtime).
- Maven 3.9 or newer, available as `mvn` in your terminal.
- Internet access for the first Maven build to download dependencies.
- A desktop session for running JavaFX.

The project targets Java 17 and pins compatible dependency versions. Maven
downloads JavaFX automatically; a separate JavaFX SDK is not required.

## Run and test

Open a terminal in the project folder containing `pom.xml`:

```text
java -version
javac -version
mvn -version
mvn test
mvn javafx:run
```

Use `mvn verify` for the full build check. These commands also work in PowerShell.
If `JAVA_HOME` is required, point it to the JDK folder, not its `bin` subfolder.
Restart the terminal and VS Code after changing environment variables.

## Project folders

| Location | Purpose |
| --- | --- |
| `src/main/java/com/booking/App.java` | JavaFX startup and list demo |
| `src/main/java/com/booking/structures/` | Custom nodes, linked list and cursor |
| `src/test/java/com/booking/structures/` | JUnit tests for the linked list |
| `docs/` | System design, development plan and progress history |
| `.github/workflows/` | GitHub Actions build and test configuration |

Start with [the documentation index](docs/README.md). All project code, comments,
documentation, commit descriptions and interface text must be in English.

## Coursework rules

Do not store application data in standard Java collections or regular arrays.
Use our linked list. JavaFX child lists are used only to compose the display.
The `String[] args` declaration is the standard Java entry point and is never
used to store system data. Confirm any interpretation of coursework restrictions
with the lecturer when needed.

The coursework is individual. Review and understand every submitted method and
be ready to explain the data structures and algorithms during the demonstration.

## Verification status

The initial source and configuration were reviewed, but compilation, JUnit
execution and a desktop launch could not be performed in the preparation
environment: it has no JDK compiler or Maven and cannot download them.
GitHub Actions is configured to run `mvn verify` after publication; no successful
CI result is claimed until that workflow has actually completed.
