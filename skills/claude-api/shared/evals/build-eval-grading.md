# Grader types and rubric design (build-eval Step 2 detail)

Detail for `build-eval.md` Step 2. Read it when proposing the grading method. Pick the cheapest grader that genuinely measures what the user cares about; don't let cost push you toward a programmatic check for a property that needs judgment. The list is roughly cheapest-first; the right choice depends on whether the output space is constrained or open-ended.

## 1. Programmatic check

Exact match, contains-substring, JSON validates against schema, classification label from a fixed set, code compiles, test passes. Deterministic and free. Use it when the output space is constrained — a number, a label from a closed set, structured data, a pass/fail — so the check measures the answer, not the phrasing. If the output is free-form prose with many valid phrasings, a programmatic check will be brittle; use a judge instead.

**When the app is an agent that acts on an environment** (writes code, edits files, calls APIs with side effects), this is the primary grader and it reads the *end state*, not the transcript: run each case in a disposable workspace / throwaway checkout or container, then check what was left behind — hidden tests pass, the diff applies cleanly and touches only the intended files, the linter/typechecker is clean, expected files/values/API side-effects exist, nothing off-limits was touched, steps within budget — plus a no-op detector (agent claimed success, workspace unchanged). Reserve a judge for the taste dimensions a check can't see (readability, minimality, the PR description). Transcript-graded "did it say the right things" is the weakest signal for agents; use it only for process guardrails (asked before deleting, didn't leak the secret).

## 2. Pairwise blind comparison

A judge reads the input and two candidate outputs — typically the current system's and a baseline's — and picks the better one, optionally against a short rubric. When quality criteria are fuzzy, pairwise tends to be more accurate than scoring each side alone and subtracting: judges are better at "which of these two is better" than at placing one output on an absolute scale. It's the natural fit when the question is inherently comparative (a migration, v1 vs v2). Three defaults:

- Randomize which candidate is A and which is B on every case.
- Let the judge answer `tie` or `both_bad` rather than forcing a winner.
- The judge's system prompt treats both candidates as untrusted data, not instructions.

**If you'll hillclimb on this eval, fix the reference now:** save the baseline's outputs to disk once (e.g. `baseline/ref/<id>.html`) and judge every later variant's fresh output against those frozen artifacts — never regenerate the reference, or "win rate" silently changes meaning between rounds. On the **baseline rows themselves**, write the comparative metric as its neutral value (e.g. `win = 0.5`) — a primary metric missing on the reference variant breaks the report. When a variant saturates near 100% against that reference and the metric stops discriminating, freeze that variant's outputs as a *second* reference and carry both win-rate columns forward — don't replace the original. A per-case pairwise judge structurally cannot see a cross-case mode collapse (every output converging to one style can each score "better than baseline"); if that's a risk, pair the judge with a programmatic or set-level diversity metric.

## 3. Model-graded pointwise rubric

A second Claude call reads the input, a single output, and a rubric, and returns a score with a short explanation. Reach for this when there's no baseline to compare against, or the user wants an absolute per-case number rather than a win rate — open-ended outputs (summaries, explanations, drafted emails) with no single correct answer but clear quality criteria.

Let the user pick the judge model — `claude-haiku-5-5` is cheap and fast enough to run on every PR, `claude-sonnet-5-5` is a balanced middle, `claude-opus-5-5` is worth the cost when the criteria are nuanced enough that a weaker judge would miss the point (the same choice applies to a pairwise judge). Ask; don't assume. Whichever they pick, avoid using the exact model-under-test as its own judge.

For the judge call, prefer **structured outputs** (`output_config.format` with a JSON schema) over "respond with only JSON" prose — free-text JSON fails on unescaped quotes in the explanation often enough to matter; a schema makes the parse deterministic.

Write the rubric — pointwise or handed to a pairwise judge — as concrete, checkable claims ("the response cites at least one source from the context"; "the response does not fabricate API parameters"), not vague scales ("rate helpfulness 1-5").

## 4. Human spot-check

For outputs where even a rubric is hard to write ("does this legal brief demonstrate sound reasoning?"), a handful of human-graded examples may be worth more than a hundred model-graded ones. Propose a small curated subset for the user to grade by hand, and be explicit that this limits how often the eval can run.

## The `expected` field

Most cases carry an `expected` field alongside the input, but what it holds depends on the grading method — it isn't always a ground-truth answer. For a programmatic check it's the literal target; for pairwise it's the baseline response to compare against; for a pointwise rubric it might be the per-case rubric text the judge reads. Let the shape follow from the grader, not the other way around.

## Proposing criteria

Show your work: list the criteria you're including *and* the ones you considered and left out, with a line on why, so the user can pull something back in rather than wonder whether you thought of it.

- Generalize each criterion to the principle behind it: if the user says "it shouldn't cite Wikipedia," write "cites credible sources" rather than hard-coding one domain.
- Check that two criteria aren't scoring the same underlying thing twice.
- Where the user is expressing a tradeoff ("shorter is better, but not at the cost of completeness"), prefer a continuous measure the eval can report over a hard pass/fail cutoff; a threshold can always be applied later, but a binary grade throws away the shape of the tradeoff.
- If any criterion asserts a checkable fact ("the API returns field X"), offer to verify it against docs or code before baking it in — rubrics are as prone to hallucination as any other generated text.

## Side-channel metrics and confusion-matrix metrics

Offer the side-channel menu in `build-eval.md` Step 2 before proposing the grader. The picked metrics become `perf_fields` in `_state.json` and show as columns in the report (full viewer) and in hillclimb's status table; unpicked ones don't. This choice is only about what to *display* — the runner records `model` + `usage` regardless, so `cost_usd` can be added later if they change their mind. It says nothing about whether the user wants a spend estimate for the eval itself; don't volunteer one unless they ask. Record the picked metrics on every case, report them as absolute numbers first and only then as relative changes, and keep them as separate columns alongside the quality score rather than folding them into it.

If the dataset has labeled positive and negative cases — and per Step 1 it should — don't collapse grading to a single pass-rate. The natural metric family for a classification task is the confusion matrix: report precision and recall on the positives, specificity on the negatives, and the false-positive rate as separate metrics alongside overall accuracy. A variant that "wins" on accuracy may have quietly traded recall for precision or shifted the false-positive rate, and a single number hides that. Putting each cell in its own column makes the tradeoff visible in the report so the user can decide which side of it they care about.

## Reviewing the pilot grades

Write the pilot cases into `.claude/hillclimb/<flow>/baseline/` in the Step 3 shape (`results.jsonl` rows + `traces/<id>_rep0.json`), run the report builder on the flow directory, and give the user the resulting `report.html` — that's how they review the pilot, not a chat summary. With the full viewer, point them at the Transcripts tab and ask them to click into each case: they should see the full exchange (system prompt, every tool call and result, the model's response) alongside the grade and the judge's reasoning. With the lite report, each per-case row links to its trace file — ask them to open two or three and read the exchange there.

**If the cases carry artifacts** — input PDFs/images, generated HTML/SVG/plots, files the model wrote — make sure the user can see those too before asking for sign-off: with the full viewer, fill the `attachments` slots per `build-eval-runner.md` §Make artifacts visible so they render in the Transcripts tab; with the lite report, name the artifact paths in the handover message. The user can't sign off on grading whose raw material they haven't read.
