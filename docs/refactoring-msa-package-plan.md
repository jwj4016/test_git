# MSA-Friendly Refactoring Blueprint

## Goal

Keep the application as a single Spring Boot monolith for now, while restructuring internal packages so each bounded area can be extracted into a microservice later with minimal code movement.

## Principles

- Organize by domain/capability first, not only by technical layer.
- Keep `shared` small (config, exceptions, cross-cutting concerns only).
- Avoid cross-domain DTO sharing where possible.
- Keep dependency direction clear:
  - `api -> application -> domain`
  - orchestration modules (`agent`) call other domains through application interfaces / ports

## Target Package Structure

```text
com.example.opencode
├─ bootstrap
│  └─ OpenCodeMiniServer
├─ shared
│  ├─ config
│  ├─ exception
│  ├─ web          (optional / future)
│  └─ util         (optional / minimal)
├─ health
│  └─ api
├─ file
│  ├─ api
│  ├─ application
│  ├─ dto
│  ├─ domain       (future)
│  └─ support      (future)
├─ tool
│  ├─ api
│  ├─ application
│  ├─ dto
│  ├─ domain       (future)
│  └─ spi          (future)
├─ agent
│  ├─ api
│  ├─ application
│  ├─ dto
│  ├─ domain
│  ├─ planner
│  └─ support
└─ llm
   ├─ api
   ├─ application
   ├─ dto
   ├─ domain
   └─ provider
```

## Package Responsibilities

### `bootstrap`

- Spring Boot entry point only.
- Minimal wiring annotations.

### `shared.config`

- Application-wide configuration classes.
- `AppProperties`, `WebConfig`.

### `shared.exception`

- Common exception types and global exception handler.
- `ApiException`, `GlobalExceptionHandler`.

### `health.api`

- Health and readiness endpoints.
- No business logic dependency.

### `file.*`

- Owns file-system use cases (read/write/replace/delete/list/search).
- Owns workspace path safety checks.
- Exposes file-specific request/response DTOs.

### `tool.*`

- Owns tool registry and tool execution routing.
- Converts generic tool call (`toolName`, `arguments`) into domain use-case invocation.
- Can later become an independent tool execution service.

### `agent.*`

- Owns orchestration loop, execution policy, trace/context.
- Uses `tool` and `llm` modules to fulfill natural-language requests.
- Does not directly implement file-system logic.

### `llm.*`

- Owns provider routing, provider implementations, and LLM conversation/tool-call models.
- `mock` provider supports local testing.
- `openai` provider remains a gateway integration boundary.

## Current-to-Target Mapping (Phase 1)

- `config/*` -> `shared.config/*`
- `exception/*` -> `shared.exception/*`
- `controller/HealthController` -> `health.api.HealthController`
- `controller/FileController` -> `file.api.FileController`
- `controller/ToolController` -> `tool.api.ToolController`
- `controller/AgentController` -> `agent.api.AgentController`
- `controller/LlmController` -> `llm.api.LlmController`
- `service/FileService` -> `file.application.FileService`
- `service/ToolService` -> `tool.application.ToolService`
- `service/AgentService` -> `agent.application.AgentService`
- `dto/ReadFileRequest|WriteFileRequest|ReplaceTextRequest` -> `file.dto.*`
- `dto/Tool*` -> `tool.dto.*`
- `dto/Agent*` -> `agent.dto.*`
- `dto/LlmChat*` -> `llm.dto.*`
- `llm/Llm* models` -> `llm.domain.*`
- `llm/*Client*` + router -> `llm.application` / `llm.provider`
- `agent/AgentExecution*` -> `agent.domain.*`
- `agent/LlmAgentPlanner` -> `agent.planner.LlmAgentPlanner`
- `agent/AgentToolExecutor` -> `agent.support.AgentToolExecutor`

## Refactoring Sequence

1. Remove temporary `__TMP_*` package declarations and align package names with directories.
2. Move DTOs into domain-owned packages.
3. Split `agent`, `llm`, `tool`, `file` into `api/application/domain/...` packages.
4. Resolve duplicate planner classes (`agent/AgentPlanner` vs `agent/application/AgentPlanner`).
5. Replace generic `Map<String,Object>` responses with typed DTOs incrementally.
6. Add module-level tests / package dependency checks.

## Notes

- Phase 1 prioritizes compile stability over perfect purity.
- Physical directory moves can be done gradually as long as package names are corrected first.
- Once stable, create extraction-ready interfaces for `tool` and `llm` calls.
