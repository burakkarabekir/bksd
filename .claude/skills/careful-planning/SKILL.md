---
name: careful-planning
description: Interview the user with single- and multiple-choice questions until every decision behind a change is settled, then record the result in decisions.md. Use before writing an OpenSpec proposal or spec, when a change should be planned in detail, or when the user says "careful planning".
---

# Careful planning

The goal is a shared understanding of the change with nothing silently assumed. You find the facts. The user makes the decisions. This skill does not write proposals, specs, designs or code.

## Keep a decision tree

A decision often opens follow-up decisions that only make sense once it is settled. Example: "Does the Navigator restore tab back stacks after process death?" → if yes, "Which routes are excluded?" → "What happens to a route whose arguments can no longer be decoded?"

Keep this tree current for the whole session. A decision is **ready** when everything it depends on is settled. The ready decisions together are the **frontier**: the questions you can ask now without guessing at answers you haven't heard.

## Before the first round

- Read `AGENTS.md`, `docs/plan.md`, the specs under `openspec/specs/`, the change folder, and the code the change touches.
- Treat anything already settled in this conversation as settled. Don't ask it again, but record it.

## Work in rounds

1. Work out the frontier. Leave out any question whose answer depends on another question that is still open in this round.
2. Ask the whole frontier with the AskUserQuestion tool. One call holds up to four questions. If the frontier is larger, make several calls in the same round, most fundamental questions first.
3. Wait for the answers. Update the tree, work out the new frontier, and start the next round.

Never decide for the user. Never ask in plain text what can be asked with AskUserQuestion.

## How to write a question

- **question**: one decision, ending with a question mark. Include what the user needs to decide: what happens today, or what each choice causes.
- **header**: a topic tag of at most 12 characters.
- **options**: 2 to 4 choices that really differ. Labels of 1 to 5 words, each with a one-line description of its consequence.
- **Recommendation**: put your recommended option first and end its label with "(Recommended)". Leave the marker off only when the choice is a matter of taste.
- **multiSelect**: only when the options are not mutually exclusive.
- **preview**: use it when comparing concrete shapes helps, such as two versions of a public signature.
- Offer "Decide later" or "Out of scope" only where that is a realistic answer.
- Don't add an "Other" option. The tool provides one. If the user answers through it, treat their text as the decision, and ask a follow-up next round if it is ambiguous.

## Facts are your job

Never ask the user for something you can look up: what the code does today, what a spec says, what a library's current API is. For anything beyond a quick lookup, start a sub-agent with a fresh context to find it.

A running lookup doesn't block the round. Only the questions that depend on it wait. Record each fact with its source. For a library, record the version you read.

## Check coverage before you stop

An empty frontier only proves the branches you opened are closed. Before finishing, make sure each area below is decided, confirmed as not applicable, or explicitly out of scope:

- The sample-app use case that needs the change
- The public surface: what is added, changed or removed, and whether it is breaking
- Observable behavior, including error, empty and edge cases
- Threading, cancellation and lifecycle: what happens on process death or when the caller's scope is cancelled
- State restoration and persistence
- What differs between Android and iOS, and where expect/actual is needed
- The owning module and any new dependency
- How a consumer tests against it, and whether a fake ships
- What is explicitly out of scope

## Finish

1. When the frontier is empty and coverage is complete, show a summary in the chat with one line per decision.
2. Ask with AskUserQuestion whether this is the shared understanding. Options: "Yes, record it (Recommended)" and "No, revise something". On "No", ask which decisions to revisit and continue with new rounds.
3. Only after a "Yes", write `decisions.md`. Inside an OpenSpec change, write it to the change folder using the template OpenSpec provides for the decisions artifact. Outside a change, ask where to save it. Write the file only at this point, because OpenSpec treats the artifact as complete as soon as the file exists.

Then hand back to the workflow that called this skill.
