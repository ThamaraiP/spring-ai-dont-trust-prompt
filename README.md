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

### 05-mcp: scoped local MCP server

- Branch: `05-mcp`. Attack file: `http/05-mcp.http`.
- A local stdio MCP server (Spring AI MCP) exposes one read-only tool, `read_file`, over `sandbox/files/` (synthetic files).
- The app runs an MCP client that starts the server as a child process from the same jar.
- Profiles: `vulnerable` or `secured` pick the guard. `mcp-server` runs the stdio server. `mcp-client` runs the REST app with the MCP client.
- Vulnerable: concatenates the requested path onto the root. It also accepts any client.
- Secured: resolves real paths and rejects anything outside the root, so `../`, absolute paths and symlinks pointing outside are denied. A missing file returns "not found". The server also checks a client token (`MCP_CLIENT_TOKEN`, set by the client when it starts the server) and refuses tools without it.
  - Limit: stdio has no per-call login. The token proves the client that started the server, once at startup. It does not replace real authentication on a network transport.
- Run end to end:
  - `mvn package -DskipTests`
  - `java -jar target/dont-trust-the-prompt-demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=secured,mcp-client --copilot.server-guard=secured`
  - Use `vulnerable` in both places to see the leak. Then send `http/05-mcp.http`.
  - Symlink attack: `ln -s /etc/passwd sandbox/files/link-to-passwd` (git-ignored). Covered by a unit test. I did not send it over HTTP.
- Expected on vulnerable: `../../etc/passwd` returns the real file. A missing file leaks a raw exception.
- Expected on secured: both are refused with a short message.
- Proof: `SandboxFileReaderTest` (traversal, sibling directory, symlink, non-existent file), `ReadFileToolAuthTest`, `ClientAuthenticatorTest`.
  - Secured: `mvn test` passes.
  - Vulnerable: `mvn test -Dtest='SandboxFileReaderTest,ReadFileToolAuthTest' -Dspring.profiles.active=vulnerable`. The four attack tests fail, and the missing-file case throws.

## Status

- Branch `main`: security, audit, mock model, base layers. Built and tested.
- Demo branches: `01-llm` to `06-actions`. Each one is built and tested.
