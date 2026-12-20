# uebung – Musterlösung zu den Übungen SWE2

Dieses Projekt ist die Musterlösung zu den [Übungen](http://freiheit.f4.htw-berlin.de/swe2/uebungen/) im Skript.
Jede Übung hat einen eigenen Branch, der auf dem Stand der vorherigen Übung aufbaut:

| Branch | Inhalt |
|---|---|
| `uebung-1a` | Projekt aus dem Initializr, Entitäten ohne JPA, Services mit Mock-Daten, `UserController` und `RoleController` |
| `uebung-1b` | PostgreSQL, JPA-Entitäten, Repositories, DTOs für `User` |
| `uebung-3` | Login: `LoginRequestDTO`, `UserService.login()`, `POST /login` |
| `uebung-4a` | Exception Handling: eigene Exceptions, `GlobalExceptionHandler` |
| `uebung-4b` | Bean Validation: Regeln an den DTOs, eigener Constraint `@KeinReservierterName` |
| `uebung-5` | Controller-Tests: Integrationstests und `@WebMvcTest` |
| `uebung-6` | OpenAPI-Dokumentation mit springdoc |
| `uebung-7` | Todos: 1:n- und m:n-Relation |
| `uebung-8a` | Erzeugungsmuster: Fabrikmethode `from()`, Builder, Singleton/Prototype |
| `uebung-8b` | Chain of Responsibility: `SecurityFilterChain` mit eigenen Filtern |

Übung 2a/2b (Git) hat keinen Code.

## Starten

```bash
./mvnw spring-boot:run
```

Ab `uebung-1b` braucht die Anwendung eine PostgreSQL-Datenbank. Die Verbindung wird über Umgebungsvariablen konfiguriert
(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`), siehe `src/main/resources/application.properties`.
