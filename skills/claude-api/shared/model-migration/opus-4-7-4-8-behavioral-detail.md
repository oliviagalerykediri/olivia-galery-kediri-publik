# Opus 4.7 / 4.8 — capability and behavioral detail

Detail file for `opus-4-7-4-8.md` in this directory. Open it when re-tuning prompts after the breaking-change edits there: behavioral shifts, capability notes, and the exact prompt snippets for Opus 4.7 and Opus 4.8. Nothing here blocks a request; all of it is `[TUNE]`.

## Opus 4.7 capabilities

**High-resolution vision.** First Claude model with it: maximum **2576 pixels on the long edge** (up from 1568px on Opus 4.6 and prior), automatic — no beta header or opt-in. Coordinates map 1:1 to actual image pixels, so remove any scale-factor math. Gains are largest on computer use and screenshot/artifact/document understanding; low-level perception (pointing, measuring, counting) and natural-image bounding-box localization also improve.

Token cost: full-resolution images can use up to ~3× more image tokens (~4784 per image vs. the previous ~1,600 cap). Downsample client-side only if the extra fidelity is not needed — **do not add downsampling by default during a migration**; if unsure whether the pipeline needs the fidelity, ask the user. Re-baseline with `count_tokens()` on representative images before reacting to a cost shift.

**Computer use** works up to the 2576px / 3.75MP maximum. **1080p** balances performance and cost; **720p** or **1366×768** are lower-cost options with strong performance. Test per use case; `effort` also tunes behavior.

**Knowledge work.** Meaningful gains where the model visually verifies its own output — `.docx` redlining, `.pptx` editing, programmatic chart/figure analysis. If prompts carry scaffolding like *"double-check the slide layout before returning"*, try removing it and re-baselining.

**Memory.** Better at writing and using file-system-based memory (scratchpad, notes file, structured store across turns).

**User-facing progress updates** are more regular and higher-quality during long agentic traces. Remove scaffolding like *"After every 3 tool calls, summarize progress"*; if the updates are miscalibrated, describe what they should look like and give examples.

## Opus 4.7 behavioral shifts

Opus 4.7 is more steerable than 4.6, so small prompt nudges usually close these gaps.

**More literal instruction following**, particularly at lower effort: it will not silently generalize an instruction from one item to another or infer requests not made. Precision and less thrash; generally better for carefully tuned prompts, structured extraction, and predictable pipelines. Check for ambiguous or underspecified instructions that relied on 4.6 generalizing intent, and make them precise.

**Verbosity calibrates to task complexity** — shorter on simple lookups, much longer on open-ended analysis — rather than a fixed default. If the product depends on a length or style, tune explicitly:

> *"Provide concise, focused responses. Skip non-essential context, and keep examples minimal."*

Target the specific over-verbosity seen; positive examples of the desired concision beat negative instructions. Do **not** assume existing "be concise" instructions should be removed — test first.

**Tone** is more direct and opinionated, with less validation-forward phrasing and fewer emoji than 4.6's warmer style. If a warmer voice is wanted:

> *"Use a warm, collaborative tone. Acknowledge the user's framing before answering."*

**`effort` matters more than on any prior Opus**, respected more strictly especially at the low end. At `low`/`medium` it scopes work to what was asked; on moderate tasks at `low` there is under-thinking risk.

- Shallow reasoning on complex problems → raise `effort` to `high`/`xhigh` rather than prompting around it.
- `effort` must stay `low` for latency → add: *"This task involves multi-step reasoning. Think carefully through the problem before responding."*
- Adaptive-thinking triggering is steerable; if it thinks more often than wanted (can happen with large/complex system prompts): *"Thinking adds latency and should only be used when it will meaningfully improve answer quality - typically for problems that require multi-step reasoning. When in doubt, respond directly."*

**Uses tools less often by default**, reasoning more instead — better in most cases, but can drop tool-use rate where products rely on search/retrieval, function calling, or computer-use steps. Levers: raise `effort` (`high`/`xhigh` show substantially more tool usage), and prompt explicitly in tool descriptions or the system prompt about when and how to use each tool:

> *"When the answer depends on information not present in the conversation, you MUST call the `search` tool before answering - do not answer from prior knowledge."*

**Fewer subagents by default.** Give explicit spawn guidance, e.g. for a coding agent:

> *"Do NOT spawn a subagent for work you can complete directly in a single response (e.g. refactoring a function you can already see). Spawn multiple subagents in the same turn when fanning out across items or reading multiple files."*

**Design and frontend coding.** Stronger design instincts with a persistent default house style: warm cream/off-white backgrounds (around `#F4F1EA`), serif display type (Georgia, Fraunces, Playfair), italic word-accents, terracotta/amber accent — in slide decks as well as web UIs. Reads well for editorial, hospitality, and portfolio briefs; off for dashboards, dev tools, fintech, healthcare, or enterprise apps. Generic instructions ("don't use cream," "make it clean and minimal") tend to shift it to a different fixed palette rather than producing variety. Two approaches work reliably:

1. **Specify a concrete alternative** — exact hex values, typefaces, layout constraints; explicit specs are followed precisely.
2. **Propose options before building** (also the replacement if `temperature` was relied on for design variety):

   > *"Before building, propose 4 distinct visual directions tailored to this brief (each as: bg hex / accent hex / typeface - one-line rationale). Ask the user to pick one, then implement only that direction."*

Less anti-slop prompting is needed than on earlier models; this short nudge works alongside the above:

> *"NEVER use generic AI-generated aesthetics like overused font families (Inter, Roboto, Arial, system fonts), cliched color schemes (particularly purple gradients on white or dark backgrounds), predictable layouts and component patterns, and cookie-cutter design that lacks context-specific character. Use unique fonts, cohesive colors and themes, and animations for effects and micro-interactions."*

**Interactive coding products.** Token usage differs between autonomous single-turn agents and interactive multi-turn ones: 4.7 reasons more after user turns, improving long-horizon coherence and instruction following in long interactive sessions at higher token cost. For token efficiency use `effort: "xhigh"` or `"high"`, add autonomous features (e.g. an auto mode), reduce required human interactions, and specify task, intent, and constraints upfront in the first turn. Ambiguous prompts delivered progressively over many turns reduce both efficiency and sometimes performance.

**Code review.** Meaningfully better bug-finding (higher recall and precision), but a harness tuned for an earlier model may initially show *lower* recall — a harness effect, not a regression. Prompts like "only report high-severity issues," "be conservative," or "don't nitpick" are followed more faithfully: it investigates just as thoroughly, finds the bugs, then declines to report those below the stated bar. Precision rises; measured recall can fall. Recommended prompt:

> *"Report every issue you find, including ones you are uncertain about or consider low-severity. Do not filter for importance or confidence at this stage - a separate verification step will do that. Your goal here is coverage: it is better to surface a finding that later gets filtered out than to silently drop a bug. For each finding, include your confidence level and an estimated severity so a downstream filter can rank them."*

Usable without an actual second step, but moving confidence filtering out of the finding step often helps; if a verification/dedup/ranking stage exists, say the finding stage's job is coverage, not filtering. For single-pass self-filtering, be concrete about the bar instead of qualitative terms like "important" — e.g. *"report any bugs that could cause incorrect behavior, a test failure, or a misleading result; only omit nits like pure style or naming preferences."* Iterate against a subset of evals to validate recall or F1.

## Opus 4.8 capabilities

**Long-horizon agentic execution** — complex refactors and overnight coding runs completing without human correction. Give the full task specification up front in a single well-specified initial turn and run at `high` or `xhigh` effort. Its long-horizon coherence comes partly from reasoning more at each step; with a clear up-front goal, that planning often yields more efficient *and* more accurate output than prior models. Product surfaces: Claude Code `/goal`; Managed Agents (CMA) **Outcome** (`user.define_outcome` with a gradeable rubric, iterate → grade → revise loop) — see `shared/managed-agents-outcomes.md`.

**Effort is a dimension to test, not a fixed setting.** With a higher intelligence ceiling, start at `high` rather than reflexively reaching for `xhigh`; sweep `medium`/`high`/`xhigh` on your eval set, weighing intelligence ↔ latency ↔ cost per route. The tradeoff is not monotonic: higher effort up front often *reduces* turn count and total cost on agentic work, while `medium` sometimes matches in less time. Reserve `max` for extremely hard, latency-insensitive cases. The effort table in `opus-4-7-4-8.md` applies unchanged.

**Writing voice and clarity** — clearer, warmer, less hedged, fewer AI vocal tics, especially at higher effort; roughly the opposite of the 4.7 shift toward clipped directness. Re-evaluate style prompts added to counter 4.7's terseness or inject warmth before keeping them; they may now overcorrect. Also a stronger thought partner: more willing to push back, more likely to infer the right answer from context.

**Code review and debugging** — stronger real-bug finding and clearer explanations than 4.7, one-shot fixes where 4.7 needed more, and correctly identifying intermittent flakes rather than declaring "fixed" after one clean run. The 4.7 severity-filter caveat still applies: report everything, filter downstream (or review a second time) — see **Code review** above for the prompt.

## Opus 4.8 behavioral shifts

**Tool triggering is surface-dependent (search & knowledge).** With a system prompt present it is high-precision / low-recall: web search triggers slightly more often but runs fewer rounds per trigger, while knowledge-retrieval tools (Drive, project knowledge, connected files) trigger *less* often. It searches when confident search is needed and otherwise answers from context, which can lower research depth. Recover should-search rate with:

> ```
> <search_first>
> For questions where current information would change the answer (recent events, current roles or prices, version-specific behavior, or anything the user flags as time-sensitive) search before answering rather than answering from memory. For open-ended research requests, begin searching immediately; do not ask a scoping question first unless the request is genuinely ambiguous about what to research.
> </search_first>
> ```

**Under-utilization of subagents, memory, and custom tools.** Conservative about capabilities needing an explicit "decide to use this" step; won't reach for complex or expensive ones unless reasonably sure they're needed. Say *when* each applies, not just that it exists:

> *"Before any task longer than a few turns, check your memory file for relevant prior context and write new findings to it as you go. When a task fans out across independent items (many files to read, many tests to run, many candidates to check), delegate to subagents rather than iterating serially."*

The same lever works at the tool-description level: prescriptive descriptions stating *when* to call ("Call this when the user asks about current prices or recent events") give meaningful lift over descriptions stating only what the tool does. Put the trigger condition in each capability's own `description`.

**More user-facing narration** than 4.7 — more text between tool calls and longer end-of-task wrap-ups. Remove forced-progress scaffolding ("after every N tool calls..."); 4.8 does this on its own. If too verbose for a coding agent, a silence-default restores 4.7-like terseness with no quality loss:

> *"Default to silence between tool calls. Only write text when you find something, change direction, or hit a blocker - one sentence each. Do not narrate routine actions ('Now I'll...', 'Let me check...', 'Looking at...'). When done: one or two sentences on the outcome. Do not recap every file or test - the user has been following along."*

For knowledge-work deliverables, verbosity responds well to user-preference or user-turn instructions — expose a verbosity preference rather than hard-coding a length.

**More deliberate — asks more often.** Pauses on minor decisions it would previously make (variable name, default value, equivalent approaches) and often closes with "Want me to also...?" Preferred for high-stakes or unfamiliar codebases, annoying uncalibrated. Grant autonomy on the small stuff (in Claude Code testing this cut ask-rate by ~12 percentage points with no increase in over-reach):

> *"For minor choices (naming, formatting, default values, which approach among equivalents), pick a reasonable option and note it rather than asking. For scope changes or destructive actions, still ask first."*

**Verbose reasoning when thinking is disabled.** With `thinking: {type: "disabled"}`, longer reasoning explanations occasionally leak into the visible response. Simplest fix: leave adaptive thinking on, set explicitly — like 4.7, omitting `thinking` runs without thinking. If thinking must be off for latency or cost, scope it:

> *"Respond only with your final answer. Do not include exploratory reasoning, intermediate drafts, diffs you considered but rejected, or meta-commentary about your process."*
