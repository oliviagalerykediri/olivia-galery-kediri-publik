# Verifying the report and making the eval durable (build-eval Step 4 detail)

Detail for `build-eval.md` Step 4. Read it before handing over the baseline report and when offering to commit the eval. Runner/report-builder mechanics are in `build-eval-runner.md`.

## Verify the report before handing it over

Open `report.html` yourself first. With the lite report the checks are the header's variant and case counts and that every per-variant column shows numbers rather than blanks (a blank column means `grade` isn't the `{metric_id: number}` dict form, or every rep had a non-ok `status`); the rest of this section is the full viewer.

- The header should show the variant count you expect — if you ran baseline plus one variant and it says "1 variant", a directory was named something other than `baseline` / `v<N>` and got silently skipped (rename it and rebuild).
- On the Summary chart, the y-axis ticks should be short readable numbers — a tick like `6.838607594936709` means a formatter is missing — and any lower-is-better metric (latency, cost, error rate) should read as such; if the chart or colour scale implies higher-is-better for a metric where lower is, the viewer's first impression will be backwards.
- If there's more than one variant, click each non-baseline row in the Summary table to open its diff drawer: every one should show a diff and a rationale; an empty drawer means that variant's `change.md` / `change.patch` are missing.
- In the Transcripts tab, click into at least two examples: you should see the system prompt as a collapsible card, distinct user and assistant turn bubbles, and any tool calls and results rendered as their own cards — not as raw JSON inside a text bubble. One giant blob, missing turns, or `{"type": "tool_use", ...}` rendered literally means the runner's trace writer is emitting the wrong format (fix it per `build-eval-runner.md` and rebuild; `build-report.mjs <flow> --check` runs the trace lint without rendering).
- In the Eval table, click into a passing case and a failing case: every declared metric column should show a number, not a dash — dashes mean `grade` isn't the `{metric_id: number}` dict form.
- Every perf column should carry a non-trivial value — a column full of `$0.000` or `0` means the runner didn't emit that field.
- The metric panel above the table should read cleanly without explanation — a cryptic metric id needs a `label`.

Fix any of these in `_state.json` / the runner's `grade` output per `build-eval-runner.md` and rebuild. The verification is for *you* to catch render bugs, not to narrate to the user.

## Make it durable

Count files and bytes under `.claude/hillclimb/<flow>/` (with and without `traces/`) plus the runner and input files wherever they live, then ask via `AskUserQuestion`:

- **Commit the eval (Recommended)** — runner, inputs, grader, and `.claude/hillclimb/<flow>/` minus `traces/`. Quote the actual count: "N files, ~X MB". Add `**/traces/`, `report.html`, `state.json`, and `trajectory/` to `.gitignore` so derived and bulk output stays out.
- **Commit the eval and transcripts** — same plus `traces/`. Quote "M files, ~Y MB". Only worth it if the transcripts themselves are evidence the user wants in the repo.
- **Don't commit** — this was a one-off; they don't plan to rerun it.

Whichever they pick, do it — stage, write the `.gitignore` lines, commit with a message that names the flow and the baseline score. The lite report builder ships with this skill, not the user's repo — a teammate regenerates `report.html` by running any `/claude-api` command (which extracts `shared/evals/report/build-report-lite.mjs` with the guides) and then the builder command in `build-eval-runner.md`. If the user wants the eval fully self-contained, copy `shared/evals/report/build-report-lite.mjs` (15 KB, no dependencies) into the committed eval directory; offer the full viewer's `{build-report.mjs,lib/}` (~1 MB) only when it is on disk.
