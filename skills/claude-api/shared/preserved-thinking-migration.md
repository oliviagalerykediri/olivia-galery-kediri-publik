# Preserved Thinking - Keeping Earlier Reasoning Valid Across a Conversation

> **If you arrived via `/claude-api preserved-thinking-migration` (or opened this file directly):** this is the right file. Execute the steps in order rather than summarizing the guide back to the user - presenting the break profile, ranked causes, and each fix's measured result IS the execution. Start with Step 0 and finish with Step 4's two deliverables: the break profile and the changes. Open detail files when a step sends you there.

Preserved thinking is measured in **conversations that keep their reasoning, not requests that pass**: one edit invalidates every later thinking block, and the same stale block refails on every replay, so per-request counts overstate damage; per conversation (broke? which turn?) shows whether a fix worked.

**What the check is.** On preserved-thinking models (Claude Fable 5.1, Opus 5.5, Sonnet 5.5, Haiku 5.5 today; the Preserved thinking page lists models/enforced accounts and says go append-only regardless of account age), each `thinking` block's `signature` records its conversation - top-level `system`, the `tools` set, every prior message - and its model. Replay must match that record; a separate model check decides if the current model can read the block (`causes.md`). Rewriting earlier turns - truncation, client compaction, re-rendered system prompt, growing tool list, injected-then-stripped reminder, trimmed results, media caps, lossy round trips - loses reasoning after the edit (`drop_block`) or fails the request (`error`). Comparison is *as sent*, before server-side edits, so server-side compaction/context editing never count.

Published explanation: `shared/model-migration.md` -> Migrating to Claude Fable 5.1 from Claude Fable 5 -> **Breaking change 3** (read first if the check is new). This is its executable form for an existing harness: scan, measure, fix, re-measure - a sibling of `cost-optimize`, not a prerequisite (an edit invalidating thinking also restarts the prompt cache there; the disciplines are nearly one). With an eval, Step 3 is a hill-climb on drop count via `hillclimb`.

**Scripts.** Steps 1-2 use two dependency-free Python 3 scripts, neither needing credentials except the probe's live modes and neither printing them (paths relative to this skill's base, run from the user's project): `shared/preserved-thinking-migration/prefix_diff.py` (pair-diff compared parts, API-vocabulary verdicts; `--scan` greps for culprits) and `shared/preserved-thinking-migration/drop_block_probe.py` (replay captures with controls on; `--self-test` is Step 0.5). **Verify both exist before Step 1** - neither script is in this copy of the skill. Absent script: say so in the report, do its job by hand from the detail files, never report a run that did not happen.

## Severity tiers - one-off vs. recurring

**Tiers 0-2 are one-time fixes; tiers 3-4 keep costing** per conversation reached, so measure those before deciding. Tier is a property of the cause: rank by tier when planning, then reasoning lost within a tier (Step 3).

| Tier | Meaning | Causes | What to do |
|---|---|---|---|
| 0 | Fine - not an edit | `cache_control` markers; reordering `tools`; server-side compaction/context editing; a retry; regenerate, rewind, restored checkpoint or branch; latest turn edited and resubmitted; a model switch (separate check, not a prefix edit) | Nothing; keep out of the report |
| 1 | Accidental | System prompt re-rendered with per-request content (date, counter, live state); SDK/domain-model round-trip drift | Remove the edit |
| 2 | Fixable | Tool set changed mid-conversation; same-name tool description/schema rebuilt; per-turn reminder injected then stripped; tail state re-rendered every turn | Append-only recipe (Step 3): `tool_addition`/`tool_removal` with the entry left in `tools`; same-name change only under `inline-tools-2026-09-15` (Claude API), else keep first-sent bytes or a new name; append tail state as new turns |
| 3 | Recurring | Tail-kept compaction; background compaction swapped in later; rolling truncation; pinned document rewritten every turn | Measure and decide. Without `compact-2026-09-04` no append-only client form exists: `drop_block` from the swap onward, or strip kept turns' thinking; simple synchronous compaction is the recommended shape. With the beta these become append-only |
| 4 | Stop | Prefix surgery - snipping, redacting, pruning old tool results, removing content after a cache breakpoint; a missing predecessor; an unrecorded strip-and-retry | No workaround; stop doing it |

## Step 0: Establish scope, quality bar, and baseline

**Does your harness change earlier turns, the system prompt, or the tool list? If not, stop** - saying so is the finding.

A mismatched replayed block defaults to a **400 error**. `drop_block` is opt-in and not a fix: it trades a visible failure for silent loss of that reasoning, and dropped blocks, though unbilled, can raise token usage when Claude thinks again to re-create them (`causes.md`, "Failure modes to avoid").

**Establish three things** (request/repo where they answer, user where they don't - capture, slice, and live replays need user approval; only the user knows which edits are deliberate). State them atop the report (baseline may read "pending Step 2").

1. **Scope.** Official Claude product/SDK managing history (Claude Code, claude.ai, Managed Agents, Agent SDK): nothing to migrate, stop. Else named files, or everywhere `system`/`tools`/`messages` are built and every path touching them between requests - builder, compaction/truncation, injection, media, persistence/resume, restart/deploy, plugin/MCP, sub-agents, model switching. Profile, fixes, validation run per traffic class (interactive vs background). Establish **platform** (Claude API, Claude Platform on AWS, Amazon Bedrock, Google Cloud Vertex AI, Microsoft Foundry) and **model**; beta names match on Bedrock/Google where available, other platforms need their docs + `shared/platform-availability.md`. **Enforcement** (page as read 2026-09-29): Fable 5.1/Opus 5.5/Sonnet 5.5 enforce by default for accounts created on/after August 31, 2026, 00:00 UTC, Claude API and cloud alike; setting `prefix_mismatch_behavior` opts in at any age; go append-only either way. Confirmation probes and old-model shapes Fable 5.1 rejects pre-check: `measurement.md`.
2. **Quality bar.** Find the eval/test suite/outcome checks. Fixes are behavior-preserving by construction except two - replacing a compaction scheme, and dropping thinking at a boundary - which need the eval. No eval: say so prominently, don't stop; the drop count is itself a measurement, edit-removing fixes are safe to propose, and Step 3's minimal eval recipe covers the two that aren't.
3. **Baseline.** From Step 2's probe on one test slice, before any fix: share of conversations with at least one prefix break, and each one's first-break turn. Record the existing eval score too (Arm 1) if there is one.

## Step 0.5: Prove the mechanism is wired

Confirm the API reports a deliberately broken conversation first. Self-test: mint a block, replay honestly (expect `input_transformations: []`), replay with the first user message edited (expect one `thinking_dropped`, `prefix_binding_mismatch`, Claude API header `pattern=first_message_rewritten`):

```text
python3 shared/preserved-thinking-migration/drop_block_probe.py --self-test --model <the target model id> --yes
python3 shared/preserved-thinking-migration/drop_block_probe.py --self-test --model <the target model id> --yes --mode error   # expect the 400 instead
```

Three short billed requests - state cost, get approval first, as for every model run. Edited replay, no drop (`NOT WIRED`, exit 1): stop - check not running (wrong model/platform, missing header, misspelled field, gateway stripping header/field; run through the production path); later numbers would be meaningless. Honest replay dropping: stop too - something in the path already edits history; that is finding one. Record both responses. Auth/platform limits: `measurement.md`.

## Step 1: Find the edits

Evidence order: API diagnosis (Step 2), body diff, code - diff/code first, before replay spend. Full procedure: **`shared/preserved-thinking-migration/capture-and-scan.md`**.

- **Capture exact request bodies**, every request in send order, thinking/signatures verbatim - including compaction-length, mid-session tool-connect, and resume/restart conversations where they exist. At the HTTP layer after any gateway/router, not from app objects (that hides the re-serialization being hunted). One `.jsonl` per conversation; 10-30 double as Step 2's slice. Captures cannot be redacted without breaking measurement: outside the repo, never committed, no credentials, deleted when done. No capture yet? Adding it is the first diff.
- **Diff consecutive pairs** (`prefix_diff.py captures/conversation-0001.jsonl`): `MATCH`, or `MISMATCH` with an API-vocabulary verdict (`kind`/`pattern`/`changed_validated`) and an attribution line naming site and first changed character. `replayed thinking blocks: N` with N=0 proves nothing. A `CHAIN-BREAK` line is a break, not a warning: kept blocks must be a contiguous window of the original (front/back/both drops fine); a middle removal or reorder fails the block after the gap. The script's `pattern` is a guess; Step 2's API header is the authority.
- **Read the code** (`prefix_diff.py --scan path/to/repo`): regex leads, not findings - confirm each by pair diff or API response; no leads is not proof of compliance. The `capture-and-scan.md` § 1.3 hand checklist (prompt assembly, tool declaration, history, injection, modes, tools named in the prompt, persistence/resume, thinking handling, sessions) is mandatory.
- **Name each edit**: pattern, code site, traffic class, **deliberate** (compaction the product relies on, user reset) vs **accidental** (unneeded timestamp, plugin landing on request 2). Accidental: removed in Step 3. Deliberate: append-only form, or measured and decided where none exists. Read `causes.md` now (Step 1.4 at the latest, not before) - its cause table is the lookup, its keep list gates the report.

## Step 2: Measure with `drop_block` on a test slice

The API response is ground truth; the diff can miss and over-flag. Full procedure: **`shared/preserved-thinking-migration/measurement.md`**.

Every slice request carries the beta header and sets the behavior **explicitly** - that turns the check on for unenforced organizations and adds the report to the response:

```http
POST /v1/messages
anthropic-beta: thinking-binding-controls-2026-08-01

{"model": "<the target model>", "max_tokens": 4096,
 "thinking": {"type": "adaptive", "block_binding": {"prefix_mismatch_behavior": "drop_block"}},
 "system": ..., "tools": [...],
 "messages": [ ...the full history with thinking blocks replayed verbatim... ]}
```

- **Detect from the request diff**; surfaces confirm, in reliability order: `input_transformations` (the contract; `reason` separates `prefix_binding_mismatch` - the metric - from `model_`/`organization_binding_mismatch`), the unpublished diagnosis header if present (hints only; absence is not "no break"), the `error`-mode 400. Header without the field records `thinking_mismatch_allowed` without enforcing (zero-risk production pass); never copy the field into production before Step 3's fixes land - it lifts the exemption on every request carrying it.
- **Cheapest first pass**: `/v1/messages/count_tokens` - same check, free, no sampling; replay in `error` mode first. No `input_transformations`: "broken, and where", not "how many".
- **Run the slice** via the probe (`--dry-run`, count-tokens, then `drop_block`; `measurement.md` § 2.3). Nothing sends without `--yes`. Estimate cost (requests × input at fetched rates), approval once for the whole budget, same-organization key only (another org gets no diagnosis). Never strip tools from the capture - the set is compared; the probe sets `tool_choice: none`, caps `max_tokens`.
- **Count new dropped blocks per conversation**, not entries per request - one edit at turn 3 of ten shows entries on eight responses but is one break. Key blocks by `signature` (`redacted_thinking` by `data`), not path; paths shift under truncation/compaction. Per-conversation `first_break_turn`/`distinct_dropped_blocks`/patterns give the baseline. Count `model_binding_mismatch` apart: expected on model switch, unbilled, not a harness bug, but reasoning lost and reported.
- **Suspect the slice first.** Zero replayed thinking = perfect score proving nothing; check that count every run. Capture on the target model; adaptive thinking may emit no block on short turns. Little production thinking is an exposure finding, not a pass; zero drops counts only when most turns replay thinking.
- **With an eval**, run the three arms (`measurement.md` § 2.4): current unenforced; `drop_block` in the eval runner only; fixed with `drop_block` - scores, tokens, drops per traffic class. Read `measurement.md` § 2.5 caveats (compaction/tool-change shapes without their betas, partner clouds, Batches, unenforced orgs) before deciding a Tier 3 cause.

## Step 3: Fix one cause per diff, re-measure, keep or revert

Order by **turns of reasoning lost** (sum `distinct_dropped_blocks` by first-break pattern): every conversation at turn 2 beats a tenth at turn 30.

**Several causes on one request** (the usual case): the unit of work is the *attribution line*, not the pattern - the API reports only the earliest edit (kind `multiple`). Rank the first-break pair's diff lines, fix each as its own diff, and judge each by that line disappearing from the pair diff. Probe end-to-end only once the pair is clean: the drop count cannot move while any line remains, so a flat probe after one correct fix is not grounds to revert it.

Diffs are **proposed by default** (line cleared + proving measurement) and **applied only when the user asks**; then pair diff, probe vs previous kept state, Arm 3 if behavior-affecting with an eval. MATCH: keep. No change: miss (extend slice, not claim) or wrong diagnosis. Clears line, moves eval: revert, record. The slice is the unit, never one conversation.

Accidental edits are removed; deliberate ones get their append-only form - full recipes in **`shared/preserved-thinking-migration/fixes.md`**, mapped by pattern in `causes.md`. One principle: **the transcript is the source of truth; everything learned later is added at the tail, never written into the head.**

- **Freeze the rendered prompt** - store its bytes at conversation start, replay across restarts/deploys/template updates; per-session facts announced once, then as appended deltas (mid-conversation `role: "system"` carries system authority, invalidates nothing).
- **Declare tools at the start; never edit an entry** - late tools append `defer_loading: true` + `tool_addition`; withdrawal is `tool_removal`, definition left in place; description/schema text frozen per conversation. With tool search present, keep a tool out of `tools` until available.
- **Reminders stay in history** - turn-scoped `clear_at` system message or appended text block; earlier copies byte-for-byte (cleared: renders nothing, no tokens, still in the checked record).
- **Size before sending, never after** - tool results/documents/images sized at ingestion; later trimming only via server-side context editing/compaction (image options ranked in `fixes.md`).
- **Echo wire bytes** - persist `messages` as sent, assistant content as received, `tool_use.input` included; never rebuild from a domain model.
- **Compact in a honoured shape** - server-side compaction/context editing preferred; client-side simple compaction (summary + new turn, nothing older replayed); verbatim tail = deterministic thinking strip paid every compaction; never mid-tool-round.
- **Newer betas** - `compact-2026-09-04` (not Bedrock) for background/keep-tail compaction, `inline-tools-2026-09-15` (Claude API) for learned/same-name/re-listing tools; recipes in `causes.md`, check platform availability, measure as one more scheme.
- **Thinking removal is a contiguous run only** - front/back/both, never middle or reorder; forced strip-and-retry strips from the rejected block onward and persists; removed stays out.
- **Keep conversations apart** - a foreign block (`kind=unrelated`/`pattern=foreign_prefix`) is a session-keying bug; reasoning crosses conversations only via an unchanged branch to the fork, or a summary.
- **No append-only form** - the diff is the decision: Arm 2 cost, explicit production `"error"` vs `"drop_block"`, logging either way, recorded as *measured and decided* with setting and cost.
- **Minimal eval** (behavior-affecting fixes, none exists): 20-30 frozen real conversations, cheapest judgment, pass rate beside break share, three arms one budget.
- **Production setting is its own, last diff** - explicit under the header (defaults differ by surface/account age), user's explicit approval, only after zero new drops for fixed causes, never `"error"` in production while an unfixed cause remains (`"error"` belongs in CI, one multi-turn capture per class); alert on the first `prefix_binding_mismatch` per conversation, not the count.

Before the report, check `causes.md` failure modes.

## Step 4: Deliverables

1. **Break profile and plan**: Step 0 assumptions (scope, traffic classes, platform/model, enforcement, quality bar), Step 2 baseline (break share, first-break distribution, replayed-thinking coverage), causes with pattern, code site, deliberate-or-not, and reasoning cost, ranked by reasoning lost; no-form causes as *measured and decided* with the setting chosen.
2. **Changes**: one diff per cause in proposed order, tagged *applied and measured* (break share/first-break before-after; Arm 3 where applicable), *proposed* (expected effect), or *needs an eval*; plus the production setting as its own last explicitly approved diff, the CI replay, and the alert. "No changes recommended" - thinking replayed on most turns, nothing dropped - is a successful outcome; say it plainly.

**Report skeleton** (order and columns fixed, rest flexible): Scope / traffic classes / platform and model / enforcement status / quality bar · Baseline (break share, first-break median and range, slice coverage) · Causes found, captioned "ranked by reasoning lost", columns `Pattern | Site (file:line) | Traffic class | Deliberate? | Conversations affected | First-break turn | Reasoning lost (turns)` · Changes, numbered, tagged, before/after break share · Causes measured and decided (what was measured, cost of keeping, setting) · Reasoning lost by routing (`model_binding_mismatch`, turns, recommended routing decision) · Production setting, CI replay, alert · Next step / approvals needed.

Platform pages win. Live references end `measurement.md`; chiefly https://platform.claude.com/docs/en/build-with-claude/preserved-thinking

## Detail Files

- `~/workspace/custom-skills/claude-api/shared/preserved-thinking-migration/capture-and-scan.md` - Step 1 in full: capture/handling, pair-diff verdicts/ignores, `--scan`, hand checklist. Open with `muse.read` at Step 1.
- `~/workspace/custom-skills/claude-api/shared/preserved-thinking-migration/measurement.md` - Steps 0.5/2 in full: auth/platform limits, enforcement probes, request/response surfaces, probe commands/logging, counting, slice validity, three arms, caveats, source URLs. Open with `muse.read` before any live replay.
- `~/workspace/custom-skills/claude-api/shared/preserved-thinking-migration/fixes.md` - Step 3 in full: complete recipe per cause, measured-and-decided, minimal eval, production-setting diff. Open with `muse.read` when writing a fix diff.
- `~/workspace/custom-skills/claude-api/shared/preserved-thinking-migration/causes.md` - model-switch rules, cause table, keep list, newer-beta forms, failure modes. Open with `muse.read` by Step 1.4, and before the report.
