# Hill-Climb Setup, Trust Checks, and Split — Detail

Detail for `eval-hillclimb.md`: the background-run/harness-gate mechanics, Step 0.5 trust checks, Step 1–2 goal/scope/budget/plan specifics, and Step 3 split/reps/ground-truth/baseline rules. Read it before the first unattended round, before round 1 (Step 0.5), while agreeing goal/scope/budget (Steps 1–2), and before splitting or baselining (Step 3).

## Running in the background and the harness gate

A run can take minutes to hours — don't make the user sit through it, and don't wrap it in a subagent. Each round, do the quick parts yourself (apply the change, write `vN/change.*`), then launch the runner itself as **one `Bash` call with `run_in_background: true`** and a `timeout` covering the run (normally at most 7200000 ms; with no `timeout` a background command may be stopped after 30 minutes; if stopped at its limit, re-launch the same command — resume is idempotent). Meanwhile stay available and, when useful, spawn the analyzer subagent (Step 4) — the only subagent this loop uses. When the runner finishes, **verify on disk before trusting the notification**: `vN/results.jsonl` should have N×R rows and `vN/summary.json` should exist; if rows are short, re-launch the same command (resume is idempotent at (case, rep)). Then regenerate `report.html` (Step 4), tell the user the score and path, and pick the next change per the Step 2 cadence. Headless: in a one-shot `-p` run, run in the foreground (background work stops when the run ends); in an SDK session that stays open, background as above. When asked how a run is going, answer from the runner's progress line (the scaffold prints `k/N done ... ~Ns left` every 30 s, mirrored to `vN/progress.txt`) — one line.

Before the first unattended round, show the user the exact runner command and ask them to allow it for the session, so a permission prompt can't stall an unwatched round. Be clear what that allowlist entry is: the security boundary for the loop — whatever that command executes runs under their standing approval — so keep it to the one runner command and keep its dependencies pinned (a lockfile, `npm ci`). The scaffold's harness-integrity gate is a change detector on top, not a second boundary: the runner hashes itself, any lockfile beside it or in the directory it is run from, plus `_state.json.harness_paths`, and exits 2 when the hash differs from the one last recorded with `--approve-harness`, so a round that edits a listed harness file stops the next run until the user has seen the diff and said OK. It does not cover `node_modules/`, interpreter or SDK versions, or unlisted files, and cannot stop an agent that can already write anywhere the user can. Never pass `--approve-harness` from an unattended round; it is the user's to run.

## Step 0.5 trust checks

A runnable eval is not yet a *trustworthy* one. A hill-climb on a broken measurement is worse than none: you'll "improve" an artifact, declare victory, and ship nothing. `eval-audit.md` is the full checklist; these must pass before round 1:

- **Prove the eval can detect the win.** From the baseline at its actual rep count, put three numbers in front of the user: the **noise floor** on the Step 1 target (paired-difference CI half-width at current n × R; `eval-audit.md` §5 has the arithmetic), the **headroom** (ceiling minus baseline), and the **smallest improvement they'd act on**. If the noise floor exceeds either, the loop cannot show a real in-scope win — say so now and offer more reps, more cases, or a finer-grained metric.
- **Prove the mechanism is wired.** Whatever the score depends on — a memory store, a tool, a file — probe it end-to-end through the same path the eval uses (write a value, read it back; confirm the tool is in the agent's tool list) before trusting any score. If the eval acts as though the mechanism does nothing, check wiring before concluding "the model can't do this."
- **Recompute the headline from raw per-case results**, not an aggregate manifest field. Mean-vs-sum mixups produce phantom breakthroughs; a too-good number is a measurement bug until a manual cross-check says otherwise.
- **Spot-check grading on baseline failures.** For a handful of the lowest-scoring cases, read the output, the judge's reasoning, and the expected value. Fix a wrong rubric/ground truth and re-grade the baseline in place (re-run the judge on stored transcripts; no model re-run) before round 1. Triage *every* zero-scoring baseline case as harness error vs grader verdict (per-case error field or errors sidecar) and exclude harness-error cases from the scored denominator before round 1. Confirm each gate grader reads the artifact the agent actually writes and nothing outside the fixture can flip it (host repo state, pre-seeded files, wall clock).
- **Verify what served the requests and how retries behave.** Run one smoke case and read `model` from the *response*, not config — silent server-side substitution invalidates every comparison — and confirm retries back off with jitter and are counted, not absorbed. `runner-scaffold.mjs` asserts both by default; a user-supplied runner needs the check (`eval-audit.md` §2–3).
- **If the scored artifact is generated from the tuned artifact, measure build variance first.** When a stochastic build (memory store, retrieval index, synthesized corpus) runs once per variant and every rep reads the same build, reps measure only scoring noise; build variance is sampled once per variant and can be the larger term. Before round 1, rebuild the baseline artifact two or three times with the prompt *unchanged* and score each build the same way: that spread is the floor a one-edit effect must clear. (In one climb, three builds of the same prompt spanned ~7 points against rescore noise near ±1.4 — every edit had been compared against a single baseline build.) If build spread exceeds a plausible one-edit effect, build K times per variant and compare build-pooled means, or move the lever closer to the score; more reps over one build can't see it.

If the flow spawns subagents, confirm the parameters you're iterating on — model, effort, prompt — reach every subagent and traces capture their turns; a knob that doesn't propagate makes every round on it a no-op.

If you can choose which eval or slice to climb, **pick the most signal per token**: the mechanism must actually drive the score (disable it and re-run; if the score barely drops, tuning won't show up); low run-to-run variance at small rep counts (else raise reps or pick a calmer slice); and an inspectable mechanism (an artifact written and reused, a tool-call trace) over a black-box delta you can't attribute.

## Step 1 goal and scope

**First, the goal.** "Make the number go up" is only one of the things a hillclimb is for, and the loop behaves differently for each — always ask before anything else, via `AskUserQuestion`, listing the metrics and perf fields the eval actually records:

> What should this hillclimb optimize?
> - **Raise `<headline metric>`** (Recommended when the eval is new and the score has obvious room)
> - **Cut cost per request** — hold `<headline metric>` within noise of baseline
> - **Cut latency** — hold `<headline metric>` within noise of baseline
> - **Move to `<other model>`** and recover `<headline metric>` on it

The answer sets the analyzer's primary target each round, the metric the stopping condition is phrased against, and the guardrails — every other recorded metric becomes must-not-regress-outside-noise. For a cost or latency goal, ensure `cost_usd` / `latency_s` is in `_state.json`'s `perf_fields` whether or not build-eval picked it as a display column. Record the goal in `_state.json` (e.g. `"approve_each_round": false, "goal": {"target": "cost_usd", "direction": "lower", "hold": ["accuracy"]}`) so a resumed session doesn't revert to climbing the score.

Then ask which part of the app is on the table:

> What do you want me to iterate on? For example:
> - The system prompt
> - A specific skill or instruction file the agent reads
> - Tool descriptions
> - Model choice or API parameters (`effort`, `thinking`, `max_tokens`)
> - The agent loop / harness code itself
> - All of the above — whatever moves the target
>
> And is there anything that's off-limits — parts of the prompt or code I should leave alone even if I think changing them would help?

Record the answer; this defines what you'll be editing each round and the off-limits list is a hard constraint. Also have the user name the **harness paths** (runner script, grader, any file the eval command executes) and record them in `_state.json.harness_paths` (repo-relative); the runner refuses to start when any changed since the user last ran it with `--approve-harness`. "Whatever moves it" is fine, but still ask about off-limits — there's almost always something (a compliance disclaimer, a tone requirement, a contractually required tool). For cost/latency, model choice and API parameters (`effort`, `max_tokens`, caching) are usually the biggest levers; make sure they're explicitly in or out.

If the target is a skill or instruction file, confirm **how it reaches the model during the eval**: appended directly into the system prompt (isolates "is the content good?") or loaded through the app's real skill-discovery path (also tests "does the model find and use it?"). Both are valid and measure different things; ask, and make the runner match. Two free choices unless the user objects: the diagnosis model need not be the model under test (a stronger model is often worth it), and changes need not be prose — a helper script, code snippet, or worked example may guide better than another paragraph.

## Step 2 stopping, budget, and plan approval

Ask via `AskUserQuestion` how many rounds to run before checking back in:

> One pass over the full set is N cases × R reps on `<model>`, roughly ~Y minutes. How many rounds before I check back in?
> - **Until plateau (Recommended):** keep going until the Step 1 target improves by less than delta for K consecutive rounds (K >= 3 — two flat rounds is too few to call a plateau), or a guardrail metric regresses outside noise, then report.
> - **One round at a time:** propose, run, report, ask again. Pick this to steer each change.
> - **N rounds:** run N, report, ask whether to continue. (User types N.)

This is both the stopping condition and the check-in cadence — the loop runs autonomously between check-ins. Set delta above the Step 0.5 noise floor — a threshold finer than the eval can resolve never fires honestly.

**If reducing cost is itself the Step 1 goal**, read `shared/evals/cost-hillclimb.md` before planning rounds: it narrows this loop to the cost objective (lever order: caching health -> prompt audit -> model × effort staircase -> prompt climb on the frozen model -> down-left re-probe -> registered joint confirm), with pre-registered adoption gates and cost-specific stopping rules. (`shared/cost-optimization.md` is the no-eval checklist; inside this loop, follow `cost-hillclimb.md`.)

**If the user asks what the loop will cost or gives a budget**, present the **total loop cost** — baseline plus every planned round — from real numbers: sum `usage` across a recent results file (or small sample), including judge calls; multiply by per-token prices for the user's provider (the Current Models table in `SKILL.md` is first-party; ask or look up for Bedrock/Vertex/etc.; cached reads ~10× cheaper than base input); measure wall-clock of a real pass and scale, don't estimate; add a rough allowance for per-round analysis turns. Present `(N + 1) × R × $X` and ask what total spend they're comfortable with. If they hesitate, offer fewer rounds, fewer reps, a cheaper judge, or trimming to discriminating cases (rank by cross-rep variance from baseline, keep top K, then run the full set on baseline + winner at the end). Whatever they pick, the default is the **same** set every round; never silently subset it. **The N, R, and case count you present must be what you actually run** — if reps/split later push the total above the approved ceiling, mention it before proceeding. When the goal is cost and a candidate is prompt text, price the instruction itself first (per-request input tokens × requests per case vs predicted saving); some candidates disqualify on paper.

**Get the plan approved before touching any files.** Produce by default: a **scope table** ("will change" / "won't touch", from Step 1); **who applies changes** — by default you apply and the user reviews, or show each round's diff for a yes/no before it runs (recommend that for customer-facing copy, legal/medical/regulated content, or anything a human must own; record as `_state.json.approve_each_round`); and a **short approach paragraph** (e.g. *"Each round I'll have a fresh analyzer read the train traces and propose one change; I'll apply it, rerun the full set, and post a status table. I'll spend rounds only on changes big enough to show above the noise floor. Early on I'll try different levers to find where the headroom is. Running 8 rounds max."*).

## Step 3 split, reps, ground truth, and baseline

**Split so the analyzer can't overfit to the number you report.** The analyzer fixes the cases it sees; the reported score must come from cases it never read. Pick the lightest structure that gives a trustworthy held-out number:

- **Default — train / test.** Train transcripts are read each round; test is scored every round, never opened by the analyzer, picks the winning round, and is the headline. **Draw the split at random, stratified by `tags[0]` — never by baseline score.** Train needs enough failures to show a pattern (a handful to a couple dozen), gotten by making train big enough, not hand-picking the worst: a low-score train slice tunes for the tail, and those cases regress toward the mean anyway (healthy train gain, flat test is the signature). After baseline, check train and test means agree within noise; if not, re-draw before round 1. The analyzer may still *focus* on failures within train.
- **Small set, or a cross-case metric** (pairwise ordering, ranking): don't split. Score the whole set every round, lean on reps, read a few targeted failure transcripts, and label per-round scores **directional** — real signal across reps, but an iterate-on number, not a publish number.
- **Large set** (~150+ cases): optionally carve a third *validation* slice scored each round to pick the winner, holding *test* back until the end. Usually not worth the bookkeeping.

Be honest about what the split can tell them: for a binary pass-rate the 95% CI half-width is roughly `1/sqrt(n·reps)` — 25 test cases at 2 reps ≈ ±14 points, 50 at 2 reps ≈ ±10. Reps and test-size are two knobs on the same dial. Record the IDs in `_state.json` exactly as they appear in `baseline/results.jsonl`'s `prompt_id` (a runner that sanitizes ids keys rows on the sanitized form), fix the split once, and don't change it.

**Reps per prompt** is the other knob: outputs vary run-to-run, and repeating each prompt tightens the estimate — especially on a small set, or whenever the Step 2 budget has room. Offer it and let the user pick the count; if they choose more than one, record "k of N reps passed" rather than single pass/fail; don't default silently either way. Reps tighten only the noise they re-sample — they leave generated-artifact build variance untouched (Step 0.5).

**Isolate ground truth from the model under test, structurally.** Reference answers, rubrics, and expected outputs must not be reachable from its context, tool results, files its code-execution/bash tool can open, or mounted fixtures — grader only. "Don't look at the answers" in a prompt is not a defense. Split prompts and answers stored in one file before the first round. On a public benchmark with web/network tools, answers are reachable through the internet: screen every passing transcript for fetches of the benchmark repo or solution mirrors (consider blocking egress), treat a pass with a solution-hosting fetch as invalid, and don't assume an automated contamination check catches it.

**Baseline.** Run the unmodified app across **the full set** at the chosen rep count into `baseline/` and `_state.json`. Record an environment fingerprint (repo commit, lockfile hash, local patches/stubs, disabled tools, model id) and re-verify it before each round; a changed fingerprint means re-baseline. If time or an environment change later separates baseline from a round, score a no-change control alongside the candidate and gate against the control, not the stale baseline — identical-code drift of a few points between days is common; where a stochastic build sits between lever and score, the control re-runs the build, not just the scorer. The control also estimates the same-environment flip rate; don't set a keep gate inside that noise floor. (If pinned reps/split push cost above the Step 2 ceiling, mention it before this run.)
