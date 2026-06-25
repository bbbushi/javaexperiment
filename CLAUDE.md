# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Compile (from repo root)
javac model/*.java service/*.java util/*.java ui/*.java

# Run
java ui.ConsoleUI
```

- JDK 17+, zero external dependencies (pure standard library).
- Compiled `.class` files land in the same source directories — add `-d out` to `javac` if you prefer that.

## Architecture

This is a **console-based student grade management system** using a four-layer architecture:

| Layer | Package | Role |
|-------|---------|------|
| Model | `model/` | `Person` (abstract), `Student extends Person`, `GradeEntry` (immutable) |
| Service interfaces | `service/` | `StudentService`, `GradeService`, `StatisticsService`, `DataPersistenceService` |
| Service implementations | `service/` | `*Impl` classes, each implementing the matching interface |
| UI | `ui/` | `ConsoleUI` — main entry point, menu loop, input collection, output formatting |
| Utility | `util/` | `InputValidator` — static-only validation for IDs, scores, non-empty strings |

**Dependency graph** (constructor injection, no framework):

```
ConsoleUI
  ├── StudentService         → StudentServiceImpl
  ├── GradeService           → GradeServiceImpl (depends on StudentService)
  ├── StatisticsService      → StatisticsServiceImpl (depends on StudentService + GradeServiceImpl)
  └── DataPersistenceService → DataPersistenceServiceImpl (depends on StudentServiceImpl + GradeServiceImpl)
```

## Key Design Decisions

- **`LinkedHashMap`** for all in-memory storage — keeps insertion order for consistent display ordering.
- **Nested `Map<String, Map<String, Double>>`** for grades — O(1) lookup by student ID + course name.
- **Immutability**: `GradeEntry` fields are `final`; no setters. Mutations go through `GradeService`.
- **Abstract method contract**: `Person.toFileString()` is abstract — each subclass must define its own serialization format.
- **Persistence format**: CSV text files (`students.txt`, `grades.txt`) with `#`-prefixed header comments. Lines starting with `#` or empty lines are skipped on load. Each line is independently parsed with its own try-catch — one bad line doesn't block the rest.
- **Cascade delete**: deleting a student removes all their grades via `GradeService.deleteAllGradesForStudent()`.
- **Service implementations expose package-level accessors** (`getStudentMap()`, `getGradeMap()`) — `DataPersistenceServiceImpl` and `StatisticsServiceImpl` cast the interface to the impl class to reach these.
- **Exception convention**: `IllegalArgumentException` for business rule violations, `NoSuchElementException` for missing data, `IOException` surfacing from persistence (handled at the UI layer with friendly messages, never crashes).

## Imports Note

The code uses **simple package names** (`model`, `service`, `ui`, `util`) — no reverse-domain prefix. This pairs with the flat `javac` compile command and means classes live in the unnamed module by default. If you ever add JUnit tests or move to a build tool, these packages will need restructuring or module-info configuration.
