# Duck Social Network

A university Java project for a small social network with two kinds of users: people and ducks. It has a text menu and a JavaFX interface backed by PostgreSQL. Users can manage friendships and requests, exchange messages, join duck groups ("cards"), and subscribe to events. The GUI also includes duck listings, profiles, an inbox, and asynchronous race event actions.

## Project layout

| Path | Purpose |
| --- | --- |
| `src/Domain/` | Users, ducks, friendships, messages, cards, and events |
| `src/Repo/` | PostgreSQL data access |
| `src/Service/` | Application logic and asynchronous event operations |
| `src/Factory/`, `src/Validari/` | Object creation, validation, and password hashing |
| `src/com/ducktaskrunner/` | Entry point, text menu, and JavaFX controllers |
| `src/resources/` | JavaFX FXML layouts |

The Gradle application entry point is `com.ducktaskrunner.Main`. It starts the text menu; option **10** opens the JavaFX window.

## Requirements

- JDK 21 (set `JAVA_HOME` to the JDK, not a Java 8 JRE)
- PostgreSQL with an existing `DuckSocialNetwork` database
- The database tables expected by the repository classes

**Database setup is incomplete in this repository.** There is no SQL schema or migration script, so a fresh clone cannot create the required tables automatically. The source refers to tables including `users`, `persons`, `ducks`, `cards`, `cardmembers`, `friendships`, `requests`, `messages`, `events`, `subscribers`, and `notifications`. Check the repository queries for the exact columns and constraints before creating a database. The application has not been verified against a fresh database.

## Run

Put these settings in a `.env` file in the project root, or set them as process environment variables. Process environment variables take precedence.

| Variable | Meaning | Default |
| --- | --- | --- |
| `DUCK_DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/DuckSocialNetwork` |
| `DUCK_DB_USER` | Database user | `postgres` |
| `DUCK_DB_PASSWORD` | Database password | Required |

For example, create `.env` with:

```dotenv
DUCK_DB_URL=jdbc:postgresql://localhost:5432/DuckSocialNetwork
DUCK_DB_USER=postgres
DUCK_DB_PASSWORD=your-local-password
```

Then run in PowerShell:

```powershell
.\gradlew.bat run
```

Or run on macOS or Linux:

```sh
./gradlew run
```

Set `DUCK_DB_URL` and `DUCK_DB_USER` if your database differs from the defaults. The `.env` file is ignored by Git. The Gradle wrapper downloads Gradle and dependencies on its first run.

## Build and checks

```powershell
.\gradlew.bat compileJava
.\gradlew.bat test
```

There are currently no automated tests. The project uses Java 21 and JavaFX 21. Passwords are stored as salted SHA-256 hashes by the current code; for a production application, use a password hashing algorithm designed for passwords, such as Argon2 or bcrypt.

## Current limitations

- A database schema or migration is needed for reproducible setup.
- The JavaFX interface and database flows need a manual check with a working PostgreSQL database.
- The source follows an older, nonstandard Gradle layout (`src/` rather than `src/main/java`); `build.gradle.kts` configures this explicitly.
