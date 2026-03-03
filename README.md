# OpenCode Clone Mini (Java + Spring Boot)

A small starting point for an `opencode`-style file editing service.

This version uses a local HTTP API server built with Spring Boot.

## Why Spring Boot?

- Faster API development (`@RestController`, JSON binding)
- Easy request validation (`@Valid`)
- Centralized exception handling (`@RestControllerAdvice`)
- Easier future expansion (auth, logging, monitoring, web UI)

## Tech Stack

- Spring Boot `3.5.10` (Spring Boot 3.5.x line)
- Java `17+` (required by Spring Boot 3.x)
- Gradle

## MVP Features

- `GET /health`
- `POST /v1/file/read`
- `POST /v1/file/write` (full overwrite)
- `POST /v1/file/replace` (text replace)
- `GET /v1/tools` (LLM tool schemas)
- `POST /v1/tools/execute` (LLM tool execution)
- `POST /v1/agent/run` (mock planner orchestration skeleton)
- `POST /v1/llm/chat` (LLM provider gateway skeleton: `mock`, `openai` stub)
- Safe path check (blocks access outside workspace root)

Current tool set:

- `list_files`
- `search_files` (path + file content)
- `read_file`
- `write_file`
- `replace_text`
- `delete_file` (supports `dryRun`)

## Configuration

Environment variables:

- `PORT` (default: `8080`)
- `WORKSPACE_ROOT` (default: current directory)
- `OPENAI_API_KEY` (planned; `openai` provider skeleton exists but HTTP call is not implemented yet)

## Internal Module Boundaries (Monolith now, MSA-ready later)

The app is still a single Spring Boot deployment, but internal boundaries are now split by domain/capability so each area can be extracted later.

- `shared`: cross-cutting config/exception handling only
- `health`: health endpoint
- `file`: file system use cases (`api`, `application`, `dto`)
- `tool`: tool registry + tool execution (`api`, `application`, `dto`)
- `agent`: orchestration loop/policy/planner (`api`, `application`, `domain`, `planner`, `support`, `dto`)
- `llm`: provider gateway (`api`, `application`, `domain`, `provider`, `dto`)

Current package layout:

```text
com.example.opencode
├─ shared (config, exception)
├─ health (api)
├─ file (api, application, dto)
├─ tool (api, application, dto)
├─ agent (api, application, domain, dto, planner, support)
└─ llm (api, application, domain, dto, provider)
```

Boundary decoupling added for easier MSA extraction:

- `agent -> tool` via `ToolCatalog`, `ToolInvoker`
- `tool -> file` via `FileWorkspaceOperations`
- `llm.api` delegates to `LlmChatService` (controller stays thin)

MSA extraction candidates later:

- `llm-gateway` from `com.example.opencode.llm`
- `tool-service` from `com.example.opencode.tool` (with file adapter split/remote call)
- `agent-orchestrator` from `com.example.opencode.agent` + `AgentService`

## Build and Run (Gradle)

If `gradle` is not installed in your environment:

- Install Gradle locally, or
- Generate a Gradle wrapper elsewhere (`gradle wrapper`) and use `./gradlew`

Current repository state:

- `gradlew` / `gradlew.bat` are not included yet
- Java 17+ is required to run/compile

Example (PowerShell):

```powershell
$env:WORKSPACE_ROOT = "D:\workspace_ai\opencode_clone_with_java"
gradle bootRun
```

## API Examples

### Write file

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/file/write `
  -ContentType "application/json" `
  -Body '{"path":"notes/test.txt","content":"hello","createParents":true}'
```

### Read file

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/file/read `
  -ContentType "application/json" `
  -Body '{"path":"notes/test.txt"}'
```

### Replace text

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/file/replace `
  -ContentType "application/json" `
  -Body '{"path":"notes/test.txt","targetText":"hello","replacementText":"hello world","replaceAll":false}'
```

## Tool Calling API (for LLM integration)

### List tools

```powershell
Invoke-RestMethod -Method GET http://localhost:8080/v1/tools
```

### Execute `read_file`

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/tools/execute `
  -ContentType "application/json" `
  -Body '{"toolName":"read_file","arguments":{"path":"notes/test.txt"}}'
```

### Execute `list_files`

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/tools/execute `
  -ContentType "application/json" `
  -Body '{"toolName":"list_files","arguments":{"path":"notes","recursive":true,"maxResults":100}}'
```

### Execute `search_files`

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/tools/execute `
  -ContentType "application/json" `
  -Body '{"toolName":"search_files","arguments":{"query":"test","path":"notes","maxResults":20}}'
```

`search_files` now matches both:

- relative path (file/dir names)
- UTF-8 file content (skips large/binary-unreadable files)

### Execute `write_file`

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/tools/execute `
  -ContentType "application/json" `
  -Body '{"toolName":"write_file","arguments":{"path":"notes/test.txt","content":"hello","createParents":true}}'
```

### Execute `replace_text`

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/tools/execute `
  -ContentType "application/json" `
  -Body '{"toolName":"replace_text","arguments":{"path":"notes/test.txt","targetText":"hello","replacementText":"hello world","replaceAll":false}}'
```

### Execute `delete_file` (dry run preview)

`delete_file` defaults to preview mode (`dryRun=true`) unless explicitly disabled.

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/tools/execute `
  -ContentType "application/json" `
  -Body '{"toolName":"delete_file","arguments":{"path":"notes/test.txt"}}'
```

### Execute `delete_file` (actual delete)

Deletion requires explicit confirmation and only supports files (not directories).

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/tools/execute `
  -ContentType "application/json" `
  -Body '{"toolName":"delete_file","arguments":{"path":"notes/test.txt","dryRun":false,"confirm":true}}'
```

## Agent Orchestration API (mock planner skeleton)

This endpoint now runs a provider-driven orchestration loop.

- Default provider is `mock`
- `mock` provider behaves like a local heuristic planner
- `openai` provider class exists as a skeleton but is not implemented yet

Execution path (monolith, current):

`AgentController -> AgentService -> AgentPlanner -> LlmClientRouter -> LlmClient(provider) -> AgentToolExecutor -> ToolInvoker(ToolService) -> FileWorkspaceOperations(FileService)`

### Search and read (natural-language request)

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/agent/run `
  -ContentType "application/json" `
  -Body '{"message":"Find \"test\" and read the first matching file","maxToolCalls":5,"llmProvider":"mock"}'
```

### Delete preview (destructive tools allowed)

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/agent/run `
  -ContentType "application/json" `
  -Body '{"message":"Delete notes/test.txt","allowDestructiveTools":true,"llmProvider":"mock"}'
```

### Actual delete (explicit confirm phrase)

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/agent/run `
  -ContentType "application/json" `
  -Body '{"message":"Actual delete notes/test.txt confirm","allowDestructiveTools":true,"llmProvider":"mock"}'
```

## LLM Gateway API (provider abstraction skeleton)

Use this endpoint to test provider wiring independently from agent orchestration.

### Mock provider

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/llm/chat `
  -ContentType "application/json" `
  -Body '{"provider":"mock","message":"Find \"test\" and read it"}'
```

### OpenAI provider skeleton (currently returns not implemented)

```powershell
Invoke-RestMethod -Method POST http://localhost:8080/v1/llm/chat `
  -ContentType "application/json" `
  -Body '{"provider":"openai","model":"gpt-5-mini","message":"Hello"}'
```

## Notes

- Java 17+ is required (Spring Boot 3.x).
- `openai` provider is still a skeleton (`NOT_IMPLEMENTED`); use `mock` provider for local testing.
- Gradle wrapper is not yet committed in this repository, so local `gradle` is needed unless wrapper is added.

## Next Steps

- Add line-based patch endpoint
- Return diff preview before write/delete
- Replace `Map<String,Object>` responses with typed DTOs (especially `file`, `tool`)
- Add package dependency tests (enforce `api -> application`, keep `shared` minimal)
