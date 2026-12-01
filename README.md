# Don't Trust the Prompt

Secure AI with Java, from code to agent.

Companion code for the JavaFest 2026 talk **"Don't Trust the Prompt: Secure AI with Java from Code to Agent"**.

- The model proposes. Java enforces.
- A better prompt is not the proof. A test is.
- Everything runs locally: no cloud model, no API keys, no real data.

## Table of contents

- [About](#about)
- [What you will see](#what-you-will-see)
- [Demo branches](#demo-branches)
- [Tech stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting started](#getting-started)
- [Running a demo](#running-a-demo)
- [Test users](#test-users)
- [Architecture](#architecture)
- [Project structure](#project-structure)
- [Testing](#testing)
- [Limitations](#limitations)
- [Contributing](#contributing)
- [License](#license)
- [Author](#author)

## About

- The story follows one Java application, an **Engineering Copilot**, as it gains new powers.
- Each power adds a new trust boundary: model, documents, tools, MCP servers, memory, actions.
- Each demo shows a **vulnerable** version, an attack, a **secured** version and a test that proves the fix.
- The model is a scripted mock, so every run gives the same result.
- All data is synthetic.

## What you will see

- Sensitive data stopped before it reaches a model.
- Retrieved documents checked for permission before they enter the context.
- Model-requested tool calls validated and authorized before they run.
- A local MCP server kept inside its folder.
- Conversation memory isolated per tenant and user.
- High-impact actions approved for one exact action only.

## Demo branches

- `main` holds the shared base: login, tenant-aware identity, audit and a scripted mock model.
- Each demo lives on its own branch, built from `main`.
- Branches are independent. Check out one at a time.

| Branch | Trust boundary | Vulnerable behavior | Secured behavior |
| --- | --- | --- | --- |
| `01-llm` | Data sent to a model | Pasted secrets and confidential code reach the model | Policy gate: minimize, classify, redact, approved endpoint only |
| `02-rag` | Retrieved documents | Relevance decides, so restricted text reaches the context | Tenant and audience filter at search, Java recheck, documents wrapped as untrusted |
| `03-memory` | Conversation memory | Store keyed by conversation ID only | Key built from tenant, user and conversation ID |
| `04-tools` | Tool calls | Runs whatever the model proposes | Allowlist, strict argument schema, server-side authorization, audit |
| `05-mcp` | MCP server | `../` path and symlink escape the root | Real-path check inside the root, client token required |
| `06-actions` | High-impact actions | Runs when the request says `approved: true` | Approval bound to one exact action, one-time use, expiry |

## Tech stack

- Java 25
- Spring Boot 4.2
- Spring AI 2.1 (vector store and MCP)
- Spring Security
- PostgreSQL with PGVector (from `02-rag`)
- Testcontainers, JUnit 5, Mockito
- Maven, Spotless

## Prerequisites

- Java 25 and Maven 3.9 or newer.
- Docker Desktop, running. Needed from `02-rag` onward.
- Java 21 or 24 to run `spotless:apply`.
- Optional, for name redaction in `01-llm`: the Ph-Eye model files. See the `01-llm` README section.

## Getting started

```bash
git clone https://github.com/ThamaraiP/spring-ai-dont-trust-prompt.git
cd spring-ai-dont-trust-prompt
git checkout 01-llm
mvn test
```

- `docker compose up -d` starts PostgreSQL with PGVector for the branches that need it.
- Each demo branch has its own README section with exact steps.

## Running a demo

- For the full talk order, requests and expected results, see [DEMO.md](DEMO.md).
- Pick a branch, for example `git checkout 04-tools`.
- Start the app on the vulnerable profile:
  - `mvn spring-boot:run -Dspring-boot.run.profiles=vulnerable`
- Send the attack from `http/<branch>.http`, using the IntelliJ HTTP client or `curl`.
- Stop the app, then start it on the secured profile (the default):
  - `mvn spring-boot:run -Dspring-boot.run.profiles=secured`
- Send the same request again and compare.
- Run the proof: `mvn test`.
- To watch the vulnerable version fail the same tests:
  - `mvn test -Dspring.profiles.active=vulnerable`
- `05-mcp` runs as a client and a child server process. Follow its README section.

## Test users

| User | Password | Role | Tenant |
| --- | --- | --- | --- |
| `alice` | `alice-pass` | SRE | `lastminute` |
| `bob` | `bob-pass` | Developer | `lastminute` |

- These are demo credentials only. Do not reuse them anywhere real.
- Identity and tenant always come from the server-side principal, never from the request or the prompt.

## Architecture

- Layers: controller (`api`) → `processor` → `usecase` → `gateway`.
- A `transformer` maps gateway models to web-facing `domain` models. Gateway models never leave the gateway layer.
- Identity comes from Spring Security. `PrincipalResolver` reads the authenticated user.
- Audit uses Spring application events. Records hold IDs, never secrets or contents.
- The model sits behind a `ModelGateway`. The demos use a scripted mock.
- Java is the integration and enforcement layer. It does not replace enterprise IAM, DLP, secret scanning or audit products. It connects them and enforces their decisions.

## Project structure

```
.
├── compose.yaml                  PostgreSQL with PGVector
├── http/                         Attack requests per demo (on demo branches)
├── sandbox/files/                Synthetic files for the MCP demo
└── src
    ├── main/java/com/example/copilot
    │   ├── api/                  Controllers and request/response models
    │   ├── processor/            Orchestration per request
    │   ├── usecase/              Vulnerable and secured use cases
    │   ├── gateway/              Model, vector store, tools, MCP, approvals
    │   ├── transformer/          Gateway models to web-facing models
    │   ├── domain/               Web-facing domain models
    │   ├── identity/             Spring Security, principal, tenant, roles
    │   └── audit/                Audit events and listener
    └── test/java                 Tests that prove each control
```

- Each demo adds its own package, for example `llm`, `rag`, `memory`, `tools`, `mcp` or `actions`.

## Testing

- `mvn test` runs the tests on the current branch.
- Secured profile: all tests pass.
- Vulnerable profile: the attack tests fail. That is the point.
- Tests use a mock model and check what reaches the boundary, so they do not depend on model behavior.
- `02-rag` tests start their own PGVector container with Testcontainers (Docker required).

## Limitations

- This is a teaching demo, not production code.
- The model is scripted. It shows the controls, not real model behavior.
- Secret and PII detection are simple examples. A gate reduces risk. It does not guarantee every sensitive item is found.
- The MCP demo uses stdio, which has no per-call login. A network transport needs real authentication.
- All data is synthetic. Do not put real data in it.

## Contributing

- This repository supports a conference talk. Issues and suggestions are welcome.
- Run `JAVA_HOME=<jdk21> mvn spotless:apply` before you commit.

## License

- MIT. See [LICENSE](LICENSE).

## Author

- thamaraiP
