# CodeQuest

**CodeQuest** is a 2D Logic-Based Adventure Game built with Java 21, Swing/Java2D, JDBC, and MySQL 8.

> **Current Milestone:** Project foundation (Maven layout, package structure, Swing application shell with placeholder main menu, externalized DB config, and JUnit 5 test setup). Gameplay is not yet implemented.

---

## Technology Stack

- **Language:** Java 21
- **Build Tool:** Apache Maven
- **UI & Graphics:** Java Swing & Java2D (`java.desktop`)
- **Database:** MySQL 8 via JDBC (`com.mysql:mysql-connector-j`)
- **Testing:** JUnit 5 (`org.junit.jupiter:junit-jupiter`)

---

## Project Structure

```text
CodeQuest/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/codequest/
    │   │   ├── Main.java                 # Application entry point
    │   │   ├── config/                   # Application & JDBC configuration
    │   │   ├── ui/                       # Swing frames, panels, and menus
    │   │   ├── engine/                   # Game loop and Java2D rendering engine
    │   │   ├── model/                    # Domain models
    │   │   ├── puzzle/                   # Logic puzzle definitions and mechanics
    │   │   ├── service/                  # Business and progression services
    │   │   ├── dao/                      # JDBC Data Access Objects
    │   │   └── util/                     # Shared helper utilities
    │   └── resources/
    │       └── application.properties    # Non-sensitive default configuration
    └── test/
        └── java/com/codequest/
            ├── config/DatabaseConfigTest.java
            └── ui/MainMenuPanelTest.java
```

---

## Prerequisites

1. **JDK 21 or newer** (`java -version`, `javac -version`)
2. **Apache Maven 3.9+** (`mvn -version`)
3. **MySQL 8** (optional at this foundation stage; required once persistence features are implemented)

---

## Database Configuration

Database passwords are **never** hardcoded or stored in `application.properties`. Provide connection credentials via environment variables:

| Environment Variable | Purpose | Default (from `application.properties`) |
| --- | --- | --- |
| `CODEQUEST_DB_URL` | MySQL 8 JDBC URL | `jdbc:mysql://localhost:3306/codequest?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `CODEQUEST_DB_USER` | MySQL username | `root` |
| `CODEQUEST_DB_PASSWORD` | MySQL password | *(required at DB connect time; no default)* |

Example in PowerShell:

```powershell
$env:CODEQUEST_DB_URL = "jdbc:mysql://localhost:3306/codequest?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:CODEQUEST_DB_USER = "root"
$env:CODEQUEST_DB_PASSWORD = "your-password-here"
```

---

## Building, Testing, and Running

### Using Maven

```powershell
# Compile main and test sources
mvn test-compile

# Run JUnit 5 unit tests
mvn test

# Launch the Swing application
mvn exec:java
```

### Without Maven Installed (Fallback with `javac` / `java`)

If Maven is not yet installed on `PATH`, you can compile and run the Swing shell directly with JDK 21+:

```powershell
javac --release 21 -d target/classes (Get-ChildItem -Path src/main/java -Recurse -Filter *.java | ForEach-Object FullName)
Copy-Item -Path src/main/resources/* -Destination target/classes/ -Force
java -cp target/classes com.codequest.Main
```
