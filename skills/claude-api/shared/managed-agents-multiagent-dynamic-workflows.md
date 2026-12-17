# Managed Agents — Dynamic Workflows Detail

Detail for `shared/managed-agents-multiagent.md` § Dynamic workflows. Open when configuring the `multiagent_20261001` type beyond the basics, following a run, reading its plan, interrupting it, or handling budget/archive/limit edge cases. Thread endpoints are in `shared/managed-agents-multiagent-threads-advisor.md` § Threads; “Not for one question at a time” is in the main document.

## TypeScript and `ant apply`

```typescript
const agent = await client.beta.agents.create({
  name: "Contract Reviewer",
  model: "claude-opus-5-5",
  system: "You review contracts. When you're asked to review more than a few contracts, start a workflow run that reads them in parallel and combines the findings. Review one or two contracts yourself, without a run.",
  tools: [{ type: "agent_toolset_20260401" }],
  multiagent: { type: "multiagent_20261001", workflows: { type: "enabled" } },
});
```

In an `ant apply` agent file, the same `multiagent` block goes in the YAML frontmatter.

## Shaping a run from the system prompt

**The system prompt can also shape how a run does the work.** The agent writes the plan from what its prompt says, so add lines like these when the job calls for them, worded for the agent's domain:
- **A second look, when a miss is costly** (the user stresses accuracy or completeness, or the job is a review, an audit or research): "In a run, use one agent per contract. Then have a second agent review every contract, not only the flagged ones, and look for what the first one missed. Anything that fails review is redone and reviewed again." Reading in parallel and combining gives speed and coverage; the review of every item is what raises quality. It also adds about one more agent per item: say so in your closing reply, and past about 500 items have each agent take several, so that the run stays under its limit of 1,000 (§ Limits). Leave it out when the user wants the job cheap or fast. This is about the items of a run: it doesn't change "Not for one question at a time" in the main document.
- **When an agent fails:** "One agent failing must not fail the run. List a contract whose agent failed as not covered."
- **The date and time:** a run's agents don't know them. "Take the current time inside the workflow and give the date and time to every agent." Today the plan can read the clock (in UTC; the API doesn't promise it), so this works for an agent that has no `bash`.
- **A time limit:** "Give the run a one-hour time limit." Only the agent can set a run's lifetime (§ Limits), and the default is 24 hours, so ask for a few times what the work should take.

## Update, off, and budget rules
- **Updating:** an `agents.update()` that sends the `multiagent_20261001` type to an agent that already has it is merged into the stored block, level by level. Every object you send needs its `type`. A key you omit keeps its stored value. A key you send as `null` goes back to its default, and so does every key inside it. A `predefined_agents` list you send replaces the stored list. A member you send with a `type` other than the stored one (`disabled` to `enabled`, say) is replaced whole, so send its `inline_agents` and `predefined_agents` with it. An update that leaves `multiagent` out keeps it all. Sent to an agent that has the `coordinator` type, the update replaces the whole block, so send the roster again as `subagents.predefined_agents` and the advisor as `advisor`.
- **Turning it off:** send `workflows: {"type": "disabled"}` in an `agents.update()`; it stays off until an update turns it on again. Don't send `workflows: null`: `null` puts a member back to its default, and the default for `workflows` is enabled. For a roster only, switch to the `coordinator` type: a change of type replaces the whole block, so send the roster as `agents`, with any advisor as an entry in it.
- **Existing sessions** copy the setting at create; changing the agent later doesn't change them.
- **An agent with `multiagent` set (either type) can't be rostered** by another agent, or listed in another agent's `workflows.predefined_agents`.
- **An agent with a custom tool named `ant__...` accepts only an update that sends `tools` with no `ant__` name** - rename or remove the tool in the update that turns workflows on. A new session whose agent (after any overrides), or an agent in its roster or in `workflows.predefined_agents`, has such a tool is refused with a 400; existing sessions go on.
- **Budget:** set a session budget when you create the session to cap its spend, runs included - you can't add one to an existing session (`shared/managed-agents-core.md` § Session budgets). Runs pause when the session reaches the budget, and runs the budget paused resume when you raise or remove it.

## Following a run

You follow a run through its events; you don't see the plan itself or the agent's calls that start and manage runs. These events appear on the primary thread's stream, and listing the session's events returns them too. They have no webhooks.

| Event | Payload highlights |
|---|---|
| `workflow_run.created` | `workflow_run_id` (starts with `wrun_`), the run's `name` (written by the model, or assigned by the server) and `description` (`null` when the plan gives none), `phases` (the plan's declared phases, each with an `id`, a `name` and a `description`); a status event follows |
| `workflow_run.status_running` | `workflow_run_id` - the run is running; sent when the run starts to execute, which can be a while after `created`, and again on each resume after a pause at the budget (a resume after an interrupt might not send it; a run that is idle from the start might get `workflow_run.status_idle` first) |
| `workflow_run.status_idle` | `workflow_run_id` - the run was paused, for example at the session budget (the state's name is `idle`); the event doesn't say why, and a pause after an interrupt might not send it |
| `workflow_run.status_ended` | `workflow_run_id`, `result` (a union on `type`: `{"type": "completed"}`, `{"type": "error", "error": {"type": ..., "message": ...}}`, or `{"type": "stopped"}`) - always the run's last status event |
| `workflow_run.error` | `workflow_run_id` (`null` when no run was created), `error` (`type` and `message`, the same fields as `result.error`) - reports a run's error, or a start the server refused. A start at the limit of open runs (10 by default) is refused with `error.type` `max_workflow_runs_error`, which appears only on this event, with `workflow_run_id` `null`. A run that ends with `result.type: "error"` sends this event first, with the same error, and then `workflow_run.status_ended`; keep tracking the run until `status_ended` arrives |
| `workflow_run.phase_started` | `workflow_run_id`, `workflow_run_phase_id` (today always a phase's `id` in `phases`; the event has no name, so look it up there, and fall back to the id) |
| `workflow_run.phase_ended` | `workflow_run_id`, `workflow_run_phase_id`, `phase_started_id` |

- **Switch on `result.type` first:** `result.type` is `completed` when the plan finished (not a sign the work passed), `stopped` when the agent stopped the run or the session was archived (the event doesn't say which), and `error` when the run couldn't finish. The set of `result.type` values can grow, so treat an unknown one as a run that ended some other way. Only an `error` result has `result.error`, with a `type` and a `message` (a short server-written sentence with no content from the run, safe to log); `status_ended` has no top-level `error` field. `result.error.type` is `timeout_error` when the run's lifetime passed, `program_error` when the plan failed (its code failed, it let a failure on one of its threads (or in creating one) end the run, or it broke a rule for plans other than a limit), `thread_limit_error` when the run went over its thread limit (§ Limits), and `unknown_error` when the server couldn't continue the run, the run went over one of the server's further limits on a plan, or the session terminated on an unrecoverable error; it can gain new values, so treat an unrecognized one as a generic failure (`result.type` is still `"error"`). A failure of something the session depends on (the model, an MCP server, credentials) comes as `session.error` on the failing thread's stream and doesn't end a run by itself; but if it makes one of the run's threads fail and the plan lets that end the run, the run ends with `program_error`, so `program_error` doesn't say whether the plan's own code or a dependency failed.
- **Phases:** `phases` lists the phases the plan declares, and is empty when it declares none. Today the list has all of a run's phases and they run one at a time, in the list's order, each at most once - but the API doesn't promise that, so match a phase's end to its start by `phase_started_id`, not by position, and accept more than one open phase, a started phase that isn't in the list, and listed phases that never start, even in a run that completes (nothing is sent for those). What is promised: every phase that starts also ends, and a phase still open when the run ends gets its `phase_ended` before the run's `workflow_run.status_ended` (after an archive, both are on the event list only). Tell phases apart by `id`, not `name` - names aren't guaranteed unique. Phase events say which phase is open, not whether its work finished; the run's end event says how the run ended.
- **The run's end reaches the agent off the stream.** After `workflow_run.status_ended`, the server sends the agent an *ending notice* and the agent takes a turn on it; that notice is not an event on any stream, so don't wait for an `agent.thread_message_received` from the run.
- **A run's threads:** the server creates session threads for the run as its plan needs them; you can list, read, and stream each one like any child thread (`shared/managed-agents-multiagent-threads-advisor.md` § Threads) but can't send input to it or interrupt it by its ID (to stop a run's threads, ask the agent to stop the run - § Interrupting with runs open). Its `type` is the ordinary `session_thread`. It carries the run's `workflow_run_id`, as does the `session.thread_created` that announces it, so you can group a run's threads. On every other thread, and on the `session.thread_created` that announces it, `workflow_run_id` is `null`. For an agent listed in `workflows.predefined_agents`, its `agent` is that agent's snapshot, as on a roster agent's thread, so only `workflow_run_id` tells it from a delegated thread. For an agent the plan defines (an inline agent), its `agent` has `type: "inline"` and shows the `name`, `description`, and `system` the plan gave it; its other fields are what that agent runs with (see "What run agents get" in the main document); it has no `id`, `version`, or `multiagent`. No event records the thread's result to the plan; its `session.thread_status_terminated`, on the primary stream, tells you the thread is done (not whether it returned a result; a run's thread whose status is `idle` can still continue). Its lifecycle events (`session.thread_created` and the `session.thread_status_*` events, but not the message events) are cross-posted to the primary thread and its thread webhooks are sent, as for any child thread - so tell a run thread's status events from the primary thread's by `session_thread_id` - but a run's threads don't count toward the 25-child-thread limit. The server archives each thread no later than the end of its run, and can archive it as soon as it returns its result or the run finishes with it; if a thread is still running or waiting on your client when the server archives it (at the run's end or earlier), the server first stops it, and a call of that thread that still waits on you is void (§ While a run is open). An archived thread has status `terminated`; no need to archive a run's threads yourself, and while its run is open you can't (400 with `error.details.error_code: "workflow_run_open"`, unless the server has already archived the thread).
- **No endpoint lists runs.** After a reconnect, list the session's events with `types[]` set to `workflow_run.created` and `workflow_run.status_ended` to find the open ones; add `workflow_run.status_running` and `workflow_run.status_idle` to see which are idle (an open run's newest status event, once it has one, says running or idle; `status_running` doesn't mean a thread is at work, and a run paused after an interrupt might still show as running).

**When the work is done.** While a run is running the session stays `running` (no `session.status_idle` except one with `requires_action` when no thread is working and one waits on your client), but a paused run doesn't keep the session `running`, so the idle break gate in `shared/managed-agents-client-patterns.md` Pattern 5 can still fire with paused runs open - and a `retries_exhausted` idle (the agent gave up on an error) can come before or after it read a run's notice, and the idle itself doesn't say which: don't count it as done; if the session goes `running` again on its own, the agent is taking its turn on a notice, so wait for the next idle; otherwise treat it as a failed agent turn - send a `user.message` to let the agent go on, or read each run's result from its `workflow_run.status_ended`. After each run's `workflow_run.status_ended`, the agent takes a turn on the run's ending notice (the notice isn't an event, but the turn's events are; a run ended by the session being archived or terminated gets no notice and no turn - `session.status_terminated` follows instead). The session emits no `session.status_idle` with `stop_reason` `end_turn` until the agent has read the notice, so the work is done at the first such idle with no run open. `requires_action`, `budget_reached`, or `retries_exhausted` idles say nothing about the notice, and an idle your own request causes (an interrupt, for example) doesn't count: if a run ended since the last idle that counted, wait for the next one - after an interrupt, count only an idle that comes after your next `user.message` or `user.define_outcome`; otherwise treat it like any other idle. The agent can start another run in its turn, so check again. With an outcome defined, no evaluation starts while a run is running; the agent's turn on the run's ending notice can start one. A run your interrupt paused is still open, so the work isn't done while it's paused. A run that ends while the session is paused at its budget gets the agent's turn only after you raise or remove the budget.

**A loop that follows runs.** Open the stream, then send the message (`task`: the text of the request). Track each run from `workflow_run.created` to `workflow_run.status_ended`; a `workflow_run.error` is not the end of a run. Answer a custom tool call when it arrives; if the server refuses the answer (a 400), log it and go on. Stop at an idle with `end_turn` when no run is open, or when the session terminates. The loop keeps waiting at every other idle, so handle `budget_reached` and `retries_exhausted` in your own code (see "When the work is done").

```python
open_runs: set[str] = set()
with client.beta.sessions.events.stream(session.id) as stream:
    client.beta.sessions.events.send(
        session.id,
        events=[{"type": "user.message", "content": [{"type": "text", "text": task}]}],
    )
    for event in stream:
        match event.type:
            case "workflow_run.created":
                open_runs.add(event.workflow_run_id)
            case "workflow_run.status_ended":
                open_runs.discard(event.workflow_run_id)
                print(f"Run {event.workflow_run_id} ended: {event.result.type}")
            case "agent.custom_tool_use":
                # you write call_tool(): run the tool and return its result as text
                result = call_tool(event.name, event.input)
                try:
                    client.beta.sessions.events.send(
                        session.id,
                        events=[{
                            "type": "user.custom_tool_result",
                            "custom_tool_use_id": event.id,
                            "content": [{"type": "text", "text": result}],
                        }],
                    )
                except anthropic.BadRequestError as error:
                    # The server can refuse an answer that comes after it archived the call's thread.
                    print(f"Answer to {event.name} refused: {error.message}")
            case "session.status_idle":
                if not open_runs and event.stop_reason.type == "end_turn":
                    break
                # Any other idle: still waiting. Handle budget_reached and retries_exhausted here.
            case "session.status_terminated":
                break
```

```typescript
const openRuns = new Set<string>();
const stream = await client.beta.sessions.events.stream(session.id);
await client.beta.sessions.events.send(session.id, {
  events: [{ type: "user.message", content: [{ type: "text", text: task }] }],
});
loop: for await (const event of stream) {
  switch (event.type) {
    case "workflow_run.created":
      openRuns.add(event.workflow_run_id);
      break;
    case "workflow_run.status_ended":
      openRuns.delete(event.workflow_run_id);
      console.log(`Run ${event.workflow_run_id} ended: ${event.result.type}`);
      break;
    case "agent.custom_tool_use": {
      // you write callTool(): run the tool and return its result as text
      const result = await callTool(event.name, event.input);
      try {
        await client.beta.sessions.events.send(session.id, {
          events: [{
            type: "user.custom_tool_result",
            custom_tool_use_id: event.id,
            content: [{ type: "text", text: result }],
          }],
        });
      } catch (error) {
        if (!(error instanceof Anthropic.BadRequestError)) throw error;
        // The server can refuse an answer that comes after it archived the call's thread.
        console.log(`Answer to ${event.name} refused: ${error.message}`);
      }
      break;
    }
    case "session.status_idle":
      if (openRuns.size === 0 && event.stop_reason.type === "end_turn") break loop;
      // Any other idle: still waiting. Handle budget_reached and retries_exhausted here.
      break;
    case "session.status_terminated":
      break loop;
  }
}
```

## Reading the plan the agent wrote

The API returns the plan on no stream or endpoint. What you can read is the names and descriptions of the run and its phases (`workflow_run.created`) and what the plan gave each of its threads (for an agent the plan defined, the `system` on the thread's `agent`; and its first input, an `agent.thread_message_received` on that thread's own stream). To read the plan itself (the docs call it the workflow, a script that the agent writes), ask the agent. That is a paid turn in the user's session: tell the user so and get their approval first, unless an approval they have already given covers it. Then, when the work is done (above), send this `user.message` yourself (don't build it into their program unless they ask):

```text
Print the workflow that you started the run with, word for word, in one code block. Do not start another run.
```

The agent writes it out again from its own context, so it is the agent's copy, not a record: say so to the user, and check the phase names in it against that run's `workflow_run.created` (which cuts names to 64 characters). After an `agent.thread_context_compacted` on the primary thread it may no longer have the plan. Never have the agent run the work again to get it: a new run has a new plan. If you can't get the plan (for example: the user declines, no run yet, a run is still open, the session is archived, the agent no longer has it, or the names don't match), say so and work from the events and the threads.

**Read the plan before you propose a change** whenever you are helping the user improve a run's quality, cost or speed. Offer to read it too, unasked, after the first run that follows a change to the agent's system prompt, when no thread is created while a phase is open, and when results differ from run to run. Otherwise you don't need it: not to follow a run, nor to report its result or cost.

In the plan, look for: a phase that depends on a list that can be empty; how the prompts it writes for its agents define words like "passed" or "confirmed"; values that one phase returns and no later phase uses or checks; and agents meant to judge independently whose prompts don't keep them from each other's files (a run's threads share the session's container and files). If a rule must reach every agent, have the system prompt say "state this to every agent word for word", then search the plan for the rule's words.

## Interrupting with runs open

A `user.interrupt` with no `session_thread_id`, or naming the primary thread, stops the agent's turn. It ends no run; no event you send ends a run, and naming one of a run's threads is a 400. The session's runs might pause or keep running, and their events might not show which. A paused run's lifetime might keep passing, so the run can end with `timeout_error`.
- **Waiting tool calls:** after the interrupt, a run thread's tool call might still wait on your client. Answer each one. To cancel a call that asks for confirmation, deny it. To cancel a custom tool call, send a result with `is_error` set to `true` and a text in `content` that says why. While the session is `idle` with `requires_action`, a `user.message` returns 400, so answer the calls first.
- **To stop the runs,** send a `user.message` asking the agent to stop its runs. A stopped run ends with `result.type: "stopped"`.
- **To continue,** send a `user.message` asking the agent to continue its runs. After an interrupt, the runs might wait for this message. If the session is `idle` with `budget_reached`, raise or remove the budget first.
- **Run results:** a run that ends after the interrupt still sends `workflow_run.status_ended`. The agent's turn on its ending notice might not come: send a `user.message`, or read `result` yourself.

## While a run is open

- **Session status:** a run that is running keeps the session `running`, even while none of its threads is working, and no `session.status_idle` arrives except one with `requires_action` (no thread working, one waiting on your client); after a run ends it usually stays `running` through the agent's turn on the notice (a `requires_action` or `retries_exhausted` idle can come first, and an interrupt or the budget can hold the notice). An idle run doesn't keep the session `running`, so with every open run idle the session can report `idle` - at the budget (`budget_reached`) or after an interrupt.
- **Archive and delete** might end the work of a run that is still open. While a run is open, the server might refuse either with a 400 (its `error.details.error_code` can be `"workflow_run_open"`), whatever status the session reports, or might accept it and end the run. So don't send either while you still want a run's work. To archive or delete, first ask the agent to stop its runs, or wait for each run's `workflow_run.status_ended` (a paused run might not end by itself - § Interrupting with runs open); then send the request when the session is `idle`. If the server still refuses, a run is still open or the session is not yet `idle`: check both before you retry. An archive that is accepted ends each run still open with `result.type: "stopped"`; after an archive, a run's `workflow_run.status_ended`, and the `phase_ended` of a phase still open, are on the event list only. After a delete that is accepted, no `workflow_run` event reports the end of the session's runs.
- **Updating the session's `agent`** (`sessions.update()`) returns 400 with `workflow_run_open` while any run is open, paused or not; an interrupt doesn't clear this (it ends no run), so ask the agent to stop its runs, or wait for every run's `workflow_run.status_ended` (a paused run might not end by itself).
- **Tool calls from a run's threads** (a custom tool, a tool confirmation, or a sandbox tool on a self-hosted sandbox) appear on the primary thread's stream. Answer with the `tool_use_id` or `custom_tool_use_id` alone. The event's `session_thread_id` names the run's thread. While the run's other threads are working, the session stays `running` and sends no `session.status_idle`, so don't wait for a `requires_action` idle: act on the tool-use event itself (`agent.tool_use`, `agent.mcp_tool_use`, or `agent.custom_tool_use`) as it arrives. When the run finishes with a thread or ends, a call of that thread that still waits on you is void: the server writes no result for it and can refuse a later tool result with a 400. A tool confirmation that comes too late returns 200, which doesn't mean that the tool ran. After an interrupt the call might still wait on you (§ Interrupting with runs open).
- **Budget:** a run's model requests count toward the session's usage and budget; run events carry no usage figures, but each of the run's threads reports its own `usage`. At the budget every open run pauses and stays open, and each one not already idle gets a `workflow_run.status_idle` (a run that an in-flight model request starts during the pause might get `workflow_run.status_idle` as its first status event, with no `status_running` before it; a run can pause and resume more than once, its `status_running` and `workflow_run.status_idle` events alternating). Raise or remove the budget to resume the runs the budget paused (don't count on that resuming a run your interrupt paused; for those, send a `user.message` asking the agent to resume); each then gets a `workflow_run.status_running`, even one that had no thread at work, and the session reports `running` again unless a call waits on your client. If the session reports `budget_reached` and nothing paused at the budget is still waiting (no run or thread, and no unread ending notice; a notice your interrupt holds doesn't count), the update starts nothing: the session sends a new `session.status_idle` without `budget_reached`. `workflow_run.status_idle` doesn't say why the run is idle (the budget, or your interrupt): to tell whether the budget paused it, check the session's `stop_reason` for `budget_reached`; while it reports `requires_action` instead, look for a `session.thread_status_idle` with `stop_reason` `budget_reached` from one of the session's threads, or compare the session's `usage.list_cost` with its budget. A run that ends while paused gets `status_ended` with no `status_running` before it, so treat its end as the end of the pause too. An interrupt during the pause ends no run - the runs are already paused, so no second `workflow_run.status_idle` follows. A pause might not stop a run's lifetime from passing, so a run that stays paused can end with `timeout_error`.

## Limits

Server-set, not configurable: 64 threads working at once in one run today (the run creates no more until one finishes; the API doesn't promise this number); 1,000 threads over a run's life (a run that goes over the server's limit ends with `result.error.type: "thread_limit_error"`; the number of a run's threads might still pass 1,000, so don't treat 1,000 as a hard ceiling); a run lifetime of 24 hours by default, which a pause might not stop from passing (the agent can give a run a shorter lifetime; your code can't set it; a run that outlives it ends with `result.error.type: "timeout_error"`); 10 runs open at once per session by default, counting idle runs (a start at the limit is refused: the agent's tool call gets an error, no run is created, and a `workflow_run.error` with `workflow_run_id: null` and `error.type: "max_workflow_runs_error"` reports it; no limit on runs over a session's life). Run and phase names are cut to 64 characters and descriptions to 256. The server also limits plans in other ways. A plan the server refuses at the start gets a `workflow_run.error` and no run. After the start, going over one of these other limits ends the run with `result.error.type: "unknown_error"`, and a plan found to break a rule for plans other than a limit ends it with `result.error.type: "program_error"`, each after a `workflow_run.error`.
