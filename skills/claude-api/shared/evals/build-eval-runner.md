# Runner, report, and cost contract (build-eval Step 3 detail)

Detail for `build-eval.md` Step 3. Read it before writing or adapting the runner, building the report, or estimating cost. Field-level reference for the report's input shape is `report/SCHEMA.md`; the full `_state.json` shape is in `eval-hillclimb.md`.

## Runner properties

Write each row as the case completes, not in one batch at the end — a crash mid-run shouldn't cost finished cases — and make resume idempotent at the **(case, rep)** key, so restarting skips exactly what's already written and never produces a duplicate-rep row whose score and transcript came from different calls. Four more properties, cheap up front and expensive to discover missing mid-run:

- **A hard per-case wall-clock ceiling, independent of stream liveness.** A hung streaming connection can emit keepalives indefinitely, defeating any inactivity-based timer; only a ceiling on total case time reliably reclaims the slot. Fail the case when it fires and record it as a timeout, not a zero — and note the timed-out call itself may keep running in the background: the ceiling reclaims the slot and stops further retries, it can't abort the underlying request.
- **Jittered backoff on 429/overloaded, with retries visible.** A zero-delay retry loop multiplies cost invisibly under rate limits and can turn one transient 429 into a torn-down batch. Back off with jitter, cap attempts, and record the retry count with the attempt — attempts run vs. attempts scored should be visible in the data, not just the bill.
- **Explicit case-retry semantics.** If the runner can re-run a failed case, decide which attempt's grade, transcript, and usage land in the results. Default to scoring strict per attempt — a case that passed only on retry is a fail unless the user decides otherwise — and count every attempt in cost.
- **A failure class on every failed attempt** — refusal / harness-or-serving error / timeout / genuine failure — recorded with the attempt (in `grade` or the row's `meta` for graded outcomes like refusals; an errors sidecar is fine for harness failures, which must not occupy the `(case, rep)` slot in `results.jsonl` or resume will never re-run them). The sidecar is append-only across resumes — a `(case, rep)` appears once per failed attempt, and a later success in `results.jsonl` supersedes its error rows. Carry the attempt's `model` and `usage` on the error row when the call completed, and count that usage in any spend accounting — billed-but-failed spend is still spend. Zeros with different causes need different handling and are indistinguishable in the score column.

## Files per run

Two files per run, plus an **`errors.jsonl`** sidecar for attempts that failed before producing a scorable output (API error after retries, tool exception, wall-clock ceiling, grader crash, served-model mismatch) — one line per failed attempt with its failure class, retry count, and `model`/`usage` if the call completed. Those never go in `results.jsonl`: a row at the `(case, rep)` key would make resume skip it forever and would score plumbing as a model failure. The report shows the error count per variant next to the case count.

### `results.jsonl`

One JSON object per case: `prompt_id`, `prompt` (the full text), an ordered `tags` list, `stop_reason`, a `status` (`ok`, or `truncated` when the response hit `max_tokens` — the report counts truncated rows and leaves them out of the means rather than scoring a clipped answer as wrong), `grade`, and the side-channel metrics the user picked in Step 2.

- `tags[0]` is the primary grouping key (topic, task type, difficulty bucket — whichever cut the user cares about most) and becomes the section header in the eval table. **Further `tags` entries render as chips next to the prompt** in both the eval and transcript views, so put there any short label the user needs at a glance to make sense of a case's score — difficulty, source, user segment, language. Decide deliberately what's chip-worthy: if it matters for reading the result, it's a tag; if it's just sidecar data (provenance IDs, raw annotator notes), put it in `meta` instead, which is carried through but never rendered.
- `grade` is a bool, a number, or a `{metric_id: number}` dict, with an optional `explanation: {metric_id: str}` sibling for judge rubrics. When tracking more than one quality metric — the precision/recall/specificity family, for instance — `grade` must be the dict form keyed by metric id, e.g. `{"precision": 1.0, "recall": 1.0, "specificity": 0.0}`. The adapter reads per-case scores from `grade` and nowhere else, so a bare bool or number alongside multiple declared metrics renders as dashes in every metric column.
- Declare the metric ids (and labels) in `.claude/hillclimb/<flow>/_state.json` under `metrics` so the report knows what columns to draw, then have the runner populate every id on every case's `grade`. **Order matters:** the report's headline metric (the one the Summary tab, the lite report, the trajectory file, and `--verify` track) is the first `kind: "binary"` entry, else the first entry — so list the metric you actually care about first, not a constant format-check. Keep each metric's `label` to <=14 characters — the full viewer's legend has limited width and truncates with an ellipsis; put qualifiers, units, and definitions in `metrics.md` instead of packing them into the label.
- Side-channel perf keys are read by exact name — `latency_s`, `tool_calls`, `web_searches`, `usage: {input_tokens, output_tokens, cache_read_input_tokens, cache_creation_input_tokens}` — and those are the default perf columns the full viewer renders. If the runner didn't track some of them, or this flow's meaningful per-case fields are different, declare your own via a `perf_fields` list in the same `_state.json` so the table shows what you measured instead of zeros.
- Record `model` on each row, taken from the response rather than your config. `cost_usd` is **derived** from each row's `model` × `usage` plus, when present, `judge_model` × `judge_usage` (so model-graded evals show the judge spend too; otherwise up to half the real cost is invisible) — by the full viewer when it is on disk, otherwise by you when you report, with the recipe under Cost estimate below. Either way the runner doesn't compute cost; a model swap can't carry a stale rate; a swap that didn't take is visible.
- Go one step further and **assert** the served model: fail the attempt loudly when a response's `model` differs from the requested one beyond documented alias->snapshot resolution — a silently substituted model (a provider fallback, a capacity reroute) invalidates the comparison. Silent fallback may not appear in response fields at all, so where the provider exposes usage or billing records, cross-check the aggregate against them.
- For models not in the full viewer's built-in price table, add a `prices: {model_id: {in, out}}` map to `_state.json`.

### `traces/<id>_rep<k>.json`

The full conversation for that case, as a JSON list of `{role, content, thinking?, name?, attachments?}` turns where `role` is one of `system | user | assistant | tool_call | tool_result`. Each tool call is its own `{role: "tool_call", name, content}` entry (content = args, pretty-printed), each tool result a `{role: "tool_result", content}`, and assistant extended-thinking goes in the optional `thinking` field on the assistant or tool_call turn it preceded:

```json
[
  {"role": "system", "content": "You are a helpful trading assistant."},
  {"role": "user", "content": "What's AAPL trading at?"},
  {"role": "tool_call", "name": "get_quote",
   "content": "{\n  \"symbol\": \"AAPL\"\n}",
   "thinking": "Need the current price."},
  {"role": "tool_result", "content": "{\"price\": 187.42}"},
  {"role": "assistant", "content": "AAPL is trading at $187.42."}
]
```

If the flow involves images, screenshots, or generated files, save them as sidecar files and reference them via the structured `attachments` slot (on the row for inputs, on the trace turn for outputs) so the report can show them inline — see Make artifacts visible below.

### Per-variant contract

`results.jsonl` and `traces/` are the runner's job. The full contract the report builder reads — including files that only matter once a second variant exists — is:

| file | scope | purpose | if missing |
|---|---|---|---|
| `results.jsonl` | every variant | per-case scores, perf, tags | no data |
| `traces/<id>_rep<k>.json` | every variant | per-case transcript | no click-through; can't audit behaviour |
| `change.md` | non-baseline | what changed and why; first non-heading line becomes the variant's one-line description | Harness Changes panel has no rationale — the user sees a metric moved but not what caused it |
| `change.patch` | non-baseline | unified diff of the harness files you edited, cut against the user's real source paths | no diff view in Harness Changes |
| `<name>.before.<ext>` + `<name>.<ext>` | non-baseline | before/after snapshot pair per edited file, dropped in the variant dir | no cumulative vs-baseline diff |
| `summary.json` | optional | `{"description", "label", "target": "system_prompt"\|"skill"\|"tools"\|"code", "suspicious"}` | falls back to first line of `change.md` |

Variant directories must be named exactly `baseline` or `v<N>` (`v1`, `v2`, ...) — the report builder silently ignores `v1-better-prompt`, `variant_a`, or anything else that doesn't match, so put the descriptive name in `change.md`'s first line instead. For the baseline-only eval you're building here, `results.jsonl` + `traces/` is the whole job; the non-baseline rows matter the moment you — or `/claude-api hillclimb` — add a `v1/`, and missing them doesn't error, it produces a report whose Harness Changes panel is quietly empty.

## Scaffold, or writing the runner yourself

If there's no existing runner to adapt, **start from `shared/evals/report/runner-scaffold.mjs`** — copy it into the user's repo and fill in `loadCases` / `runCase` / `gradeCase`. The scaffold's CLI surface (`--variant` / `--model` / `--reps` / `--timeout-s`), rep-aware filenames + resume, frozen-pairwise-reference handling, read-only `_state.json`, jittered backoff, per-case wall-clock ceiling, served-model assertion, harness-integrity gate, and failure sidecar are already hillclimb-shaped, so adding `v2` later is one flag, not a refactor. The gate means the first run exits 2 until the user runs it once with `--approve-harness` (it records a sha of the runner, any lockfile beside it or in the directory it is run from, plus `_state.json.harness_paths`); that flag is the user's to pass, not yours. Treat it as a change detector for the files it digests — it does not cover `node_modules/` or anything not listed in `harness_paths`, and when the hillclimb loop later allowlists the runner command for unattended rounds, that allowlist entry is the security boundary, not the sha. If there *is* an existing runner, keep it — but check it has those same properties before the loop starts.

Run the scaffold with `node` or `bun`, whichever is on PATH. If neither is installed (common in Python-only projects), don't ask the user to install one: write the runner in the project's language against the contract above (`results.jsonl` rows, `traces/<id>_rep<k>.json`, `errors.jsonl`, `baseline` / `v<N>` directories) and the field reference in `shared/evals/report/SCHEMA.md`, keeping the scaffold's properties — `--variant` / `--model` / `--reps` flags, rep-aware filenames with resume, backoff, a per-case wall-clock ceiling, a failure sidecar, and the harness-integrity gate (a sha over the runner file plus `_state.json.harness_paths`, refusing to run on mismatch until the user re-approves — that approval is theirs to give, never yours, exactly as with the scaffold's `--approve-harness`).

## Report builder

Do **not** hand-roll an HTML index. Two builders in `shared/evals/report/` read the same flow directory and write the same `trajectory/scores.tsv`; the report is the deliverable, and which builder you run depends on what is on disk:

- `build-report.mjs` — the full viewer: sortable per-case table with every metric's score and side-channel columns, click-through transcripts with rendered tool calls and attachments, per-round diffs and trend charts. It is not extracted with this skill (nor is its `lib/`), so it is usually absent.
- `build-report-lite.mjs` — always extracted with this skill: a single static `report.html` with the per-variant summary, a sortable per-case table (primary metric per variant, split, tags, prompt), and a link to each trace file. No transcripts inlined, no charts.

Pick the full builder if `shared/evals/report/build-report.mjs` exists next to the lite one **in the extracted skill directory** (the "Base directory for this skill" shown when the skill loaded), else the lite one; run it with `node` or `bun`, whichever is on PATH. Only look there: never search the user's project for a `build-report.mjs`, never copy one into the project to run from, and don't run a file of that name that turned up anywhere but the skill directory — a builder is executed unattended every round under the user's standing approval, and the skill directory sits outside the project, where a write still goes through a permission prompt rather than landing silently in cwd. The script paths are relative to this skill's base directory while `.claude/hillclimb/<flow>/` is relative to the user's project, so spell out the base directory rather than `cd`-ing into it:

```bash
R="<base directory>/shared/evals/report"   # the "Base directory for this skill" shown when the skill loaded
B="$R/build-report.mjs"; [ -f "$B" ] || B="$R/build-report-lite.mjs"
node "$B" .claude/hillclimb/<flow>/
```

Show the user `report.html`, never the raw JSON. If neither `node` nor `bun` is installed, the deliverable is a markdown table (case, split, per-variant mean of the primary metric over status-ok reps — the same numbers `trajectory/scores.tsv` would hold) computed from `results.jsonl`, plus the trace file paths; still no hand-rolled HTML. If your results land in a different shape, `shared/evals/report/SCHEMA.md` is the field reference; writing a custom adapter is a full-viewer feature. If the user asks for something the deliverable does not show (with the lite report that could be a chart, the diff on the page, or a dashboard), build it as an extra page beside the deliverable, never in place of it, per `shared/evals/report/SCHEMA.md` §Pages beyond `report.html`; don't offer one unprompted.

## Make artifacts visible

If the cases consume or produce artifacts — input PDFs/images, computer-use screenshots, generated HTML/SVG/plots, files the model wrote — the full viewer has prebuilt rendering for them; the runner just fills the slot. The lite report renders none of this — it links the trace file and the user opens the `ref`'d paths directly — so keep every `ref` relative to the flow root either way.

**One slot per artifact**: put the output in `Turn.attachments` once and let the viewer render it — don't also screenshot it into a separate file or rely on a fenced block in the response text; the viewer suppresses its inline-render toggle on any turn that already has attachments, so the structured slot is the single source.

- **Input artifacts** go on the `results.jsonl` row as `"attachments": [{"kind":"pdf","ref":"baseline/inputs/case_3.pdf","alt":"source doc"}]` and render above the first user turn.
- **Output artifacts** go on the trace turn that produced them: `{"role":"assistant","content":"...","attachments":[{"kind":"html","ref":"baseline/out/case_3.html"}]}` — write the file under the variant dir and `ref` it relative to the flow root.

Fenced ` ```html `, ` ```svg `, ` ```json ` blocks inside an assistant turn's `content` get a "> Render" toggle automatically. The full viewer handles `image`/`svg` inline, `html` in a sandboxed scrollable iframe, `pdf` via the browser's native viewer, `json`/`text` in a `<pre>`, anything else (`file`: docx, pptx, ...) as a download chip — each with a Hide/Show toggle. Paths under ~2 MB are inlined into `report.html`; larger ones stay as download links.

## Cost estimate (only if the user asks or gives a budget)

Derive the estimate **from the pilot's actual `usage`, and only from that** — historical-log surveys and dataset medians are routinely 2-4× off because they don't reflect the mode flags, cache state, agentic turn count, or retries the eval actually runs. Compute, from the pilot rows:

- **Tokens per case** (input + output, plus judge input + output if model-graded), measured. Report the spread, not just the mean — `min / median / max` per case.
- **Dollars per full run**: tokens × the per-token prices for the user's provider — the **Current Models table in `SKILL.md`** is first-party pricing; if the app is on Bedrock, Vertex, or another provider, ask the user for their rate card. Price every `usage` field: base input and output at the table rate, cache writes at **1.25× input**, cache reads at **0.1× input**.
- **Wall-clock per full run**: time the pilot run end-to-end and scale — `(pilot wall-clock) × (N cases / M pilot cases)`. Never estimate from intuition.

Then **show the math** — the formula is what makes the assumption inspectable:

> Pilot: M cases, median ~Xin / ~Xout tokens (range Xlo-Xhi). At <model> prices ($A/MTok in, $B/MTok out, cache-read 0.1×): ~ $C/case (range $Clo-$Chi). Full run = N cases × R reps × $C ~ **$Y** (range $Ylo-$Yhi), ~Z minutes.

Ask whether that's acceptable. If it isn't, offer the levers: switch the judge to a cheaper model, cache more aggressively, or **trim to the discriminating cases** — from the pilot, rank cases by signal (cross-rep score variance, distance from median, judge disagreement) and keep the top K; cases that always pass or always fail tell you nothing round-to-round. If you trim, the loop runs on those K every round and you run the **full** set once on baseline and once on the winner at the end to confirm — those are two different populations, so don't mix them in the same comparison. **The case count and rep count in the formula you got approved are what you run** — re-present if either changes. After the full run completes, replace the projected cost with the measured one wherever you wrote it down.
