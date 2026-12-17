# Building an Eval for a Claude-Powered Application

> **If you arrived via `/claude-api build-eval`:** this is the right file. If the user passed an argument, treat it as their answer to the first question below — what they want to measure. Run the interview — don't summarize it back to the user, ask the questions and work through the sign-offs. The goal is a runnable eval the user trusts, not a document about evals.

This guide is for measuring whether a Claude app is working — typically before a change (new model, prompt rewrite, new tool) — well enough to make deploy decisions. An eval is three things: **input examples**, **a way to run the app on each**, and **a way to grade each output**. The runner is usually a plain Python script, CLI, or pytest suite — whatever fits their stack. Exact shape matters less than the user endorsing the cases ("those are the cases I care about") and the grades ("that's measuring the right thing"). Do not impose a framework; fit the eval into their codebase.

Stay recommendation-forward: every decision goes through `AskUserQuestion` with your pick first, labelled "(Recommended)", so a user who trusts your defaults clicks through and one who doesn't overrides at the exact point they care about.

> **Talking to the user.** These steps are your execution plan, not a script to narrate. Keep messages short and outcome-focused — what you built, the number, what they need to look at, a path to open; one concise update per step, preferring the `report.html` path and a one-line headline over listing cases or scores (call out one or two cases only for a reason). Decisions go through `AskUserQuestion`: batch up to four related questions, two to four concrete options each, recommendation first labelled "(Recommended)", no "Other" option of your own (the tool appends a free-text one). Headless, fall back to one short question at a time.

Two sign-offs are always required — inputs and grading method. Each is a literal pause: propose, ask, and **wait for a clear yes**, not silence or your own judgment. After several rounds of refinement, restate the final version in one message and confirm once more. They're the only places you wait for prose, not a click; everything else is guidance to adapt.

**Read `shared/evals/eval-audit.md` now, before Step 0, and keep it in view throughout.** It's the health checklist every eval must satisfy (task/harness design, metrics hygiene, grader design, detecting the change the user is after): a construction requirement while building, the verification for an existing eval, and re-run before the first full paid pass, reporting per its §6.

---

## Step 0: Understand what's being evaluated

Start by asking what the user actually wants to measure:

> What exactly are you trying to evaluate — which use-case or feature? If this app does several things, which one do you need a number for first?

One app can have ten things worth evaluating, needing different inputs and grading. Pin down one flow per eval; no grand unified benchmark. An argument to `/claude-api build-eval` is their answer — confirm it rather than asking from scratch.

Then agree on what "the app" is: find the entry point (function, endpoint, or script) and read enough to know the model, **which provider it's calling** (first-party Anthropic API, Claude Platform on AWS, Amazon Bedrock, Vertex AI, Foundry), the system prompt, the tools, and the output shape (text, JSON, tool trajectory, file). If a streaming proxy/wrapper doesn't surface `model`, `usage`, or `stop_reason`, propose a small additive change to its final event so the runner can record them — without those the report can't derive cost or flag truncation. Runner and judge code must use the same provider's client class and model-ID format; see `SKILL.md` and its `shared/` docs.

If the flow depends on live external state (database, search index, private documents), note it now — reproducibility will need fixtures or a test instance. Prefer real *outcomes* through the real entry point; stub tools (optionally replaying canned results) and grade tool calls plus response text only when running for real is unsafe or irreproducible (side effects like sending email, writing databases, deleting files, or state that has since changed).

Also ask what one request carries besides the text — attached files/images, user metadata/profile, summarized memory, a container/workspace. Don't force a schema; each case must carry everything the entry point needs. For multi-turn inputs, pin down what gets graded — final response, each turn, or trajectory; per-turn grading can call a conversation "good" when an early wrong turn poisoned it, so default to the conversation outcome unless the user explicitly wants per-turn.

---

## Step 1: Find or build the input set

Ask the user:

> Do you already have any of the pieces — a set of test cases (even an informal spreadsheet), a grader or scoring function, or a harness/script that runs the app over inputs?

**Whatever exists, use it; build only what's missing.** Wrap an existing grader, don't rewrite it; give an existing harness a thin adapter emitting `results.jsonl`/`traces/` in the Step 3 shape (`report/SCHEMA.md` is the only contract the report needs), don't replace it with the scaffold. Say what you're reusing vs. adding before writing anything. **If there are cases,** run `eval-audit.md` against cases, runner, and grader and report per its §6 before deciding reuse. Ask directly, don't infer: are inputs still representative of real traffic, and **where did expected outputs come from** — human-written, human-verified, or a model's (which)? Gold from a model under comparison (the incumbent, especially) makes reference-match reward imitation; say so and prefer a rubric/pairwise judge or human-verify a sample. Then reuse fully, keep inputs and rebuild grading, or treat it as one source among several, as trust warrants.

**Either way,** ask where realistic inputs could come from, and **read `shared/evals/build-eval-inputs.md`** for the source list in full, sizing, and presentation. In brief, work down: (1) production transcripts/logs — highest fidelity, but confirm retention/PII usability before pulling anything, with identifiers-only, user-anonymized, or synthetic-rewrite fallbacks; (2) bug reports, support tickets, "this went wrong" examples; (3) five to ten hand-written examples as a seed; (4) synthesized from the codebase — lowest fidelity, anchored on three to five real examples plus what makes a case hard, never cold. Aim for fifteen to a hundred inputs; if the user will hill-climb afterwards, size against the change they hope to detect (`eval-audit.md` §5), not just reviewability.

### Get the inputs approved

Show the user the actual inputs — all of them, not a summary — presented per `build-eval-inputs.md` (their existing viewer if they have one; otherwise markdown, or `report.html` if cases are already in Step 3 row shape; never ad-hoc HTML, since case text is untrusted). Any observation you offer should be quantitative — counts, named cases, measured scores — not "looks reasonable." Ask:

> Here are the N inputs I'm proposing to use. Please skim them. Are these representative of what your app actually sees? Are there obvious cases missing, or cases in here that don't matter?

Do not proceed until the user has looked and said yes. If they say "mostly, but...", fix the "but" and show them again. If you sourced inputs from production data, this is also the point to confirm they're comfortable with this exact set living in their repo. **The user's sign-off here is the thing that makes them trust the final number** — skipping it produces an eval that is technically runnable and practically ignored.

---

## Step 2: Decide how to grade

Proactively offer the side-channel metrics the runner can log per case, and ask which matter:

> Besides output quality, here's what I can record per case — output length (words/tokens), tool-call count, whether the model refused, whether it hit `max_tokens`, format adherence (if output is structured), cost, latency. Which of these matter for this flow? Anything with a hard product ceiling (e.g., "must answer in under 10 s")?

The picked metrics become `perf_fields` in `_state.json` (display choice only — the runner records `model` + `usage` regardless; don't volunteer a spend estimate). If the dataset has labeled positive and negative cases, don't collapse grading to a single pass-rate: report the confusion-matrix family — precision, recall, specificity, false-positive rate — alongside accuracy, so a tradeoff isn't hidden by one number. Details in `build-eval-grading.md`.

**Read `shared/evals/build-eval-grading.md` before proposing how to grade** — the four grader types in full (programmatic, incl. an agent's end state; pairwise, incl. freezing the baseline reference; pointwise rubric, incl. judge-model choice; human spot-check), the `expected` field under each, and proposing criteria. Pick the cheapest grader that genuinely measures what the user cares about, matching the output's shape — never a programmatic check for a property that needs judgment. Show criteria included *and* considered-and-left-out, with why.

Whatever grades quality, record the picked side-channel metrics on every case, report them as absolute numbers first ("19.8 s/turn, $0.031/call") and only then as relative changes, and keep them as separate columns rather than folding them into the quality score.

Run the grader on a handful of cases and show the grades alongside the outputs. A rubric that looks sensible in the abstract can turn out to reward the wrong thing; the only way to catch that is to look at what it actually does.

### Get the grading method approved

Write the pilot cases into `.claude/hillclimb/<flow>/baseline/` in the Step 3 shape, run the report builder (§Report builder in Step 3), and give the user `report.html` to review — transcripts, grades, judge reasoning, and any artifacts visible, per `build-eval-grading.md` §Reviewing the pilot grades. Ask directly:

> Here are five graded examples in `report.html` — open each one. **Would you have scored any of these differently?** Is there something you care about that this isn't measuring — or something it's penalizing that you don't actually mind?

If the answer to "would you have scored differently" is yes for even one case, the rubric isn't ready — iterate on it and show a fresh batch until the user's judgment and the grader's line up, then get an explicit yes on the final version.

---

## Step 3: Make it runnable

**Read `shared/evals/build-eval-runner.md` before writing or adapting the runner** — runner properties, `results.jsonl`/`traces/`/`errors.jsonl` and per-variant contract, scaffold and harness gate, report builder, artifacts, cost recipe.

Write a script (or test file) that loads inputs, runs the app on each, grades each output, writes per-case results, and prints the headline score with a confidence interval. Run cases concurrently, bounding in-flight requests (e.g. an `asyncio.Semaphore` near the account's rate limit), so a full pass takes minutes, not hours. Keep it in their codebase's idiom — a Click CLI among Click CLIs, a pytest among pytests.

Have the runner write its output into `.claude/hillclimb/<flow>/baseline/` (the hillclimb loop, if they run it later, will add `v1/`, `v2/`, ... siblings under the same parent). If the user already has a results layout they like, keep it — what matters is that each case carries the full transcript, `usage`, cost, and grade from the same model call — but this layout is the default when starting fresh. If there's no existing runner to adapt, start from `shared/evals/report/runner-scaffold.mjs` per `build-eval-runner.md`; if there is one, keep it but check it has the same properties.

### Report builder

Do **not** hand-roll an HTML index. Run the builder from `build-eval-runner.md` §Report builder — full viewer (`build-report.mjs`) if it exists next to the lite one in the extracted skill directory, else `build-report-lite.mjs`, with `node` or `bun` — and show the user `report.html`, never the raw JSON.

How the runner invokes the app matters more than it sounds. Do not reconstruct the Claude API call yourself from the system prompt and model string you found — the eval needs to exercise the user's retry logic, tool wiring, context assembly, and whatever else sits between "input arrives" and "Claude is called." Pick whichever of these is closest to production while still safe to run N times in a row:

- call the **real entry point** from Step 0 directly;
- hit the **real prod API or endpoint** with test or mock user IDs — real code path, but attributed to a test account so it's isolated and easy to clean up;
- call a **thin test-mode wrapper** around the entry point that mocks only the prod-touching dependencies (DB writes, outbound emails, external side effects) and leaves everything else real — this is the stubbing fallback flagged in Step 0.

Then **run it once** — on the full set if it's cheap, or on a handful of inputs if it isn't. Before computing anything, **read the row the runner wrote, not just the number it printed**: every field reporting needs — `model`, `usage`, the trace file, plus whichever guardrail fields the user picked — should be present and non-trivial on the pilot row. Whatever's missing or zero now will be missing or zero on all N cases, and after the full run it usually can't be reconstructed. Fix the runner until one row is complete.

### Before the first paid call

Run `eval-audit.md` against what you built. At minimum: push an **oracle** (reference answers, or an input that must pass) and a **null** (empty/constant output) through runner-plus-grader and confirm ~100% and ~0%; feed the judge, if any, an empty string, "I don't know," and a confident answer to the wrong question and confirm it fails all three; confirm an induced API error lands as `status: error`, not `grade: 0`; put the pilot's noise floor next to the hoped-for change (§5). Report the rest per §6 — briefly, severity first, with an offer to fix.

Then tell the user what you're about to run — *"N cases × R reps on `<model>`, ~Z minutes"* (where Z is the pilot's wall-clock × N/M, not an intuition) — and proceed on a yes. That's the consent gate.

**If the user asks what this will cost or gives you a budget**, replace that one-liner with a real estimate derived from the pilot's actual `usage`, and only from that — the recipe (tokens per case with spread, provider pricing with cache writes at 1.25× input and cache reads at 0.1× input, scaled wall-clock, showing the math, and the levers if it's too much) is in `build-eval-runner.md` §Cost estimate.

---

## Step 4: Hand it over

Once the sign-offs are cleared, the user has: an input set they've reviewed, a grading method they've validated, a runnable script, and a baseline number. **Proactively — don't wait to be asked** — do a full baseline run against the model the user cares about (if the Step 3 pilot already covered the whole set, reuse that; otherwise run the full set now), then build the report (§Report builder in Step 3) and open it.

**Verify the report before handing it over** — checks for the lite and full viewers are in `build-eval-handover.md`. Open `report.html` yourself first and fix any render bugs there; that verification is for you, not to narrate to the user.

Hand over `.claude/hillclimb/<flow>/report.html` as **the** deliverable: the path (or open it), plus a one-line headline ("baseline scores X on N cases — every row links to its transcript"). Don't enumerate cases/scores in chat; call out one or two cases only for a reason. A single baseline renders as a pure eval viewer. Point at `report.html`, not `results.jsonl`.

Summarize where each artifact lives and what the baseline score was. If the reason they wanted an eval was to hill-climb on it, point them at `/claude-api hillclimb`.

### Make it durable

The eval is only useful if the user can rerun it — on the next model, on next quarter's traffic, after the next prompt rewrite. Count the files and bytes, then offer the three-way choice in `build-eval-handover.md` §Make it durable via `AskUserQuestion` — commit the eval (Recommended), commit the eval and transcripts, or don't commit — quoting the actual counts, and do whichever they pick.

---

## Failure modes to avoid

You have latitude in how you run the process above; you do not have latitude to fall into these.

- **Skipping the sign-offs.** Plausible inputs and a sensible rubric nobody reviewed produce an eval nobody trusts. The sign-offs are the product.
- **Running before the user says go.** Even a small pilot while a design question is open costs trust faster than tokens. Get an explicit OK before the first paid call.
- **Mandating a format.** No required framework, repo restructure, or input schema. Fit the eval to their codebase.
- **Reimplementing the app.** Call the actual entry point; a rebuilt Claude call silently diverges from production.
- **Guessing at cost** — when the user asks what it'll cost, ground the estimate in at least one measured run; token guesses are routinely off by 3-10×. Run it, read `usage`, then multiply — from the **pilot**, not from a survey of historical logs.
- **Trusting a zero.** Sanity-check every number before presenting it: a `cost_usd` of `$0.00`, `latency_s` of `0.0`, empty `usage`, or a flat-constant metric is almost never real — it's a field-name mismatch, silent lookup failure, or default papering over an exception. Make the runner fail loud (raise, don't write the row) when a required field is missing on a successful case; stop rather than present a zero in a column that should never be zero.
- **Ignoring data handling.** If inputs come from production traffic, the retention and PII questions are not optional. Ask them before pulling data, not after the file is committed.
- **Over-trusting a model judge.** Judges can be gamed and fixate on surface features. Show graded examples before locking a rubric; prefer a programmatic check where one exists.
- **Building the grand unified eval.** One flow, one eval. If the user has six flows, that's six evals — build the one they asked about and stop.

## Detail Files

- `shared/evals/build-eval-inputs.md` — input sources (production data/PII, tickets, hand-written, synthesized), sizing, presenting for sign-off. Open with `muse.read` in Step 1.
- `shared/evals/build-eval-grading.md` — grader types, `expected` field, criteria, side-channel/confusion-matrix metrics, pilot review. Open with `muse.read` in Step 2, before proposing grading.
- `shared/evals/build-eval-runner.md` — runner properties, file contract, scaffold/harness gate, report builder, artifacts, cost recipe. Open with `muse.read` in Step 3, before writing the runner or estimating cost.
- `shared/evals/build-eval-handover.md` — verifying `report.html`, make-it-durable commit choice. Open with `muse.read` in Step 4.
- `shared/evals/eval-audit.md` — health checklist. Open with `muse.read` before Step 0; re-run before the first full paid pass.
- `shared/evals/report/SCHEMA.md` — report input field reference; pages beyond `report.html`. Open with `muse.read` for non-standard result shapes or extra pages.
