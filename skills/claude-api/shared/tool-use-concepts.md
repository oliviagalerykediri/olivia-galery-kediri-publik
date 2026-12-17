# Tool Use Concepts

Conceptual foundations of tool use with the Claude API. Language code: the `python/`, `typescript/`, or other language folders. Which tools to expose, long-running-agent context, caching: `agent-design.md`. Sections marked "Detail:" have full reference in the Detail Files at the end — open them before implementing those features.

## User-Defined Tools

### Tool Definition Structure

Each tool requires a name, description, and JSON Schema for its inputs:

```json
{
  "name": "get_weather",
  "description": "Get current weather for a location",
  "input_schema": {
    "type": "object",
    "properties": {
      "location": {"type": "string", "description": "City and state, e.g., San Francisco, CA"},
      "unit": {"type": "string", "enum": ["celsius", "fahrenheit"], "description": "Temperature unit"}
    },
    "required": ["location"]
  }
}
```

With the Tool Runner (beta), schemas generate automatically from function signatures (Python), Zod (TypeScript), annotated classes (Java), `jsonschema` tags (Go), or `BaseTool` subclasses (Ruby). Raw JSON schema is for the manual approach — including PHP's `BetaRunnableTool` (run closure + hand-written schema) — or SDKs without a runner.

Best practices:

- Clear, specific names (`get_current_weather`, not `weather`; also `search_database`, `send_email`).
- Detailed descriptions — Claude uses them to decide when to call. Be **prescriptive about *when* to call it**, not just what it does (e.g. "Call this when the user asks about current prices or recent events"). On recent Opus models, which reach for tools more conservatively, trigger conditions give measurable lift in should-call rate.
- A description for each property; `enum` for fixed value sets.
- Mark only truly required parameters in `required`; make others optional with defaults.
- Keep the tool set focused — too many tools confuse the model — and test that Claude uses them correctly in various scenarios. Sample tool calls can go directly in tool definitions to reduce parameter errors: https://platform.claude.com/docs/en/agents-and-tools/tool-use/implement-tool-use

### Eager input streaming (streaming requests with client tools)

By default the API **buffers and validates each tool-input parameter** before emitting any `input_json_delta` for it — invisible for `{"location": "Paris"}`, but a file-body parameter means nothing arrives until it is fully generated (20K tokens = a multi-minute silent gap). `eager_input_streaming: true` turns buffering off: fragments stream as generated, first fragment immediately, fragments longer. Events unchanged (`content_block_start` -> `input_json_delta` × N -> `content_block_stop`); only timing and the validation guarantee change.

**Default rule:** on a streamed request (`client.messages.stream(...)`, `stream=True`, tool runner with streaming on) defining user-defined tools, set `eager_input_streaming: true` on each. Do not set it on non-streaming requests (ignored), on server tools (`web_search`, `code_execution`, `mcp_toolset`, etc. — not a valid field there), or when the client cannot handle invalid JSON.

What you give up: no server validation/coercion, so accumulated `partial_json` can be cut off at `max_tokens` mid-parameter or be invalid JSON. Both SDKs accumulate with a *tolerant* partial-JSON parser, so malformed input often returns as a silently truncated object rather than an exception — do not rely on an exception. Always:

1. **Validate parsed input against the tool's schema before running the tool** (typed runner helpers do this; raw-schema helpers do not — see detail file).
2. Check `stop_reason == "max_tokens"` when a `tool_use` block is present — a truncated input usually parses as a valid partial object; retry with higher `max_tokens` rather than running the tool. Also stop on `stop_reason == "refusal"` — never execute that turn's tools.
3. Guard the JSON exceptions the SDKs do raise, catching only those and rethrowing typed API errors (`RateLimitError`, `AuthenticationError`, ...); cap retries.
4. If validation fails and you still hold the `tool_use` block, don't run the tool; return the raw text as an error result (`{"type": "tool_result", "tool_use_id": "toolu_01...", "is_error": true, "content": "{\"INVALID_JSON\": \"<unparseable input>\"}"}`, built with the JSON library, not string concatenation) so Claude can retry. If the SDK raised before the block completed, there is no `tool_use_id` — re-issue the request.

Detail: `tool-use-eager-streaming.md` — per-SDK flag setting, validating helpers, exception shapes, availability (older Bedrock deployments 400 on the field; leave off behind a custom `base_url` unless upstream is confirmed real API; `shared/platform-availability.md` is source of truth).

### Tool Choice Options

| Value | Behavior |
|---|---|
| `{"type": "auto"}` | Claude decides whether to use tools (default) |
| `{"type": "any"}` | Claude must use at least one tool |
| `{"type": "tool", "name": "..."}` | Claude must use the specified tool |
| `{"type": "none"}` | Claude cannot use tools |

Any value can add `"disable_parallel_tool_use": true` to force at most one tool per response; by default Claude may request several at once.

**Fable 5.1, Mythos 5.1, Opus 5.5, and Sonnet 5.5 reject forced tool use:** `any`/`tool` return 400 (`tool_choice: type "tool" and "any" are not supported for this model.` — `count_tokens` and Batches too); Fable 5 and Opus 5 accept them. Use `auto` plus a prompt expectation ("Use the get_weather tool to answer") — `strict: true` keeps the schema-valid guarantee — or structured outputs (`output_config.format`) if the forced call only extracted JSON. `auto` doesn't guarantee a call: check and retry. `auto`/`none` unaffected; `disable_parallel_tool_use` with `auto` still means at most one call ("exactly one" via `any`/`tool` is gone); `any` + `strict: true` only where forced use is supported. See `shared/model-migration.md` -> Migrating to Claude Fable 5.1.

### Tool Runner vs Manual Loop

**Tool Runner (recommended default for any custom-tool agent):** the SDK handles the loop — calls the API, executes your tool functions, feeds results back, repeats until Claude stops. Beta in Python, TypeScript, Java, Go, Ruby, PHP, and C#. Python also has MCP conversion helpers (`anthropic.lib.tools.mcp`) — see `python/claude-api/tool-use.md`.

The runner is not a black box; "I need control" is rarely a reason for a manual loop. Each iteration yields the assistant message *before* tools run:

- **Approval/gating** — gate inside the tool's run function (return a "user declined" result), or inspect the yielded call and override with `set_messages_params()` / `setMessagesParams()` / `append_messages()` / `pushMessages()` before it executes.
- **Error interception** — inspect the result before it returns (`generate_tool_call_response()` / `generateToolResponse()`).
- **Result modification** — mutate before it goes back (e.g. add `cache_control`).
- **Per-turn retries/param changes** — e.g. bump `max_tokens` on a truncated turn; bound with `max_iterations`.
- **Streaming and automatic compaction** are supported.

These hooks are SDK helpers, not API parameters — exact names/examples: WebFetch the SDK repo in `shared/live-sources.md` -> *Claude API SDK Repositories* (`tools.md` / `helpers.md`); bundled Python/TypeScript `tool-use.md` files show basic setup. Misconceptions: no Zod/Pydantic required (`betaTool()`/`@beta_tool` accept raw JSON Schema; other SDKs use structs/maps/classes); final-turn detection is easier, not harder (iteration ends when Claude stops calling tools; one-shot `runner.until_done()` / `runner.runUntilDone()` / `RunToCompletion()` exist); approval gates work with it.

**Manual loop** only when you must own the *entire* loop: custom transport, request shapes the SDK cannot build, per-token streaming on SDKs whose runner lacks it, avoiding the beta dependency, or control flow that doesn't fit per-turn hooks (e.g. interleaving unrelated work mid-loop). Approval, logging, interception, result modification, and conditional execution do not require it. Loop until `stop_reason == "end_turn"`, always append the full `response.content` to preserve `tool_use` blocks, and give each `tool_result` its matching `tool_use_id`.

**Security (both approaches):** the runner executes tool functions automatically when Claude requests them. For side effects (sending email, modifying databases, financial transactions), validate inputs and gate destructive operations behind human approval — in the run function or via the yielded message with the runner, inline with a manual loop.

**`pause_turn` (server-side tools):** the API's server-side sampling loop defaults to 10 iterations; hitting it returns `stop_reason: "pause_turn"`. Continue by re-sending the user message and assistant response in another request — the server resumes from the trailing `server_tool_use` block. Do NOT add a "Continue" user message. Cap continuations (e.g. `max_continuations` 5) against infinite loops. Guide: https://platform.claude.com/docs/en/build-with-claude/handling-stop-reasons

SDK tool runners do not auto-resume `pause_turn` (as of `@anthropic-ai/sdk` 0.110.0 / `anthropic` 0.116.0) — it ends the runner as the final message, no error. TypeScript: push the paused turn back inside the iteration body. Python: restart a new runner with it appended, or use a manual loop. See each language's `tool-use.md`.

### Handling Tool Results

Execute the tool from the `tool_use` block, send the result back in a `tool_result` message, continue. On failure set `"is_error": true` with an informative message — Claude will typically try another approach or ask for clarification. If Claude requests multiple tools in one response, handle them all and return all results in a single `user` message.

## Server-Side Tools

Server tools run on Anthropic's infrastructure; you declare them and execute nothing client-side. Detail for all of this section: `tool-use-server-tools.md`.

- **Code execution** — `{"type": "code_execution_20260120", "name": "code_execution"}`, no schema. Isolated container (1 CPU, 5 GiB RAM, 5 GiB disk), no internet, Python 3.11 with data-science libraries pre-installed (more via `pip install`); containers persist 30 days and are reusable via `container_id`. Claude gains `bash_code_execution` and `text_editor_code_execution`. Free with web search/fetch; otherwise $0.05/hour after 1,550 free hours/month per organization. Sanitize downloaded filenames with `os.path.basename()` / `path.basename()` into a dedicated output directory (path traversal).
- **Web search / web fetch** — `{"type": "web_search_20260209", "name": "web_search"}` and `{"type": "web_fetch_20260209", "name": "web_fetch"}`. These versions include **dynamic filtering** (Claude Opus 5.5 / Opus 5 / Fable 5 / Opus 4.8 / 4.7 / 4.6 / Sonnet 5.5 / Sonnet 5 / Sonnet 4.6): Claude writes and runs code to filter results before they reach context; it activates automatically — do not separately declare `code_execution` or pass a beta header for it. The older `web_search_20250305` (no dynamic filtering) remains available. Include standalone `code_execution` only when the application needs it independently; alongside the `_20260209` web tools it creates a second execution environment that can confuse the model.
- **Programmatic tool calling** — Claude composes chained calls into a script in the code execution container; tool results return to the running code, not Claude's context, and only final output returns to Claude. Use for many chained calls or large intermediates to filter first. https://platform.claude.com/docs/en/agents-and-tools/tool-use/programmatic-tool-calling
- **Tool search** — Claude discovers tools from large libraries without loading all definitions; discovered schemas are appended, not swapped in, preserving the prompt cache (`agent-design.md` §Caching for Agents). https://platform.claude.com/docs/en/agents-and-tools/tool-use/tool-search-tool
- **Advisor (beta)** — faster executor (top-level `model`) consults a higher-intelligence advisor (tool's `model`) mid-generation: `{"type": "advisor_20260301", "name": "advisor", "model": "claude-opus-4-8"}` via `client.beta.messages.create(...)`, `betas=["advisor-tool-2026-03-01"]`; optional `max_uses`/`max_tokens`/`caching`. Advisor must be at least as capable as executor or 400 — check the valid-pair table in the detail file first. Response block is always `advisor_tool_result`; switch on `content` type (`advisor_result` plaintext, `advisor_redacted_result` encrypted/replay-only with empty `.text`, `advisor_tool_result_error`). Append full `response.content` later; removing the tool while history holds `advisor_tool_result` 400s. Availability: `shared/platform-availability.md`. Managed Agents: a `{"type": "advisor", "model"}` roster entry instead (`shared/managed-agents-multiagent.md` -> Advisor).

## Beta and Client-Side Tools

Detail for all of this section: `tool-use-beta-and-client-tools.md`.

- **Mid-conversation tool changes (beta `mid-conversation-tool-changes-2026-07-01`)** — add/remove tools between turns without invalidating the cached prefix. Opus 5, Opus 5.5, Opus 4.8, Fable 5, Fable 5.1, Mythos 5, Mythos 5.1, Sonnet 5.5 — not Sonnet 5, not Microsoft Foundry. `tool_addition`/`tool_removal` blocks on a `{"role": "system", ...}` message, tools referenced by `tool_reference` name; added tools must be declared up front with `"defer_loading": true`. Earlier preview header/shapes deprecated. Tool search = *discovery* (Claude finds); this = *control* (application decides).
- **Agent Skills (Messages API)** — pre-built skills (e.g. `pptx`, `xlsx`, `pdf`, `docx`) via the `container` parameter plus code execution; not the Managed Agents surface, no `client.beta.agents`. Each request: `client.beta.messages.create(...)` with beta `code-execution-2025-08-25` (no `skills-2025-10-02` header), `container={"skills": [{"type": "anthropic", "skill_id": "<id>", "version": "latest"}]}`, `tools=[{"type": "code_execution_20260521", "name": "code_execution"}]`. Generated files come back as file IDs; download via the Files API. List skills with `GET /v1/skills` (no beta header).
- **MCP connector (beta `mcp-client-2025-11-20`)** — Anthropic connects server-side to a remote MCP server from the Messages API. Two parameters together, both required: `mcp_servers` (`[{"type": "url", "url": ..., "name": ..., "authorization_token": <optional>}]`) and a `tools` entry `{"type": "mcp_toolset", "mcp_server_name": "<name>"}` whose name matches; every server needs exactly one toolset or validation fails. Optional `default_config` / per-tool `configs` on the toolset.
- **Computer use (client-side)** — your application provides the desktop and executes actions; Anthropic hosts nothing, retains no data. Current shape is the **computer toolset**: `{"type": "computer_toolset_20260801"}`, no `name`/display dimensions, GA on Claude API and Google Cloud, no beta header; optional `configs` disables members (all 17, `zoom` included, on by default). Calls are `tool_use` blocks named by member (`screenshot`, `left_click`, `type`, `zoom`, ...) with `"toolset_name": "computer"`; return one `tool_result` per call echoing it (image only for `screenshot`/`zoom`, `OK` otherwise). Coordinates are in the pixel space of your full screenshots, including after `zoom`. Earlier `computer_20251124` (beta `computer-use-2025-11-24`, `name: "computer"`, dimensions, `input.action`) still works where offered — Bedrock, Claude Platform on AWS, Foundry offer only earlier beta versions — and the forms can't share a request. **Opus 5.5 accepts only the toolset** (`computer_20251124` 400s; `shared/model-migration.md` -> Opus 5.5 Breaking change 4; test on Opus 5, which accepts both). **Sonnet 5.5 accepts only the toolset on Claude API/Google Cloud** (Bedrock still accepts `computer_20251124`; no platform accepts `computer_20250124`; same doc -> Sonnet 5.5 Breaking change 4). https://platform.claude.com/docs/en/agents-and-tools/computer-use/overview
- **Context editing (beta `context-management-2025-06-27`)** — prunes stale tool results/thinking from the transcript (removed, not summarized like compaction). `client.beta.messages.*` with `context_management.edits`: `clear_tool_uses_20250919` (optional `clear_tool_inputs: true`) or `clear_thinking_20251015`. Not the compaction types (`compact_20260112`, beta `compact-2026-01-12`). https://platform.claude.com/docs/en/build-with-claude/context-editing
- **Memory (client-side)** — Claude reads/writes a persistent `/memories` directory (`view`, `create`, `str_replace`, `insert`, `delete`, `rename`); you implement storage, Python/TypeScript/Java SDKs provide helpers. Never store secrets in memory files; mind PII (GDPR/CCPA); reference implementations have no access control — per-user directories and authentication in multi-user systems. https://platform.claude.com/docs/en/agents-and-tools/tool-use/memory-tool.md
- **Bash and text editor (client-side, Anthropic-defined)** — schema-less: `type` + `name` only, never `input_schema`, no custom tool named `"bash"`. Bash `{"type": "bash_20250124", "name": "bash"}`; input `{"command": ...}` or `{"restart": true}` (check `restart` first). Text editor `{"type": "text_editor_20250728", "name": "str_replace_based_edit_tool"}` (optional `max_characters`); `view`/`create`/`str_replace`/`insert`. You execute locally and maintain shell/filesystem. **Security:** commands/paths are untrusted — isolate, allowlist executables, reject shell operators (blocklist insufficient), timeouts/limits, log; canonicalize paths and verify inside a fixed project root.

## Structured Outputs

Not a tool — constrains responses to a JSON schema. Two features: **JSON outputs** (`output_config.format`) for the response format, and **strict tool use** (`strict: true`) guaranteeing valid tool parameters.

Supported: Claude Fable 5, Mythos 5, Fable 5.1, Mythos 5.1, Opus 5.5, Opus 5, Opus 4.8, Sonnet 5.5, Sonnet 5, Haiku 5.5, Haiku 4.5; legacy Opus 4.5 and Opus 4.1 also support it.

Prefer `client.messages.parse()`, which validates against your schema. With `messages.create()` use `output_config: {format: {...}}` — the canonical API parameter (`output_format` is a convenience some SDK methods accept).

Schema limits — supported: basic types, `enum`, `const`, `anyOf`, `allOf`, `$ref`/`$def`, string formats (`date-time`, `time`, `date`, `duration`, `email`, `hostname`, `uri`, `ipv4`, `ipv6`, `uuid`), `additionalProperties: false` (required for all objects). Not supported: recursive schemas, numerical (`minimum`/`maximum`/`multipleOf`) or string (`minLength`/`maxLength`) constraints, complex array constraints, other `additionalProperties` values. Python/TypeScript SDKs strip unsupported constraints before sending and validate them client-side.

Notes: new schemas incur a one-time compilation cost, then a 24-hour cache. Refusals (`stop_reason: "refusal"`) may not match the schema; `max_tokens` may truncate — increase it. Incompatible with citations (400) and message prefilling. Works with Batches, streaming, token counting, and extended thinking.

Full docs: https://platform.claude.com/docs/en/agents-and-tools/tool-use/overview

## Detail Files

- `tool-use-eager-streaming.md` — per-SDK flag setting, which helpers validate, exception handling, platform availability. Open for streaming tool use with large inputs.
- `tool-use-server-tools.md` — code execution (libraries, uploads, containers, response blocks), web dynamic filtering, programmatic calling, tool search, advisor pairs/payloads/options. Open before declaring a server tool or pairing an advisor.
- `tool-use-beta-and-client-tools.md` — mid-conversation block shapes, Agent Skills/MCP examples, computer use, context editing, memory, bash/text-editor per language. Open before implementing any of those.
