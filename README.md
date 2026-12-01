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

### 01-llm: policy gate before the model

- Branch: `01-llm`. Attack file: `http/01-llm.http`.
- Flow: minimize → classify → detect and redact → policy decision → approved endpoint.
- RESTRICTED (`CONFIDENTIAL SOURCE`) is blocked. Secrets and PII are redacted. Chat lines are dropped.
- Secrets use our own regex rules. PII uses Phileas. Plug an enterprise DLP in at `PromptGate`.
- Names: Phileas with the local Ph-Eye ONNX model (about 106 MB, git-ignored). Download once into `models/ph-eye-pii-en-xsmall/`:
  - Files from `huggingface.co/philterd/ph-eye-pii-en-xsmall`, folder `onnx/`: `model.onnx`, `spm.model`, `tokenizer.json`, `tokenizer_config.json`, `gliner_config.json`.
  - Without the model, the secured profile cannot redact names, and the name test is skipped.
- Run secured: `mvn spring-boot:run -Dspring-boot.run.profiles=secured`, then send the requests in `http/01-llm.http`.
- Run vulnerable: same, with `-Dspring-boot.run.profiles=vulnerable`.
- The endpoint comes from server config (`copilot.llm.endpoint`), never from the request. An `endpoint` field in the body is ignored.
- Expected on secured: no log line for attack 1, because the model is never called. For attack 2 the log shows the redacted text with no API key, name or lunch chat. Attack 1 blocked, attack 2 allowed and redacted, attack 3 allowed and redacted (the endpoint choice is ignored).
- Request 4 is Alice's checkout question. The mock model has no company data, so it answers blind: "I can't see your systems. Common causes: slow database, smaller pool, cold caches."
- The paste ends with the safe line `p95 2.4s since 4.2.`, which is allowed through.
- Watch the app terminal. The log line `model received: ...` shows exactly what reached the model.
- Expected on vulnerable: all three reach the model unchanged. The log shows the confidential source, the customer name and the API key.
- Proof: `LlmGatePolicyTest` and `UnapprovedEndpointTest`. A blocked request never invokes the model client (`verifyNoInteractions`). A configured endpoint that is not approved is blocked.
  - Secured: `mvn test -Dtest=LlmGatePolicyTest` passes.
  - Vulnerable: `mvn test -Dtest=LlmGatePolicyTest -Dspring.profiles.active=vulnerable` fails.

## Status

- Branch `main`: security, audit, mock model, base layers. Built and tested.
- Branch `01-llm`: built and tested.
- Other demo branches: `02-rag` to `06-actions`. Each one is built and tested.
