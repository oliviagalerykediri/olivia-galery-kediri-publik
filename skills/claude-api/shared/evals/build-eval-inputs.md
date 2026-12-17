# Sourcing and presenting inputs (build-eval Step 1 detail)

Detail for `build-eval.md` Step 1. Read it when sourcing the input set and when presenting it for sign-off.

## Where realistic inputs come from

Work down this list and use the first source that's available and that the user is comfortable using:

1. **Production transcripts or logs.** The highest-fidelity source. Ask where they live (Datadog, a database, S3, a logging endpoint) and whether you can pull a sample. Before you pull anything, confirm the source is **usable in practice**, not just available right now: *Is there a retention policy that will force you to delete this data? Does it contain PII that can't sit in a repo?* An eval built on data the user can't keep is an eval they can't re-run next quarter — that's worse than a synthetic one they can. If either answer is yes, three options: store only the **identifiers** in the repo and have the runner fetch the real inputs at eval time (nothing sensitive ever lands on disk); have the user pull and anonymize a sample themselves; or rewrite each real input into a synthetic one that preserves the shape and difficulty but replaces the identifying content (show the user the rewrites before using them).
2. **Bug reports, support tickets, or "this went wrong" examples.** Often the most valuable inputs are the ones someone complained about. Ask if there's a channel or tracker where these collect.
3. **Hand-written by the user.** Ask them for five to ten examples off the top of their head. These are usually skewed toward what's salient to them rather than what's frequent, so treat them as a seed, not the whole set.
4. **Synthesized by you from the codebase.** Read the system prompt, the tool descriptions, and any docs or tests, and generate candidate inputs that exercise the flow. This is the lowest-fidelity option — make that clear to the user, and don't do it cold: first get three to five real examples from them (source 3) plus a sentence on what makes a case *hard* in this domain, then synthesize variations of those rather than inventing from the prompt alone. Evals synthesized with nothing real to anchor on come out simplistic, and steering them afterwards costs the user more than writing cases would have.

## How many inputs

Aim for somewhere between fifteen and a hundred inputs for a first eval. Fewer than fifteen and a single flaky case swings the score; well past a hundred and the user won't actually review them all, which defeats the point of the sign-off — for a big set, have them read a stratified sample and lean on `eval-audit.md` §1's programmatic checks for the rest. You can always grow the set later.

One caveat: if the user already knows they'll want to **hill-climb** on this eval afterwards, size the set against the change they hope to detect, not just against reviewability — `eval-audit.md` §5 has the arithmetic (noise floor ~ `1/sqrt(n·reps)` for a pass-rate; 25 cases × 2 reps is about ±14 points). Show them that number next to the improvement they'd act on, and budget cases and reps together now: fifty-plus inputs with a random held-out slice, or fewer inputs with more reps, are two routes to the same resolution. Finding out after several paid rounds that the eval couldn't have seen the win is the expensive way.

## Presenting the inputs for sign-off

Default to a markdown file — a table (`id`, `tags`, `expected`, path of any attached file) followed by one section per case with the input text in a fenced block whose fence is longer than any run of backticks in that text (so a line of backticks in a case cannot close it) — and point the user at it; or, if the cases are already in the Step 3 row shape, run the report builder on them and hand over `report.html`. **Prefer whatever the user already uses to look at prompts and transcripts** — if they have an existing viewer, a notebook they like, or a markdown convention, put the inputs there instead. Match their workflow; the point is that they actually read them.

Don't author an ad-hoc HTML page for this: the inputs are sourced from transcripts, tickets and logs, so their text is untrusted, and interpolating it into HTML you wrote yourself is how a `<script>` in a support ticket ends up running in the reviewer's browser. The report builder is the one HTML surface for this content — it escapes, sanitizes and sandboxes case text — so route through it or stay in markdown.

If you need the user to label or classify a specific case, quote the relevant lines of that case directly in your question — don't send them hunting for "case 17."
