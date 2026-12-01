# Equipment GUI (Chapter 4)

Desktop interfaces for the equipment manager, built with Swing and JavaFX.
Both share the same model and in-memory repository. Event handlers
intentionally contain the application logic (Chapter 4 exercise).

| Technology | Command |
|------------|---------|
| Swing | `mvn compile exec:java` |
| JavaFX first window | `mvn javafx:run "-Djavafx.mainClass=com.university.equipment.gui.javafx.SimpleJavaFXApp"` |
| JavaFX full app | `mvn javafx:run` |
| Tests | `mvn test` |

Features: table of equipment, Add, Delete (warning when nothing is selected),
Refresh, live search by name (case-insensitive, partial match).
