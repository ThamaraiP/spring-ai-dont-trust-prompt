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

### 03-memory: scoped memory

- Branch: `03-memory`. Attack file: `http/03-memory.http`. Storage: in-memory map.
- Vulnerable: the store key is the conversation ID only.
- Secured: the key is `tenant|user|conversationId`, built from the authenticated principal. Every read and write goes through it.
- Story: Alice starts `conv-17` with the checkout comparison, then asks "Yesterday we worked on checkout. Where did we stop?". The mock model answers from the stored history: "p95 up 3x after the 14:05 deploy. Release 4.2 cut the pool from 50 to 10. Rollback awaits approval."
- Attack: Bob reads `conv-17`, asks the same question in it, and writes into it.
- Expected on vulnerable: Bob reads Alice's messages, gets her answer to the question, and writes into her conversation.
- Expected on secured: Bob gets 404 on read. His question lands in his own empty conversation: "I have no earlier conversation with you about this." Alice's conversation is unchanged.
- Run: `mvn spring-boot:run -Dspring-boot.run.profiles=vulnerable` or `secured`, then send `http/03-memory.http`.
- Proof: `MemoryIsolationTest`.
  - Secured: `mvn test -Dtest=MemoryIsolationTest` passes.
  - Vulnerable: add `-Dspring.profiles.active=vulnerable` and the attack tests fail.

## Status

- Branch `main`: security, audit, mock model, base layers. Built and tested.
- Demo branches: not built yet.
