# Managed Agents - Multiagent Sessions

A coordinator agent can delegate to other agents within one session. All agents **share the container and filesystem**; each runs in its own **thread** — a context-isolated event stream with its own conversation history, model, system prompt, tools, MCP servers, and skills (from that agent's own config). Threads are persistent: the coordinator can send a follow-up to a subagent it called earlier and that subagent retains its prior turns.

The SDK sets the `managed-agents-2026-04-01` beta header automatically on all `client.beta.{agents,sessions}.*` calls; no additional header is required for multiagent. Platform guide: `https://platform.claude.com/docs/en/managed-agents/multiagent-orchestration.md`. For per-language bindings beyond Python, WebFetch that URL (see `shared/live-sources.md`).

## When to use it - start with `self`, then add cheaper workers

**If the agent's work splits into independent pieces** — several sources, many files/records, "look into N things, then summarize" — or one piece would fill its context, **use a multiagent session instead of one long single-threaded loop.** Pieces run in parallel fresh threads in the same container; only reports return, so the coordinator stays small. No orchestration code: delegation tools are automatic, client still creates one session, reads one stream. For work too big to hand out one task at a time (reviewing hundreds of documents, cross-checking many sources), dynamic workflows fit better than a roster — see § Dynamic workflows.

**Not for one question at a time.** A Q&A/tutoring/support agent works out each answer itself: no roster of solvers/checkers/voters/auditors redoing it, and no client-side second pass (re-check loop, another session/model call), however strongly accuracy is stressed — each pass multiplies every answer's cost. A non-model check in your code (e.g. cited quotes appear verbatim) is fine, as is sending a failure back to the same session a few times at most. For accuracy: give it the documents/tools, tell it in `system` to check its work before replying, raise effort (`model: {"id": ..., "effort": ...}` — `shared/managed-agents-core.md` § Effort). An advisor (§ Advisor) is separate, not an extra pass. If the user explicitly asks for a checker, build it and state its per-answer cost. Delegating fan-out reading for one question (Step 1), or workflows across hundreds of documents, is still fine.

**Step 1 — the smallest useful roster is the agent itself.** Add a `multiagent` block whose only entry is `{"type": "self"}`. The coordinator can then hand self-contained sub-tasks to copies of itself — same model, system prompt, and tools, minus the ability to delegate further — and combine what they report. Nothing else changes; `sessions.create()` is unchanged.

```python
agent = client.beta.agents.create(
    name="Research assistant",
    description="Researches a question end to end. A copy can be spawned to own one well-scoped sub-question.",
    model="claude-opus-5-5",
    system="You are a research assistant. When a request splits into independent sub-questions, delegate each to a copy of yourself, one self-contained task per copy, then verify and combine their reports.",
    tools=[{"type": "agent_toolset_20260401", "default_config": {"permission_policy": {"type": "auto"}},
            "configs": [{"name": n, "enabled": True} for n in ("web_fetch", "web_search")]}],
    multiagent={"type": "coordinator", "agents": [{"type": "self"}]},
)
session = client.beta.sessions.create(agent=agent.id, environment_id=env.id)
```

**Step 2 — move reading-heavy work to a cheaper model.** Delegated research is mostly searching/reading/extracting: many input tokens, little hard reasoning. Add a smaller-model agent (Claude Haiku 5.5, or Sonnet 5.5 for more judgment) with a narrow `system` prompt and only needed tools, listed next to `self`; it runs and bills on its own `model`/`system`/`tools`, leaving the large model for planning, checking, synthesis.

**Step 3 — add dedicated specialists** the same way when sub-tasks need different skills. One rostered agent can spawn many times (e.g. several read-only reviewers, independent passes); the lead de-duplicates, verifies against the code, keeps fix and summary. Pipelines fit too (extractor → verifier → lead writing `/mnt/session/outputs/`); put input/output paths in every task. Full Step 2/3 code: `shared/managed-agents-multiagent-examples.md`.

- **Good fits:** parallel research across sources; reading large amounts without filling the coordinator's context; specialists with narrow prompts/tool sets. **Poor fit:** a small single-step task — every delegation costs a round-trip and a re-briefing.
- **Write `name` and `description` for the coordinator to read.** It chooses whom to spawn from them (the `self` entry is listed under the coordinator's own name), so say what each agent is good at and what to hand it. Names must be unique across the roster; don't name an agent `self`.
- **Say how to delegate in the coordinator's `system` prompt** — what to whom, how many at once, what to keep, what is too small (sample: `shared/model-migration.md` *Delegating to subagents*). Subagents see none of the coordinator's conversation; each task carries its paths, constraints, report format. Spawning returns immediately; the report arrives in a later turn.
- **Web domain lists layer, never widen:** a roster agent is bound by its own `allowed_domains`/`blocked_domains`, every caller's, and the coordinator's current lists (allow intersect, block union). Keep its allow-list inside the coordinator's or every call fails `url_not_allowed` (`shared/managed-agents-tools.md`).
- **Limits:** 1–20 roster entries (at most one `self`; each can be spawned many times), one level of delegation, at most 25 child threads per session including idle ones — archive finished threads if a long session needs more. Advisor and workflow-run threads are exempt from the 25.

## Declare the roster on the coordinator

`multiagent` is a **top-level field** on `agents.create()`/`agents.update()` — **not** a `tools[]` entry and not on `sessions.create()`; the roster is resolved from the coordinator's config. The `coordinator` type takes `agents: [...]`; the other variant, `{"type": "multiagent_20261001"}`, puts the roster under `subagents.predefined_agents`, turns dynamic workflows on unless `workflows` is `{"type": "disabled"}`, and turns delegating on unless `subagents` is disabled — for a roster only, use `coordinator`.

| Roster entry | Shape | Notes |
|---|---|---|
| String shorthand | `"agent_abc123"` | Latest version of a stored agent. |
| Agent reference | `{type: "agent", id, version?}` | Omit `version` to pin the latest at coordinator save time. |
| Self | `{type: "self"}` | Coordinator spawns copies of itself. |
| Advisor | `{type: "advisor", model}` | Primary thread consults it mid-turn; at most one. See § Advisor. |

Session `agent_with_overrides` apply to **coordinator + `self` copies** only; ID-referenced roster agents keep their as-created config. Coordinator tools: `list_agents`, `send_to_agent`. **One level only, enforced:** rostering an agent that itself has `multiagent` set (either type, even with workflows disabled) fails create/update with a validation error.

**Inference geo pins must be roster-uniform.** The coordinator's `model.inference_geo` pin and every roster member's must all be the same value or all unset (`shared/managed-agents-core.md` § Pinning inference geography). A mismatch is a 400, both at agent save and when a session-create `model` override changes any pin.

## Dynamic workflows - for work too big to hand out one task at a time

When the job is too big to hand out one task at a time — reviewing hundreds of documents, cross-checking many sources, repeating the same step across many items — turn on **dynamic workflows**. The agent writes a plan that runs many agents in phases and combines what they return; the server carries it out in the background as a **workflow run**, so the agent can keep working or end its turn. This is `multiagent: {"type": "multiagent_20261001", "workflows": {"type": "enabled"}}` on the Managed Agents agent — not Claude Code's own dynamic workflows (its `Workflow` tool).

**Choose by shape.** Roster: several well-scoped tasks or cheaper workers/specialists; each is a thread you can list/stream; can include an advisor. Workflows: more pieces than 25 child threads hold — if a roster would batch the whole job, use workflows; follow by phases, read each thread. Neither: simple or one-question-at-a-time agents. Workflows combine with a roster (`subagents`) and advisor; a plan uses `workflows.predefined_agents` plus agents it defines, not the roster.

**If the user said no dynamic workflows** (request or during build), leave them off and say so in your closing reply; roster-only means `coordinator`, or explicit `workflows: {"type": "disabled"}` on the new type (workflows and `subagents`/`inline_agents` default on there). Silence is not a no when the job is too big to hand out. When on, closing reply says: on, what they do here (phased background agents vs roster batches), every run agent uses tokens so the session needs a budget, how to turn off, and that it is built on Claude Managed Agents (one sentence if chosen because project/CLAUDE.md/memory already uses it).

**Configure explicitly** (write `{"type": "enabled"}` despite the default). `workflows.predefined_agents`: up to 20 created agents (roster forms minus advisor). `workflows.inline_agents` disabled stops plan-defined agents and then requires ≥1 listed agent, else 400; `subagents` mirrors this as the roster. Advisor is `advisor: {"type": "enabled", "model": ...}`, never a roster entry here. Omitted members default (`workflows`/`subagents` on, `advisor` off). Same block in `ant apply` YAML frontmatter; TypeScript in the detail file.

```python
agent = client.beta.agents.create(
    name="Contract Reviewer",
    model="claude-opus-5-5",
    system="You review contracts. When you're asked to review more than a few contracts, start a workflow run that reads them in parallel and combines the findings. Review one or two contracts yourself, without a run.",
    tools=[{"type": "agent_toolset_20260401"}],
    multiagent={"type": "multiagent_20261001", "workflows": {"type": "enabled"}},
)
```

**Use the SDK's own types** (`BetaManagedAgentsMultiagent20261001Params` in Python and TypeScript, and every `workflow_run.*` event). On an older SDK, ask the user to upgrade (Python 0.x to 1.x: `python/claude-api/sdk-upgrade.md`); if they decline or no release has the types yet, build via cURL/`ant` and leave a note to upgrade. Don't cast the block/events or silence the type checker.

**Always add a system-prompt line saying when to start a run** — no API starts one; the agent plans from your `user.message` (a user can also ask for a run there). Name run-worthy domain tasks and small self tasks; never "always use a workflow run" (tokens). The prompt can also shape the run (second reviewer per item, failed items listed not covered, date/time to every agent, time limit) — detail file.

**What run agents get:** predefined agents keep their own config; plan-defined agents get the plan's prompt, session model, and its `tools`/`mcp_servers`/skills (all today, not promised) with permission policies. No list = all plan-defined. Server creates threads as needed.

**Rules that bite:** budget only at session create, runs included (`shared/managed-agents-core.md` § Session budgets); runs pause at it, resume on raise/remove. Existing sessions copy settings at create. A `multiagent` agent can't be rostered/predefined. Off is `{"type": "disabled"}`, never `null` (restores default). Update-merge, type switches, `ant__...` tool restrictions: detail file.

**Following a run** / **Reading the plan the agent wrote** essentials: follow only `workflow_run.*` events (primary stream + event list; no webhooks, no list-runs endpoint, plan returned nowhere), `created` → `status_ended` (`error` is not the end). Done = first `session.status_idle`/`end_turn` with no run open; paused runs don't keep the session `running`, and `requires_action`/`budget_reached`/`retries_exhausted` idles don't count. After `status_ended` the agent turns on an off-stream notice — don't wait for `agent.thread_message_received`. Answer run-thread tool calls on arrival. `user.interrupt` ends no run; ask via `user.message` to stop runs. No archive/delete/session-`agent` update while a run is open. Limits: 64 concurrent threads today (not promised), 1,000/run life, 24h default lifetime (agent-only shorter), 10 open runs. Payloads, phases/results, done edge cases, follow loops, plan approval/inspection, interrupt/budget/archive: `shared/managed-agents-multiagent-dynamic-workflows.md`.

## Threads, events, and previews

The session stream is the **primary thread**: coordinator trace plus condensed subagent activity (status/messages, not every tool call). Drill in via `client.beta.sessions.threads.*` (`.list`, `.retrieve`, `.archive`, `.events.list`, `.events.stream`; HTTP `/v1/sessions/{sid}/threads`). Any thread `running` ⇒ session `running`. Drain a thread stream until `session.thread_status_idle`, checking `stop_reason`. Per-thread `usage.list_cost` doesn't sum to the session total; the session figure is authoritative.

**A session budget is one shared cap across all threads** — no per-thread caps. Each thread is priced at its own served model and threads pause independently (`stop_reason: budget_reached`); one can pause while another finishes its in-flight request, and a thread waiting on `requires_action` outranks the cap at session level.

Session-stream events: `session.thread_created` (carries `workflow_run_id`, null except on run threads), `session.thread_status_running`/`_idle` (inspect `stop_reason`)/`_rescheduled`/`_terminated`, and `agent.thread_message_sent`/`_received`. **Direction is relative to the thread whose stream carries the event**, not the coordinator — the same task is `_sent` on the primary stream and `_received` on the child's; reading `_received` as "a subagent finished" is wrong on a child stream.

**Previews are thread-scoped.** A child's `event_deltas[]` text previews arrive only on that child's stream, never cross-posted to the session stream. Only plain assistant text previews: a reply to the coordinator rides `agent.thread_message_sent` and is never previewed, so a report-only worker streams no deltas — its prompt must make it write the answer as a plain message first, then report. Full tables, `SessionThread` fields, and preview mechanics: `shared/managed-agents-multiagent-threads-advisor.md`.

## Advisor

An `{"type": "advisor", "model": "<model id>"}` roster entry (exactly those two fields; alone or alongside other entries) gives the **primary thread** a model to consult mid-turn for strategic guidance. On the `multiagent_20261001` type it is the `advisor` member instead. It differs from the Messages API server tool (`advisor_20260301`, `shared/tool-use-concepts.md`): **no `max_uses`, `max_tokens`, or `caching` fields**, and advice arrives as thread events, not `advisor_tool_result` blocks.

Default advisor Claude Opus 5.5 is **redacted** (agent reads server-side; client sees `[{"type": "redacted"}]`). Plaintext (e.g. `claude-opus-4-8`) requires agent model ≤ Opus 4.8; Opus 5.5/5, Sonnet 5.5, Fable 5.1, Mythos 5.1 agents pair only with redacted advisors. Pairing validated at save (capability bar; agent not more capable, equals ok; else 400). At most one, reserved name `anthropic.advisor` (same-named member = 400), echoed last. Primary thread only — invisible to `list_agents`/`send_to_agent`; roster agents can't consult. Exempt from 25-thread limit; billed at advisor rates; caching automatic. Remove by omitting it (`"multiagent": null` if sole entry; `advisor: {"type": "disabled"}` on new type). Event order/delivery/failure: detail file § Advisor.

## Tool permissions, interrupting, and archiving

When a subagent needs your client (approval-paused tool call or custom tool result), the request is **cross-posted to the primary thread** with `session_thread_id` naming the origin — watch only the session stream. Reply with `user.tool_confirmation` (`tool_use_id`) or `user.custom_tool_result` (`custom_tool_use_id`); the server routes by that id, so don't send `session_thread_id` back. Workflow-run threads cross-post too; answer on arrival, without waiting for a `requires_action` idle.

**`auto` in multiagent sessions:** only your `user.message` events on the primary thread can lead the server to allow a call it would otherwise deny under `auto`; nothing in a subagent's thread carries that weight. A call denied under `auto` is **not** cross-posted — it appears only on the subagent's own stream, and the subagent keeps running.

- **`user.interrupt` without `session_thread_id` interrupts every non-archived thread, including the primary** — not primary-only. Pass `session_thread_id` to target one. With runs open, see the dynamic-workflows detail file.
- Against a child blocked on `requires_action`, interrupt closes pending calls with an error result (`"Tool execution was interrupted before completion. Please retry."`) and re-emits idle `end_turn` without sampling the model. Against idle `end_turn`/`budget_reached` it is a no-op; naming a terminated thread is a 400. (Self-hosted exception: interrupt re-queues failed claimed work — `shared/managed-agents-self-hosted-sandboxes.md`.)
- **Archive requires idle, and `requires_action` counts as idle** — only a running thread must be interrupted first. A workflow run's thread can't be archived while its run is open.

## Pitfalls

- **Don't put the roster on `sessions.create()` or in `tools[]`.** Update the coordinator, then start a session referencing it.
- **Don't assume shared context.** Threads share the filesystem, not history or tools; the delegated message (or disk) must carry what the subagent needs.
- **Depth > 1 is a validation error.** Only the session's coordinator delegates.
- **Don't turn workflows on by accident.** On `multiagent_20261001`, `workflows` and `subagents` (with `inline_agents`) default on, including via `null` on update; to keep a roster without self-defined delegates set `subagents.inline_agents` to `{"type": "disabled"}` (`subagents: {"type": "disabled"}` turns the roster off too). Roster-only: `coordinator`, or `workflows: {"type": "disabled"}` — later updates omitting `workflows` keep it off.
- **Don't enable workflows without a conditional system-prompt line** saying when to start a run, and leave them off for simple agents.

## Detail Files

Open with `muse.read` only when the work needs them:

- `shared/managed-agents-multiagent-examples.md` — full Step 2 cheaper-worker and Step 3 specialist (reviewer/test-writer) code and the specialist-pipeline shape. Open when writing a worker/specialist roster.
- `shared/managed-agents-multiagent-dynamic-workflows.md` — TypeScript/`ant` config, shaping a run from the system prompt, update/off/budget rules, **Following a run** (events, phases, results, run threads, reconnect), when work is done, Python/TypeScript follow loops, **Reading the plan the agent wrote** and inspecting it, **Interrupting with runs open**, behavior while a run is open, and **Limits**. Open when following, debugging, improving, or stopping a run.
- `shared/managed-agents-multiagent-threads-advisor.md` — thread endpoints and `SessionThread` fields, the full multiagent event table, subagent text previews, **Advisor** consultation/delivery/failure detail, tool-confirmation code, and interrupt/archive edge cases. Open when handling threads, events, previews, or an advisor.
