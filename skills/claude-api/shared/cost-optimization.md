# Cost Optimization - Cutting Spend per Completed Task

> **If you arrived via `/claude-api cost-optimize`:** this is the right file. Execute the steps in order rather than summarizing the guide back - presenting the profile, the ranked plan, and the findings IS part of the execution. Start with Step 0, finish with Step 4's two deliverables: the cost profile and the changes. Open each detail file named in a step when you reach it; this file holds the workflow and decision rules, the detail files the mechanics.

Optimize **cost per completed task, not cost per token**: a pricier model finishing in fewer turns can be cheaper, and a failing cheap model bills tokens, retry, and downstream costs. Read cost and quality together.

- **Free wins** - prompt caching, input hygiene (including a prompt audit), loop hygiene, output hygiene, batch - lower cost without lowering quality. They go first; caching stays on permanently.
- **Tradeoffs** - budgets, effort, model choice, multi-model architectures - exchange cost for intelligence. They go last, because overshooting costs quality the free wins never touch.

`prompt-audit` (`shared/prompt-audit.md`) audits the prompt surface alone; this holistic pass runs it as sub-lever § 2.2. With an eval, levers become a hillclimb: one change at a time, keep or revert (Step 3).

Measured expectations are directional (Anthropic's published runs, sources at the end), not guarantees; per-model figures live on those pages and change per release. Step 3 validation makes a number true for this project; fetching Pricing and Cost Optimization is required (Step 0), and a fetched page wins over any figure quoted here. The Preserved thinking page governs valid history edits (§ 2.1); cost-guide/cookbook client-side prune recipes do not account for it.

**Standing approval rule**: every run that exercises the model - baseline, cache probe, validation, eval judge - spends real API money. State the expected cost and get approval first, or once as a Step 3 measurement budget. A shadow-run on live traffic roughly doubles production spend while it runs: its own approval.

## Step 0: Establish scope, quality bar, and baseline

Establish three things - from request/repository where they answer it, else the user. Interactive by design: missing context or real money means working through it with the user, not assuming or one-shotting. State all three atop the report (baseline may read "pending Step 1").

1. **Scope.** Named files/directories, else every place the project calls the Claude API - request builders, agent loops, batch jobs. Note distinct traffic classes (interactive vs nightly): profile, ranking, and validation run per class; blended "cost per task" means nothing. **Also establish the platform** (first-party Anthropic API, Claude Platform on AWS, Bedrock, Vertex, Foundry) - feature availability varies and filters which levers are on the table.
2. **Quality bar.** Find the eval, test suite, or outcome checks. None: say prominently that savings cannot be told apart from regressions; don't stop (free wins are safe to propose), but mark every tradeoff "needs an eval before applying" and ask what outcome check the user can provide. An eval validates only the class it covers; mark uncovered paths the same. Manual review gates free wins, never clears a tradeoff. No-eval endgame/minimal eval: `shared/cost-optimization-validation.md`.
3. **Baseline cost per task**, cheapest honest number first:
   - **From history, free**: Admin API usage/cost reports (dollars; per-task denominator from the user or app logs), or the app's logged `usage` objects rolled up per task, not per request - regular input, cache writes (1.25x input at 5-minute, 2x at 1-hour), cache reads (a per-model fraction of base input), output, each at its own rate from the fetched pricing page, not memory.
   - **From a baseline run, paid**: the eval, or a representative sample of real requests with no eval. State expected cost ("estimated - pending Step 1" is acceptable first) and **get approval before running**. Declined: estimate from code plus any Console bill figure, label it an estimate, continue.

   **Fetch before you size** - gates every rate/figure in report or code. WebFetch **Pricing** and **Cost Optimization** rows from `shared/live-sources.md`, both in one turn; a shortlisted history/`system`/`tools` lever (§ 2.2, § 2.3, model switch) also requires the Preserved thinking page (URL in § 2.1 detail) before its diff. Record pages/when; cite beside each figure; remembered rates are never a source. Fetch fails: say so, derive rates from Admin API cost over matching usage tokens or ask the user, size expectations as relative buckets, and use a from-memory number only if nothing else is available and the user insists - labeled "unverified - from memory" everywhere.

   Token counting: `shared/token-counting.md` (`count_tokens` runs no inference). Sanity-check the baseline against any known monthly bill - divergence usually means multi-turn history growth a single-turn estimate missed.

## Step 1: Profile where the tokens go, then rank

Measure when access allows; else read the code. Workload shape, not the list of what exists, decides which levers pay. **Open `shared/cost-optimization-profiling.md` for this step**: Admin API endpoints and platform caveats, code-estimate checklist, asking for `response.usage` logs, cache-hit estimation without usage data, ceiling sizing.

- **Measure first** with an Admin API key (`sk-ant-admin01-...`; not for individual accounts) via usage/cost reports - report reads, no tokens. Check the footprint matches the audited code (models, magnitude): the report is org-wide and a shared key blends projects, making per-project reads - including Step 3 confirmation - unattributable. Scope by key/workspace where separation exists; recommend per-project keys/workspaces where it doesn't.
- **Estimate from code** where measurement can't reach, and for structural facts regardless (checklist in the profiling detail file). Per-model defaults, parameter support, and platform availability change per release - read SKILL.md -> Thinking & Effort, `shared/models.md`, `shared/platform-availability.md`; never assume.
- **Ask for the app's usage logs before ranking on estimates** - a representative day of `response.usage` measures hit rate, input/output split, and thinking spend at zero API cost. No logging: adding it is itself a free-win diff.

**Rank by ceiling, quote by data tier** - an estimate and a measurement must not look the same:

| Data available | Quote each ceiling as |
|---|---|
| Admin API usage/cost report | **Dollar range**, labeled `measured` |
| App `usage` logs, or user-reported bill only | **% of current bill**; dollars only as "(~ $Y at your reported $X/mo)" |
| Neither (pure code read) | **Relative buckets** - largest / medium / small; no specific figures |

Drop platform-unsupported levers before sizing (`shared/platform-availability.md` is the source of truth; 1P availability does not carry to Bedrock/Vertex/Foundry/AWS) and list them under "skipped" with the reason. Size ceilings from spend components and the fetched Cost Optimization page (fetch failed: relative bucket). Overlapping ceilings (caching a document vs deleting it) are mutually exclusive: compute unconditionally, rank, deflate each for overlap with those above, so the shortlist never sums past the bill.

Present the shortlist with evidence, labeled ranked by ceiling, not application order, and say where it stops: a small-fraction lever, or one not repaying validation, earns no eval cycle; most levers won't fit a given workload. An empty shortlist on a small bill - "nothing here is worth changing" - is a successful finding. Expected savings are planning numbers; Step 3 measurements are results.

## Step 2: Work the levers in order

Free wins apply directly only when edits were requested (bare subcommand: propose). Tradeoffs (2.6+) need measured quality cost shown and explicit acceptance - never trade accuracy silently. Confirm quoted multipliers against the Pricing URL (`shared/live-sources.md`); cache-read rate is per-model, deliberately unquoted.

### 2.1 Prompt caching - first, and it stays on

Each agentic turn resends the growing conversation, so task cost grows with roughly the square of turn count; caching reprices the cached part to a small fraction of base input. Largest single lever Anthropic measured - several-fold off agent-loop cost at high hit rates. Follow `shared/prompt-caching.md` for design/placement; don't improvise `cache_control`. **Open `shared/cost-optimization-caching-input.md` § 2.1 before the diff**: explicit breakpoints when independent conversations share a static prefix (automatic caching amortizes only within one); 1-hour TTL vs `max_tokens: 0` keep-alive from the gap distribution; cache-breaker audit and append-only forms; preserved-thinking check (editing `system`/`tools`/earlier messages breaks earlier reasoning too - keep them fixed, `messages` append-only, in-flight conversations keep stored bytes); per-model minimum prefix; verifying from usage, cache diagnostics, and the cache probe.

### 2.2 Input tokens - progressive disclosure

Send what's needed, fetch the rest: documents behind a tool/skill; delete tool recaps; tool search/`defer_loading` past ~10K schema tokens; downscale images/PDFs (1280x720 caps near 1,200 tokens); tables via Files API + code execution; dynamic filtering; programmatic tool calling (24% fewer input tokens on agentic search, higher score); narrow accessors; token-counting gate; `prompt-audit` (old prompts make newer models over-work). Skip-whens: **`shared/cost-optimization-caching-input.md` § 2.2**. Smaller prefix isn't automatically cheaper - deferring adds discovery turns; validate on eval. `system`/`tools` edits: new conversations only where possible, else report in-flight cost.

### 2.3 Agent-loop hygiene

Only for deep loops with bulky accumulating results. Context editing is a window tool, not a savings lever - each pass rewrites the cached conversation and cost more than it saved in the measured run; clear infrequently, in large batches. Compaction pays only in long sessions (roughly a third off the long measured run, nothing on the short). Client-side pruning is gated on preserved-thinking models, where it invalidates later thinking with no workaround - size results before they enter, clear server-side. Subagents absorb a bulky self-contained step and return one line, optionally cheaper, but share no cache with the parent. Detail: **`shared/cost-optimization-loops-output-batch.md` § 2.3**.

### 2.4 Output tokens

`max_tokens` is a backstop, not a tuning knob - the model never sees it, and tight caps bought proportionally fewer solves, so cost per solved task didn't improve. Set 64,000 for agentic work (up to the model maximum where a cut-off is costly; an Effort-page value for the target model replaces it), stream large responses, treat `stop_reason: max_tokens` as a failed attempt. Shorten visible output via exact shape, ideally an example; shorten reasoning via effort (§ 2.6), not `max_tokens` or unchecked thinking-off (some models 400 on disabled/budgeted `thinking` - check SKILL.md -> Thinking & Effort). Stop-sequence sentinels (e.g. `<CANNOT_REVIEW>`) as early exits. Detail: **`shared/cost-optimization-loops-output-batch.md` § 2.4**.

### 2.5 Batch processing

50% off **every token, including cache reads and writes** - discounts stack; second-largest free lever after caching for unattended work (evals, backfills, scheduled jobs). Results within 24 hours is an expiry, not an SLA - user-facing work stays synchronous. Single-shot, no mid-batch tool loop; flattening by pre-fetching inputs is an architecture decision that changes reasoning, and concurrent-batch cache hits are best-effort. Not for Managed Agents sessions. Detail: **`shared/cost-optimization-loops-output-batch.md` § 2.5**.

### 2.6 Effort and budgets - the first tradeoffs

Every lever from here trades capability for cost; sweep on the eval, one change at a time. **Open `shared/cost-optimization-effort-model.md` § 2.6 before sweeping** (byte-identical cells except `output_config.effort`, one setting before the next, a known hard case, mutating tools stubbed/scratch, noise thresholds, re-sweep after migration from the new default).

- **Sweep effort before the model.** Research/knowledge curves are nearly flat (`low`: a few points for a third to a half off cost per task; `high` bought nothing over `medium`); long-horizon coding is a real tradeoff. Hard work doesn't automatically need high effort - only the sweep says.
- **Re-run failures at higher effort** with a usable failure signal: all-low plus failures-high held or beat all-high pass rate for a little over half the cost.
- **Tell the model time matters, show elapsed time** when wall-clock matters - appended as a new message, never rewriting `system`.
- **Task budgets** save money (model paces itself): set at the loop's 90th-percentile usage, tighten, verify adherence, set once. Session/workspace spend limits only cap damage.

### 2.7 Model selection - last, deliberately

Model choice constrains the intelligence ceiling, so it follows every lever that doesn't. (Exception: with an eval, `shared/evals/cost-hillclimb.md` walks model x effort early - an eval can detect a stronger model at lower effort being cheaper. Without one, a swap is the riskiest change; keep it last.)

Check **upgrade before step-down** - a generation or two behind its tier, the model string can be the cheapest lever (often new model, lower effort); measure, since one research upgrade cost more per task. Price by **cost per completed task on your traffic**, larger-at-reduced-effort included; per-token lists don't predict rankings. **Price the tail, not the median** (one 20-problem run: two problems, 43% of spend). Step down one tier at a time vs eval, reset to tier-default effort, re-sweep; switch between conversations. Two models win only as **advisor** (consult rate fragile) or **orchestrator** (needs bulk). Detail: **`shared/cost-optimization-effort-model.md` § 2.7**.

## Step 3: Apply, measure, keep or revert - one lever at a time

**Open `shared/cost-optimization-validation.md`.** Shortlist decides inclusion/eval budget; **apply in § 2 order**, each lever **its own diff**, vs the previous kept configuration (baseline first only). Saving money while giving back accuracy: revert, record why. No eval on a path: free win cost-only, said so; tradeoff unapplied. **Ask for the measurement budget once.** **Never keep/revert on a one-case swing** (~50 cases, >=5 trials/config for cutover; smaller OK per-lever with repeats; caching needs a warm cache, measure from second request). **No outcome check**: free wins cost-only, tradeoffs unapplied proposals, spot-check gates free wins only, cost-only effort sweep still worth offering, never invent a grader; offer the **minimal eval** (~20-30 frozen requests, cheapest judgment, runner recording output + `usage`). Shadow-run before cutover, keep the eval after, confirm savings where attributable; take the Pareto frontier of score vs cost per task.

## Workload shape -> lever

| Where the cost is | Reach for | Skip / watch out when |
|---|---|---|
| Same prefix re-billed every call | Caching: auto first, explicit static breakpoint if conversations share it; 1-hour TTL/keep-alive past five-minute gaps (§ 2.1) | Dynamic content above breakpoint - move to user turn. Healthy cache: nothing needed; batch misses aren't breakers; 1-hour TTL won't reach hours-apart calls |
| Large reference document every prompt | Behind a tool or skill | Most calls need most of it, or eval misses hinge on rules now fetched |
| Many/heavy tool schemas | Tool search, `defer_loading` | Under ~10K schema tokens - search is overhead |
| Images, PDFs, large files | Downscale; Files API + code execution | Nothing to extract/compute - sandbox only adds tokens |
| Unbounded user input | Token-counting gate | |
| Bulky results, long loop | Server-side editing/compaction; client prune gated on preserved-thinking (§ 2.3) | Short loops, content still needed; edits break cache (and thinking, where checked) |
| One bulky self-contained step | Subagent, optionally cheaper | Decider needs the intermediates to judge |
| Long visible responses | Output shape + example; `max_tokens` backstop; sentinel | |
| Thinking/tool calls dominate, eval headroom | Lower `effort`; newer model in tier (§ 2.7); then drop tier, re-sweep | Always a capability trade - one notch at a time vs eval |
| Routine cases, few hard | Advisor on a cheaper driver | No cheap signal to gate the consult |
| No one waiting | Batch API; flatten tool loop by pre-fetching | A user waits, or flattening changes reasoning |

## Step 4: Deliverables

1. **Cost profile and plan**: Step 0 assumptions, Step 1 profile, chosen levers with measured expectations, skipped levers and why (no re-litigation). Shortlist labeled ranked by savings ceiling, not application order.
2. **The changes**: one diff per lever - applied and measured (expected vs measured cost per task, pass rate held or not) where runs were approved; proposals with expected savings and published quality cost where not, or where a tradeoff still needs an eval. Nothing cleared the floor: "no changes recommended" - a successful outcome, said plainly, no manufactured lever.

**Report skeleton** (order/columns required, rest flexible): Scope / quality bar / baseline / platform / pages fetched with dates; Token profile; Ranked shortlist (`Lever | Type (free win / tradeoff) | Savings ceiling | Data source (measured / usage logs / code estimate)`, ceiling in the supported unit tier, captioned "ranked by savings ceiling, not application order"); Proposed changes in § 2 order, each tagged *applied and measured* / *proposed* / *needs an eval*; Levers skipped and why (including platform availability); Next step / approvals needed.

## Sources and live references

Measured results: two sources below (Admin API facts a third); fetch cookbook/Admin docs for full write-ups/schemas when needed.

- **Optimizing for cost and intelligence** - Cost Optimization URL in `shared/live-sources.md`.
- Cookbook **Cost optimization on the Claude API** (`https://platform.claude.com/cookbook/cost-optimization-cost-optimization`) - runnable worked example.
- **Usage and Cost Admin API** docs - URL in `shared/live-sources.md`, endpoint schemas linked from it.
- Per-model prices: **Pricing** URL in `shared/live-sources.md`, never remembered rates.
- **Preserved thinking** page (URL in § 2.1's detail file) - required for any history/`system`/`tools` lever.

## Detail Files

- `shared/cost-optimization-profiling.md` - Step 1: Admin API endpoints/splits/caveats, code-estimate checklist, `response.usage` logs, cache-hit estimation, ceiling sizing. Open with `muse.read` when profiling or ranking.
- `shared/cost-optimization-caching-input.md` - § 2.1-2.2 in full: breakpoints/TTL, breaker audit, preserved thinking, verifying hits, diagnostics, cache probe; every input sub-lever with skip-when. Open with `muse.read` when caching/input is shortlisted, before diffs.
- `shared/cost-optimization-loops-output-batch.md` - § 2.3-2.5 in full: editing, compaction, gated pruning, subagents; `max_tokens`/output shaping; batch mechanics/flattening. Open with `muse.read` when those levers are shortlisted.
- `shared/cost-optimization-effort-model.md` - § 2.6-2.7 in full: sweep mechanics/expectations, re-run-failures, time/budgets; upgrade-first, pricing the tail, stepping down, advisor/orchestrator. Open with `muse.read` when effort/budgets/model is shortlisted.
- `shared/cost-optimization-validation.md` - Step 3 in full: one-lever diffs, measurement budget, noise/warm-cache rules, shadow-run/confirmation, no-eval endgame, minimal eval. Open with `muse.read` when applying/validating, or with no outcome check.
