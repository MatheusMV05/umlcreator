# UMLCreator

UMLCreator is a web application for creating, editing, and managing UML diagrams using PlantUML syntax. It provides a Monaco-based code editor with real-time preview rendering, diagram persistence, and export capabilities in both PUML and SVG formats.

---

## Architecture

The project follows Domain-Driven Design (DDD) with Clean Architecture principles, organized as a multi-module Maven project. The presentation layer is split between a Spring Boot REST API and a Next.js frontend.

```
UmlCreator/
├── domain/                   # Domain entities, value objects, and enums
├── application/              # Use cases, input/output ports, and DTOs
├── infrastructure/           # SQLite persistence and PlantUML renderer adapters
├── presentation-backend/     # Spring Boot REST API (entry point)
└── presentation-frontend/    # Next.js web application (Maven-packaged)
```

### Layer responsibilities

| Layer | Responsibility |
|---|---|
| `domain` | `Diagram`, `DiagramId`, `DiagramName`, `PlantUmlCode`, `DiagramType` — pure business rules, no framework dependencies |
| `application` | Use cases implementing input ports; output ports defining repository and renderer contracts |
| `infrastructure` | `SQLiteDiagramRepository`, `PlantUMLRendererAdapter` — implements output ports |
| `presentation-backend` | `DiagramController`, Spring configuration, CORS, exception handling |
| `presentation-frontend` | Next.js app packaged as a Maven module |

The controller depends exclusively on input port interfaces — concrete use cases are never referenced outside `AppConfig`, which acts as the composition root.

---

## Technology Stack

### Backend

| Technology | Version |
|---|---|
| Java | 17 |
| Spring Boot | 4.0.3 |
| PlantUML | 1.2024.6 |
| SQLite JDBC | 3.45.1.0 |
| Lombok | managed by Spring Boot parent |
| Build | Maven |

### Frontend

| Technology | Version |
|---|---|
| Next.js | 16.2.0 |
| React | 19.2.4 |
| TypeScript | 5.7.3 |
| Tailwind CSS | 4.2.0 |
| Monaco Editor | @monaco-editor/react 4.6.0 |
| Zustand | 4.5.2 |
| next-themes | 0.4.6 |
| Radix UI | various |
| Lucide React | 0.564.0 |

---

## Features

- **Diagram editor** — Monaco Editor with PlantUML syntax, configurable font size, minimap, and word wrap
- **Real-time preview** — SVG preview rendered locally by the backend via embedded PlantUML; no external service dependency
- **Pan and zoom** — scroll to zoom, click-drag to pan, fit-to-screen button in the preview panel
- **Auto-save** — editor changes are automatically persisted to the backend 600 ms after the last keystroke
- **Export** — download diagrams as SVG 
- **Import / Export .puml** — import a `.puml` file to create a new diagram; export any diagram's PlantUML source as a `.puml` file
- **Light and dark theme** — site-wide toggle in the header, persisted across sessions
- **Diagram types** — Class, Sequence, Use Case, Activity, Component, State (and any arbitrary PlantUML source via import)

---

## Supported Diagram Types

| Type | Backend enum |
|---|---|
| Class | `CLASS` |
| Sequence | `SEQUENCE` |
| Use Case | `USE_CASE` |
| Activity | `ACTIVITY` |
| Component | `COMPONENT` |
| State | `STATE` |
| Entity-Relationship | `ER` |
| Mind Map | `MIND_MAP` |
| Other / Imported | `OTHER` |

---

## REST API

Base path: `/api/diagrams`

| Method | Path | Description |
|---|---|---|
| `GET` | `/` | List all diagrams (summary) |
| `POST` | `/` | Create a new diagram |
| `GET` | `/{id}` | Get a diagram with its PlantUML code |
| `PATCH` | `/{id}/code` | Update a diagram's PlantUML code |
| `PATCH` | `/{id}/name` | Rename a diagram |
| `DELETE` | `/{id}` | Delete a diagram |
| `POST` | `/preview` | Render arbitrary PlantUML code as SVG (no persistence) |
| `GET` | `/{id}/export?format=SVG` | Export a diagram as SVG or PNG |

CORS is enabled for `http://localhost:3000` on all `/api/**` routes.

---

## Database

Diagrams are stored in a SQLite database. The file location follows platform conventions and requires no manual configuration:

| Platform | Default path |
|---|---|
| Windows | `%APPDATA%\umlcreator\data.db` |
| macOS | `~/Library/Application Support/umlcreator/data.db` |
| Linux | `~/.umlcreator/data.db` |

To use a custom path, set the `umlcreator.db.path` property when starting the backend:

```
java -jar presentation-backend.jar --umlcreator.db.path=/path/to/data.db
```

The schema is created automatically on first startup.

---

## Getting Started

### Prerequisites

- Java 17 or later
- Maven 3.9 or later
- Node.js 20 or later
- npm

### Running the backend

From the project root:

```bash
mvn install -pl domain,application,infrastructure,presentation-backend
cd presentation-backend
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

### Running the frontend

```bash
cd presentation-frontend/src/main/next
npm install
npm run dev
```

The application will be available at `http://localhost:3000`.

### Environment configuration

The frontend reads the backend URL from an environment variable. Create a `.env.local` file in `presentation-frontend/src/main/next/`:

```
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

This file is already provided in the repository for local development.

---

## Project Structure — Key Files

```
presentation-backend/src/main/java/com/arcsystems/UmlCreator/
├── presentation/
│   ├── UmlCreatorBackendApplication.java
│   ├── controller/
│   │   ├── DiagramController.java
│   │   └── ApiExceptionHandler.java
│   └── config/
│       ├── AppConfig.java          # Composition root — wires ports to use cases
│       ├── CorsConfig.java
│       └── DatabaseConfig.java

application/src/main/java/com/arcsystems/UmlCreator/
├── port/
│   ├── in/                         # Input ports (use case interfaces)
│   └── out/                        # Output ports (repository and renderer interfaces)
├── usecase/                        # Use case implementations
└── dto/                            # DTOs and commands

domain/src/main/java/com/arcsystems/UmlCreator/domain/diagram/
├── Diagram.java
├── DiagramId.java
├── DiagramName.java
├── DiagramType.java
└── PlantUmlCode.java               # Value object — validates @start / @end structure

infrastructure/src/main/java/com/arcsystems/UmlCreator/infrastructure/
├── persistence/SQLiteDiagramRepository.java
└── renderer/PlantUMLRendererAdapter.java

presentation-frontend/src/main/next/
├── app/
│   ├── layout.tsx                  # ThemeProvider root
│   └── page.tsx                    # Main layout with resizable panels
├── components/uml/
│   ├── diagram-sidebar.tsx         # Diagram list, create, rename, delete, import/export
│   ├── editor-toolbar.tsx          # Char/word count, export .puml, editor settings
│   ├── uml-editor.tsx              # Monaco Editor
│   └── uml-preview.tsx             # SVG preview with pan, zoom, and download
└── lib/
    ├── api/diagram-api.ts          # API service layer
    ├── stores/uml-store.ts         # Zustand store with auto-save
    └── types/uml.ts                # TypeScript types and diagram templates
```

---

## PlantUML Code Requirements

All PlantUML code stored in the application must begin with `@start` and end with `@end` (e.g., `@startuml` / `@enduml`). The `PlantUmlCode` value object in the domain layer enforces this constraint and will reject code that does not conform.

---

## Contributing

Contributions are welcome. To contribute:

1. Fork the repository
2. Create a branch for your feature or fix (`git checkout -b feature/your-feature`)
3. Commit your changes with a clear message (`git commit -m "Add your feature"`)
4. Push to your branch (`git push origin feature/your-feature`)
5. Open a Pull Request describing what was changed and why

Please ensure that new backend code respects the existing DDD/Clean Architecture layer boundaries — domain and application layers must not depend on infrastructure or presentation. New use cases must implement an input port interface and be registered in `AppConfig`.

---

## Credits

Developed by **Matheus Martins Verissimo**.

---

## License

This project is licensed under the [Creative Commons Attribution 4.0 International (CC BY 4.0)](https://creativecommons.org/licenses/by/4.0/).

You are free to share and adapt this work for any purpose, including commercially, as long as you give appropriate credit to the original author, provide a link to the license, and indicate if changes were made.
