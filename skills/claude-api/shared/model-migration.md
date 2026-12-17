# Model Migration Guide

> **If you arrived via `/claude-api migrate`:** this is the right file. Execute the steps below in order - do not summarize them back to the user. Start with Step 0 (confirm scope) before touching any file, then Step 1 (classify each file), then open the detail file for the target model (see Detail Files) and apply its checklist. Migrations layer: apply each intermediate version's section in order up to the target, except where a later section says it replaces an earlier one.

For the latest, authoritative version (with code samples in every supported language), WebFetch the **Migration Guide** URL from `shared/live-sources.md`. Use this file and its detail files as the consolidated, skill-resident reference; fall back to the live docs whenever a model launch or breaking change may have shifted the picture. Model IDs written here are authoritative - do not WebFetch to verify a target ID, and do not append date suffixes to aliases (`claude-opus-5-5`, not a dated variant). Guessing an ID will 404; exact strings are in `shared/models.md`.

**Default targets:** Claude Opus 5.5 (`claude-opus-5-5`) for Opus/"latest model" requests, Claude Sonnet 5.5 (`claude-sonnet-5-5`) for Sonnet, Claude Haiku 5.5 (`claude-haiku-5-5`) for Haiku. Migrate to Claude Fable 5.1 / Mythos 5.1 only when the user explicitly chose it - it is above Opus-tier pricing and not the default upgrade path.

## Step 0: Confirm the migration scope

**Before any Write, Edit, or MultiEdit call, confirm the scope.** If the user's request does not explicitly name a single file, a specific directory, or an explicit file list, **ask first - do not start editing**. Even imperative requests like "migrate my codebase", "move my project to X", "upgrade to Sonnet 5.5", or bare "migrate to Opus 5.5" leave scope ambiguous. "My project", "my code", "the whole thing", "everywhere", "across the repo" say *what*, not *where*. If the user did not name a target model either, ask which model in the same turn.

Offer the common scopes and wait: (1) the entire working directory, (2) a specific subdirectory (e.g. `src/`, `services/billing/`), (3) a specific file or list of files. Proceed without asking only when scope is already unambiguous - an exact file, a specific directory, a file list, or an earlier answer to this question. If you cannot name precisely which files the change touches from the prompt alone, ask.

For large repos, size the question first with a per-directory count, and confirm `git status` is clean before surveying (unexpected modifications mean a concurrent process; stop and investigate):

```sh
rg -l "<old-model-id>" --type-not md | cut -d/ -f1 | sort | uniq -c | sort -rn
```

Present the breakdown in the scope question (e.g. *"Found 217 references across 3 directories: api/ (130), api-go/ (62), routing/ (25). Which to migrate?"*).

## Step 1: Classify each file

Not every file containing the old model ID calls the API. Classify before editing:

| # | Bucket | Looks like | Action |
|---|---|---|---|
| 1 | **Calls the API/SDK** | `client.messages.create(model=...)`, request payloads | Swap the model ID **and** apply the target's breaking-change checklist. |
| 2 | **Defines or serves the model** | Registries, OpenAPI specs, routing/queue configs, policy enums, generated catalogs | Old entry **stays** (still served). Ask: (a) add new alongside, (b) leave alone, (c) retire old. Never blind-replace; if you can't ask, default to (a) and flag it. |
| 3 | **References the ID as an opaque string** | UI fallback constants, capability-gate substring checks, test fixtures, label parsers, env defaults | Usually swap and verify parsers/regexes handle the new ID - after the sub-cases below. |
| 4 | **Suffixed variant ID** | `claude-<model>-<suffix>` like `-fast`, `-1024k`, `[1m]`, dated snapshots | Deployment/routing identifiers, not the public ID. **Do not assume a new-model equivalent exists**; verify in the registry, else leave and flag. Exception: `-fast` strings are rewritten to Claude Opus 5.5 plus `speed="fast"` and the `fast-mode-2026-02-01` beta (see Fast Mode in the Opus 4.7 detail file). |

Bucket 3 sub-cases, checked before swapping:

- **Capability gate** (`if 'opus-4-6' in model_id:`): **add the new ID alongside**, don't replace, unless you know no old-model traffic will hit the gate. Replacing silently disables the feature for old-model traffic.
- **Registry-assert test** (`assert "claude-X" in supported_models`): add an assertion for the new model, keep the old. Heuristic: multiple versions in a list = registry test; one model compared only to itself = generic fixture.
- **Frozen/generated snapshot:** regenerate, don't hand-edit.
- **Coupled to a definer** (shared `conftest` seed list, billing-tier/rate-limit enum, generated SKU catalog): verify the definer has a new-model entry first; if not, add one reusing the nearest tier as placeholder, or ask how to populate it. **Do not skip the test** - swapping without the definer fails at runtime.

Test fixtures rarely set sampling params, so expect mostly clean breaking-change scans there - but the scan is still required. Also grep first for intentionally-flagged sync markers (`MODEL LAUNCH`, `KEEP IN SYNC`, `@model-update`, or the repo's convention) - they point at the load-bearing changes.

## Explain every change you make

For each edit, tell the user what you changed and why, tied to the specific API or behavioral change - in your summary as you work, not only at the end. Be especially explicit about **system-prompt edits**: quote before/after, state the behavioral shift that motivates it, and mark which prompt edits are **optional tuning** (tone, length, subagent guidance) versus code edits **required to avoid a 400** (sampling params, `budget_tokens`, prefills, forced `tool_choice`). Never present an optional prompt change as mandatory. Offer several prompt-tuning edits as a short list the user can accept or decline item by item.

## Before you migrate

Check which features the code uses; each maps to a detail-file section:

- `thinking: {type: "enabled", budget_tokens: N}` - deprecated on 4.6, 400s on Opus 4.7+, Sonnet 5+, Haiku 5.5, Fable 5.1, Opus 5.5. Use adaptive thinking + `output_config.effort` (inside `output_config`, not top-level; `max` errors on Sonnet 4.5/Haiku 4.5).
- Assistant-turn prefills (final `role: "assistant"`) - 400 on Opus/Sonnet 4.6 and every later target here. Replace per use: `output_config.format` for JSON/schema, enum tool for labels, system-prompt instruction for preambles, user-turn continuation for interrupted responses.
- Non-default `temperature`/`top_p`/`top_k` - 400 on Opus 4.7+, Sonnet 5+, Haiku 5.5 (exact accepted values differ; see target file). On Claude 4.x keep at most one of `temperature`/`top_p`.
- Top-level `output_format` - deprecated API-wide; move to `output_config.format`.
- `max_tokens > ~16000` - stream on any model (SDK HTTP timeouts); ceiling 128K on current models except Haiku 4.5 (64K). Moving Sonnet 4.5 -> 4.6 with no `effort` set: 4.6 defaults to `high`, changing latency/cost - set it explicitly.
- Beta headers `effort-2025-11-24`, `fine-grained-tool-streaming-2025-05-14`, `interleaved-thinking-2025-05-14` - GA on 4.6; remove and drop from `client.beta.messages.create` to `client.messages.create` (keep interleaved only with the transitional `budget_tokens` escape hatch on 4.6).
- Forced `tool_choice` (`any`/`tool`) - 400 on Fable 5.1, Opus 5.5, Sonnet 5.5. Use `auto` + prompt steering + `strict: true`, or structured outputs.
- History editing (rebuilding `system`/`tools`/earlier messages, deleting reminders or tool results) - invalidates preserved thinking blocks on Fable 5.1, Opus 5.5, Sonnet 5.5, Haiku 5.5; keep histories append-only (canonical rules in the Fable 5.1-from-Fable 5 detail file).
- Code reading `content[0]` or `block.thinking` directly - Claude Opus 5+, Sonnet 5+, Haiku 5.5, and Fable 5.1 think by default and omit thinking text by default, and can return `stop_reason: "refusal"` with empty/partial content. Read blocks by `type`; branch on `stop_reason` before reading content.
- Aggressive prompt language (`CRITICAL`, `MUST`, `If in doubt, use X`) - overtriggers from 4.6 on; dial back. For a standing audit beyond this migration, read `shared/prompt-audit.md`.
- Coming from 3.x/4.0/4.1: also tool versions (`text_editor_20250728` + `str_replace_based_edit_tool`, both fields; delete `undo_edit`; `code_execution_20260521`), `refusal` and `model_context_window_exceeded` stop reasons, trailing-newline tool params, Haiku rate-limit pools.

Then test on a single request before rolling out. Note: changing the model string invalidates the prompt cache - the first request on the new model writes it fresh, though `cache_control` breakpoints keep working.

## Destination models

| If you're on... | Migrate to | Layered path |
|---|---|---|
| Claude Mythos Preview (`claude-mythos-preview`) | `claude-mythos-5-1` (Glasswing) or `claude-fable-5-1` (GA) | Fable 5.1 file, then Fable 5.1-from-Fable 5 file |
| Claude Fable 5 / Mythos 5 | `claude-fable-5-1` / `claude-mythos-5-1` | Fable 5.1-from-Fable 5 file |
| Claude Opus 5 | `claude-opus-5-5` | Opus 5.5 file (lower price $4/$20; thinking can't be disabled, forced `tool_choice` 400s, preserved thinking, computer toolset) |
| Opus 4.8 | `claude-opus-5-5` | Opus 5 file, then Opus 5.5 file (which replaces Opus 5's thinking-disabled route and `computer_20251124`) |
| Opus 4.7 | `claude-opus-5-5` | Opus 4.8 section, then Opus 5, then Opus 5.5 |
| Opus 4.6 | `claude-opus-5-5` | Opus 4.7 breaking changes, 4.8 re-tuning, Opus 5, Opus 5.5 |
| Opus 4.0/4.1/4.5, Opus 3 | `claude-opus-5-5` | 4.6 file, then 4.7, 4.8, Opus 5, Opus 5.5 in order |
| Claude Sonnet 5 | `claude-sonnet-5-5` | Sonnet 5.5 file (same prices/tokenizer; `disabled` thinking 400s - `between_tools` instead, forced `tool_choice` 400s, preserved thinking, computer toolset, fewer advisor pairings) |
| Sonnet 4.6 | `claude-sonnet-5-5` | Sonnet 5 file, then Sonnet 5.5 file (which replaces its thinking-disabled route, Bedrock forced `tool_choice`, `computer_20251124`, and effort advice) |
| Sonnet 4.0/4.5/3.7/3.5 | `claude-sonnet-5-5` | 4.6 changes, then Sonnet 5, then Sonnet 5.5 |
| Claude Haiku 4.5 | `claude-haiku-5-5` | Haiku 5.5 file (1M context/128K output; `budget_tokens`, non-default sampling, prefill 400; computer toolset; history-editing check; newer tokenizer; `effort` default `medium`; safeguard refusals, no server-side fallback) |
| Haiku 3/3.5 | `claude-haiku-5-5` | 3.x changes in the 4.6 file, then Haiku 5.5 |

Rename rule: every older Opus alias (`claude-opus-5`, `-4-8`, `-4-7`, `-4-6`, `-4-5`, `-4-1`, `-4-0`) maps to `claude-opus-5-5`; `claude-sonnet-5`/`-4-6`/`-4-5`/`-4-0` to `claude-sonnet-5-5`; `claude-haiku-4-5` (or `-20251001`) to `claude-haiku-5-5`; `claude-fable-5` to `claude-fable-5-1`; `claude-mythos-5` to `claude-mythos-5-1`. Older aliases stay active and can be pinned if the user needs time - see `shared/models.md`.

**Amazon Bedrock** (`AnthropicBedrockMantle` client or `bedrock-mantle.{region}.api.aws`): same breaking changes, but IDs carry an `anthropic.` prefix (`anthropic.claude-opus-5-5`, `anthropic.claude-sonnet-5-5`, `anthropic.claude-haiku-5-5`, `anthropic.claude-fable-5-1`; `anthropic.claude-mythos-5-1` us-east-1 only, not publicly listed). Keep/add the prefix; a bare `claude-*` ID 400s there. Skip the `code_execution_*` checklist item and Task Budgets on Bedrock; fine-grained tool streaming is on its newer serving stack only (`shared/platform-availability.md`). The legacy Bedrock `InvokeModel`/`Converse` ARN-versioned IDs are out of scope here.
**Claude Platform on AWS** (`AnthropicAWS` or `aws-external-anthropic.{region}.api.aws`): bare first-party IDs, every section applies unchanged, nothing to skip, no `anthropic.` prefix (`shared/claude-platform-on-aws.md`).

## Retired and deprecated models

Retired models return 404 - update immediately. As of 2026-12-15 every date below has passed, including the formerly deprecated rows. The replacement column is the documented drop-in; for the latest model in the tier use the destination table above instead.

| Model | Retired | Replacement |
|---|---|---|
| `claude-3-7-sonnet-20250219` | Feb 19, 2026 | `claude-sonnet-5-5` |
| `claude-3-5-haiku-20241022` | Feb 19, 2026 | `claude-haiku-5-5` |
| `claude-3-opus-20240229` | Jan 5, 2026 | `claude-opus-4-8` |
| `claude-3-5-sonnet-20241022`, `claude-3-5-sonnet-20240620` | Oct 28, 2025 | `claude-sonnet-5-5` |
| `claude-3-sonnet-20240229`, `claude-2.1`, `claude-2.0` | Jul 21, 2025 | `claude-sonnet-5-5` |
| `claude-3-haiku-20240307` | Apr 19, 2026 | `claude-haiku-5-5` |
| `claude-opus-4-20250514` | June 15, 2026 | `claude-opus-4-8` |
| `claude-sonnet-4-20250514` | June 15, 2026 | `claude-sonnet-5-5` |

## Per-target sections

Each target's full section and `[BLOCKS]`/`[TUNE]` checklist live in its detail file; `[BLOCKS]` items cause a 400, truncation, or silent failure if missed and are applied as code edits, `[TUNE]` items are surfaced as recommendations. Section names kept for cross-references from other skill files: Before You Migrate; Destination Models (recommended targets); Retired Model Replacements; Deprecated Models (retiring soon); Model-ID Rename Quick Reference; Amazon Bedrock model IDs; Verify the Migration; Per-SDK Syntax Reference; Breaking Changes by Source Model; Beta Headers to Remove on 4.6; Additional Changes When Coming from 3.x / 4.0 / 4.1 -> 4.6; Prompt-Behavior Changes (Opus 4.5 / 4.6, Sonnet 4.6); Migration Checklist; Migrating to Opus 4.7; Opus 4.7 Migration Checklist; Migrating to Opus 4.8; Migrating to Claude Opus 5; Migrating to Claude Sonnet 5; Migrating to Claude Fable 5.1; Migrating to Claude Fable 5.1 from Claude Fable 5; Migrating to Claude Opus 5.5; Migrating to Claude Sonnet 5.5; Migrating to Claude Haiku 5.5.

## Verify the migration

Spot-check that the new model is actually serving. Replace `YOUR_TARGET_MODEL` with the target string and keep the assertion in sync:

```python
YOUR_TARGET_MODEL = "claude-opus-5-5"
response = client.messages.create(model=YOUR_TARGET_MODEL, max_tokens=64, messages=[...])
assert response.model.startswith(YOUR_TARGET_MODEL), response.model
```

Prefix collisions: `claude-opus-5-5` starts with `claude-opus-5` and `claude-sonnet-5-5` starts with `claude-sonnet-5`, so when the target is the shorter ID also assert `not response.model.startswith("claude-opus-5-5")` (or the Sonnet equivalent). For rate limits, pricing, or capability deltas, query the Models API: `m = client.models.retrieve(YOUR_TARGET_MODEL)`, then `m.max_input_tokens`, `m.max_tokens`, `m.capabilities["effort"]["max"]["supported"]` (see `shared/models.md`).

## Ground the migration with an eval

A spot-check confirms the new model answers, not that the app still behaves as wanted. When the user reports a behavioral regression ("it refuses things the old one handled", "tool calls dropped off", "responses got twice as long"), don't tune by feel: read `shared/evals/build-eval.md` to build a small eval capturing the regression, then `shared/evals/eval-hillclimb.md` to iterate prompt/harness against it. The eval doubles as a regression test for the next swap.

## Detail Files

Open with `muse.read` the file for the target model, plus each intermediate file on its layered path above.

- `~/workspace/custom-skills/claude-api/shared/model-migration/sdk-and-4-6.md` - Per-SDK syntax for thinking/sampling/prefill/`thinking.display` in all 7 SDKs; Sonnet 4.5->4.6 effort default; 4.6 breaking changes (adaptive thinking, prefill replacements, streaming, `output_format`); beta headers to remove; 3.x/4.0/4.1 additions; 4.5/4.6 prompt-behavior changes; the 4.6 migration checklist. Open for any pre-4.6 source or non-Python SDK.
- `~/workspace/custom-skills/claude-api/shared/model-migration/opus-4-7-4-8.md` - Opus 4.7 breaking changes (`budget_tokens`/sampling 400), effort levels incl. `xhigh`, silent defaults (thinking display, tokenizer), Task Budgets, high-res vision, Fast Mode rewrite, behavioral shifts and checklist; Opus 4.8 (no new breaking changes, mid-session system prompts, re-tuning, checklist). Open when the path passes through 4.7/4.8.
- `~/workspace/custom-skills/claude-api/shared/model-migration/opus-5.md` - Claude Opus 5: thinking on by default, disabling capped at `high` effort, thinking-disabled failure modes, `fallbacks: "default"`, mid-conversation tool changes, effort/verbosity/over-verification/scope/delegation tuning, checklist. Open on the path from Opus 4.8 or older to Opus 5.5.
- `~/workspace/custom-skills/claude-api/shared/model-migration/sonnet-5.md` - Claude Sonnet 5: adaptive-only thinking, non-default sampling 400, Bedrock forced `tool_choice`, adaptive-on and display-omitted defaults, ~30% tokenizer shift, `xhigh` effort, high-res vision, behavioral shifts, checklist. Open on the path from Sonnet 4.6 or older to Sonnet 5.5.
- `~/workspace/custom-skills/claude-api/shared/model-migration/fable-5-1.md` - Claude Fable 5.1/Mythos 5.1 from Opus-tier or Mythos Preview: always-on thinking, no prefill/scratchpad, thinking output and replay rules, tokenizer, `refusal` handling with all three fallback patterns and billing/sticky semantics, 30-day retention, behavioral shifts, checklist. Open only for an explicit Fable/Mythos 5.1 target.
- `~/workspace/custom-skills/claude-api/shared/model-migration/fable-5-1-from-fable-5.md` - Fable 5/Mythos 5/Opus 5 -> Fable 5.1/Mythos 5.1: forced `tool_choice` 400, preserved thinking (model binding and the history-editing check, three-step audit, append-only replacements, compaction shapes), per-message effort, turn-scoped system messages, `display: "updates"`, pricing/retention/rate limits, behavioral tuning, checklist. Also the canonical preserved-thinking and forced-tool-choice mechanics the Opus 5.5, Sonnet 5.5, and Haiku 5.5 files point to.
- `~/workspace/custom-skills/claude-api/shared/model-migration/opus-5-5.md` - Claude Opus 5.5 from Opus 5: thinking can't be disabled, forced `tool_choice` 400, preserved thinking specifics, computer toolset on Claude API/Google Cloud, progress updates in thinking blocks, default effort `medium`, broader classifiers, pricing/fast mode, behavioral shifts, checklist. Open for the default Opus target.
- `~/workspace/custom-skills/claude-api/shared/model-migration/sonnet-5-5.md` - Claude Sonnet 5.5 from Sonnet 5: `between_tools` replaces `disabled`, forced `tool_choice` 400, preserved thinking incl. account binding, computer toolset, fewer advisor pairings, progress updates, recalibrated effort (default `high`), five refusal categories and fallback scope, behavioral shifts, checklist. Open for the default Sonnet target.
- `~/workspace/custom-skills/claude-api/shared/model-migration/haiku-5-5.md` - Claude Haiku 5.5 from Haiku 4.5: adaptive-only thinking, thinking-on default, sampling/prefill 400s with exact accepted values, computer toolset, ~30% tokenizer shift, history-editing check, account-bound thinking, `effort` default `medium`, refusals with no server-side fallback, two pricing rate cards, behavioral shifts, checklist. Open for the default Haiku target.
