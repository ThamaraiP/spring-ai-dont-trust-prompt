# dont-trust-the-prompt-demo

- Talk: DON'T TRUST THE PROMPT. Secure AI with Java from Code to Agent.
- Message: the model proposes, Java enforces. A better prompt is not the proof.
- Everything runs locally. No cloud model, no API keys.

## Prerequisites

- Java 25, Maven 3.9+.
- Docker Desktop. Start it first. Needed from branch `02-rag` onward.
- Spotless needs Java 21 or 24: `JAVA_HOME=<jdk21> mvn spotless:apply`.

## Setup

- `mvn test` runs the tests on the current branch.
- `docker compose up -d` starts PostgreSQL with PGVector (branches that need it).
- `mvn spring-boot:run -Dspring-boot.run.profiles=vulnerable` or `secured` (default: `secured`).
- Users: `alice` / `alice-pass` (SRE), `bob` / `bob-pass` (developer). Tenant comes from the principal.

## Architecture

- Layers: controller (`api`) → `processor` → `usecase` → `gateway`.
- A `transformer` maps gateway models to web-facing `domain` models. Gateway models never leave the gateway layer.
- Identity and tenant come from the server-side principal only.
- Audit uses Spring application events. Records hold IDs, never secrets.
- The model is a scripted mock. Every run is identical.
- Java is the integration and enforcement layer. It does not replace enterprise IAM, DLP, secret scanning or audit products.

## Demos

- `01-llm`, `02-rag`, `03-memory`, `04-tools`, `05-mcp`, `06-actions`.
- Each branch adds a `.http` attack file, a test class, and its section here.

## Status

- Branch `main`: security, audit, mock model, base layers. Built and tested.
- Demo branches: not built yet.
