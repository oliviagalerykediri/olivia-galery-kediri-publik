# Hill-Climb State, Artifacts, and Report — Detail

Detail for `eval-hillclimb.md` Step 3 (state layout) and Step 4 (record/report). Read it before creating the flow directory, writing `_state.json` / `results.jsonl` / `summary.json` / traces, making artifacts visible, or regenerating `report.html`.

## Directory layout

If the user already has a results directory and layout from a prior eval, keep theirs — what matters is that each run produces the per-case data from Step 0 (full transcript, `model`, `usage`, grade dict, all from the same model call). The layout below is the default when starting fresh: `.claude/hillclimb/<flow-name>/` is a reasonable default, but put it wherever fits their repo. **The report generator reads this tree directly**, so the file names and field names below are an exact contract, not a suggestion:

```
.claude/hillclimb/<flow>/
  _state.json            # loop state + report config - shape below
  metrics.md             # free-text rubric (markdown) - what each metric means; the full viewer renders it
  narrative.md           # model-authored running exec summary - rewritten after every round; final version in Step 5
  trajectory/
    scores.tsv           # derived by the report builder (full or lite): per-case mean of the primary metric, one column per round
  baseline/
    results.jsonl        # one JSON object per (case, rep) - shape below
    summary.json         # per-variant header - shape below
    traces/
      <id>_rep<k>.json   # full transcript, one file per rep, every case (the analyzer is handed only the train ones - Step 4)
  v1/
    change.md            # what changed this round and why (from the analyzer)
    change.patch         # the actual diff applied to the codebase
    results.jsonl  summary.json  traces/<id>_rep<k>.json
  v2/
    ...
```

Keeping traces per-round with one file per rep means that by round 3 the analyzer can diff `baseline/traces/case_17_rep0.json` against `v2/traces/case_17_rep0.json` and see exactly what behavior changed. `trajectory/scores.tsv` is the at-a-glance cross-round view: one row per case, one column per round, cell = that case's mean primary-metric score — derived by the report builder (full or lite, identically) from the `results.jsonl` files, so the runner doesn't write it and it can't drift.

## `_state.json`

Everything here is optional except the split ids; `metrics` and `perf_fields` let you override what the report infers from the data. `best.round` is 0-indexed (0 = baseline). If the eval has multiple metrics, **the first `binary`-kind metric (else `metrics[0]`) is the report's headline** — order the list accordingly. `goal` records the Step 1 answer — the metric or perf field the loop is optimizing, its direction, and the metrics it must hold — so `best` is picked against the goal, not blindly against the headline:

```json
{ "current_round": 2, "reps": 2,
  "goal": {"target": "pass", "direction": "higher", "hold": ["cost_usd"]},
  "approve_each_round": false,
  "best": {"round": 1, "test_score": 0.70},
  "train_ids": ["case_01", "..."], "test_ids": ["..."],
  "harness_paths": ["eval/run-eval.mjs", "eval/grade.mjs"],
  "harness_sha": "...written by the runner on --approve-harness; never edit by hand...",
  "metrics": [
    {"id": "pass",      "kind": "binary", "label": "Pass"},
    {"id": "quality",   "kind": "judge"},
    {"id": "verbosity", "kind": "float",  "better": "lower"}
  ],
  "perf_fields": [
    {"id": "cost_usd",  "label": "Cost",    "unit": "$"},
    {"id": "latency_s", "label": "Latency", "unit": "s"}
  ],
  "prices": { "my-custom-model": {"in": 2.0, "out": 8.0} } }
```

## `results.jsonl`

One line per case per rep, **appended as each case completes** so a crash doesn't lose finished work. `grade` can be a bool, a number, or a `{metric_id: number}` dict; `explanation` is an optional `{metric_id: "judge reasoning"}` sibling for judge-kind metrics. Put the full prompt text in `prompt` (the report shows it). `tags` is ordered — `tags[0]` is the primary grouping key. Record `model` from the response, not from config — `cost_usd` is derived from each row's `model` × `usage` (plus `judge_model` × `judge_usage` when present), so a model swap can't carry a stale rate and the runner doesn't compute cost at all. The full viewer does that derivation when it is on disk; otherwise compute `cost_usd` per row yourself when you report, with the recipe in `build-eval.md` § Before the first paid call (the "If the user asks what this will cost" bullets: Current Models prices in `SKILL.md`; cache writes at 1.25× input, cache reads at 0.1× input) — that is where the status table's `$/run` and `spend` come from. The adapter is forgiving on input: `prompt_id` may also be spelled `id` or `case_id`, and if `_state.json` omits `metrics` they're inferred from the union of grade keys. Perf keys are read by exact name:

```json
{ "prompt_id": "case_17", "rep": 0, "prompt": "...full prompt text...",
  "tags": ["topic-a", "hard"],
  "grade": {"pass": 1, "quality": 7.2, "verbosity": 3.0},
  "explanation": {"quality": "Cites two sources; balanced."},
  "model": "claude-opus-5-5",
  "latency_s": 12.4,
  "tool_calls": 2, "web_searches": 1,
  "usage": {"input_tokens": 1200, "output_tokens": 480} }
```

Two more optional per-row keys the report understands: `attachments` (a list of `{kind: "image"|"file"|"url", ref, alt?}` shown alongside the prompt) and `meta` (an arbitrary dict surfaced in the transcript header).

## `summary.json`

Per-variant header for the report, not aggregate stats (the report recomputes those from `results.jsonl`). All optional; `target` is one of `"system_prompt" | "skill" | "tools" | "code"`:

```json
{ "description": "Enable web_search tool",
  "target": "system_prompt",
  "suspicious": "val lift not replicated on a second seed" }
```

## Traces

`traces/<id>_rep<k>.json` — the verbatim conversation as a JSON list of `{role, content, thinking?, name?}` turns where `role` is `system | user | assistant | tool_call | tool_result`.

Don't embed raw base64 or binary blobs in trace text — they bloat the file and render as noise. Write each image or binary payload to a sidecar file and put a markdown reference at the point in the turn where it appeared — `![](<path from flow root>)` for an image, a link for anything else — so the report shows a thumbnail and the analyzer can still open the real file. Only fall back to a bare placeholder like `<[binary: 12kB]>` when the payload genuinely isn't worth keeping.

## Making artifacts visible

If the flow consumes or produces visual or structured artifacts — input images or PDFs, computer-use screenshots, generated HTML/SVG/plots, files the model wrote — a human reviewing a case must be able to see them, not just a filename: rendered in the Transcripts tab with the full viewer, opened from the referenced path otherwise. The full viewer has prebuilt slots; the runner just fills them:

- **Input artifacts** — on the `results.jsonl` row: `"attachments": [{"kind":"pdf","ref":"baseline/inputs/case_3.pdf","alt":"source doc"}]`. Renders above the first user turn.
- **Output artifacts** — on the trace turn that produced them: `{"role":"assistant","content":"...","attachments":[{"kind":"html","ref":"v2/out/case_3.html"}]}`. Renders below that turn. Write the artifact to disk under the variant dir and `ref` it relative to the flow root.
- **Rich content in response text** — fenced ` ```html `, ` ```svg `, ` ```json ` blocks in an assistant turn's `content` get a "> Render" toggle automatically; nothing extra to write.

The full viewer renders `image`/`svg` inline, `html` in a sandboxed scrollable iframe, `pdf` in the browser's native viewer, `json`/`text` in a `<pre>` — each with a Hide/Show toggle. Anything else (`file`: docx, pptx, ...) shows as a download chip. Paths under ~2 MB are inlined into `report.html`; larger ones stay as download links so the report doesn't balloon. **One slot per artifact**: when a turn has `attachments`, the viewer suppresses its inline-render toggle for fenced blocks in that turn's text — put the output in `attachments` once and the response text stays plain source. The lite report renders none of this — it links each trace file, and the analyzer and the user open the `ref`'d files directly — so keep every `ref` relative to the flow root either way. If a flow needs something the prebuilt viewer doesn't cover, edit `report/frontend/atoms.jsx` (`ArtifactView`) and rebuild via `frontend/scripts/build.sh` (the frontend sources are not extracted with this skill).

## Status table and `narrative.md`

After every round, write the status table at the top of `narrative.md` and keep it current — it is the per-round record, on disk even when the run is headless — then report in chat a one-line headline ("v3 test 0.71 -> 0.74, change: <one line>"). With the full viewer, follow the headline with a pointer to `report.html#tab=summary` instead of the table — the Summary tab is exactly this table, sortable and with the diff drawer one click away. With the lite report, which shows only the primary metric, paste the markdown table under the headline, since it is what carries the guardrail, perf, `$/run` and `spend` columns. `$/run` and `spend` come from `cost_usd` (derived by the full viewer when it is on disk, otherwise computed by you from each row's `model` × `usage`). If tracking spend against a budget, cumulative spend is `sum(cost_usd)` over every `vN/results.jsonl`, plus the billed `usage` recorded on failed attempts in each variant's `errors.jsonl` sidecar (failed spend is still spend) — never a maintained counter. The row layout:

> | round | change (one line)    | test  | train | s/turn | out toks      | tool calls   | $/run          | spend  |
> |-------|----------------------|-------|-------|--------|---------------|--------------|----------------|--------|
> | 0     | baseline             | 0.62  | 0.60  | 19.8   | 480           | 3.1          | $2.60          |  2.60  |
> | 1     | when-to-search rule  | 0.70  | 0.73  | 19.5   | 492 (1.0×)    | 4.2 (1.4×) (up) | $2.97 (1.1×)   |  9.70  |
> | 2     | effort=medium        | 0.68  | 0.71  | 11.2   | 310 (0.6×) (down)  | 3.0 (1.0×)   | $1.40 (0.5×) (down) | 12.90  |
>
> Best so far: round 1 (test 0.70). Next: combine round-1 rule with `effort=medium` and re-check latency.

After each round is scored, also **rewrite `narrative.md`** — a model-authored running exec summary of every harness change and its effect so far, not just this round's. Read all of the `vN/change.md` rationales and `vN/summary.json` results and write one short paragraph that says which variant is currently winning and *why*, in terms of the changes ("v4 has the best recall, but v3's prompt tightening traded a little recall for precision and nets the higher overall score"). Overwrite it wholesale each round — it's a snapshot of the story so far, not an append-only log. Keep the current status table above the paragraph. The full viewer's NARRATIVE panel renders this file, and without the full viewer `narrative.md` is the file to open — either way, keeping it current means the user (or a resumed session) can read the state of play at any point in one screen.

## Regenerating `report.html`

Alongside the status table, regenerate the HTML report so the user can drill in visually: run the report builder on `.claude/hillclimb/<flow>/` — `shared/evals/report/build-report.mjs` when it is on disk, else `shared/evals/report/build-report-lite.mjs` (both paths relative to this skill's base directory), with `node` or `bun` (the selection line and the no-runtime fallback are in `build-eval.md` § Report builder). The full viewer writes a self-contained `report.html` into the flow directory (exec-summary table and trend charts, side-by-side transcript comparison, and the per-round diffs); the lite builder writes a summary table plus per-case rows with the primary metric per round and links to each trace file. Both write `trajectory/scores.tsv`. It reads the same `summary.json` / `results.jsonl` / `traces/` / `change.*` files you just wrote, so there is nothing extra to produce — run it **after the round's runner has exited**, not while it's still appending (the partial variant's row would show scores from however many cases have landed so far — the full viewer badges it as a partial `N/M cases` run, the lite report just shows the lower case count — don't publish either).

**The report is there for when the user wants it, not news to deliver:** give its path once after the baseline and again in the final summary, end each round's status message with the path as a bare last line, and otherwise don't bring it up — no remarks on its size, its notes, or that they should open it — unless the build exits non-zero or they ask. If they ask for more than it shows (with the lite report that could be a chart, the diff on the page, or a dashboard), build that as an extra page beside `report.html`, never in place of it, per `shared/evals/report/SCHEMA.md` § Pages beyond `report.html`; don't offer one unprompted.

**Re-apply the Step 0.5 spot-checks to the new round's row** — in the status table and, with the full viewer, the Summary tab — before pointing the user at it: every metric and perf column present, plausible, and consistent with this round's change — a `$0.00` cost, `0.0s` latency (or the `usage` / `latency_s` fields behind them missing from the rows), or a column that didn't move the way the change predicts is a runner bug, not a result. Also spot-check that one transcript renders as distinct turn cards rather than a single text blob (full viewer) or that a linked trace file is a JSON list of `{role, content}` turns (lite). The rest are full-viewer features: `build-report.mjs <flow> --check` flags the common trace-format mistakes without rendering; `build-report.mjs --index .claude/hillclimb/` writes an `index.html` linking every child flow's report when several flows run in parallel; and a run directory of a different shape takes a small adapter per `shared/evals/report/SCHEMA.md` — typically a few dozen lines: assemble `Turn[]` from your raw content blocks, compute `RepResult.perf` from `usage`, declare your metrics — handed to `render()` directly.

With only a single variant on disk (just `baseline/`, or no `_state.json` yet) the full viewer shows only the Evals and Transcripts tabs — the Summary tab auto-hides until there's a second variant to compare. You can run the builder on the flow directory after the baseline if you want a look.

## Every recommendation metric on the record

**Every metric that informs your recommendation must be on the record — on the rows, in the status table, in the report — before you make the call.** If, mid-loop, you compute a new metric in a scratch script and it changes which variant you'd pick, stop and fold it in: add it to the runner's grader so every row carries it, declare it in `_state.json` under `metrics`, re-grade the existing variants in place so the comparison is apples-to-apples, and rebuild the report and the status table — *then* recommend. The user must be able to verify every number behind your recommendation from the flow directory alone (`report.html`, `narrative.md`, the `vN/` files), without your chat history. For metrics that are inherently aggregates — inter-rep consistency, or anything else computed across cases rather than per-row — the same rule holds: put a per-variant comparison table in `metrics.md` so the record carries the comparison (the full viewer renders it), not just your prose description of it.
