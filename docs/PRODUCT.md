# Product

Controlled Code Assistant is not a fully autonomous coding agent.
It is a lightweight IDE assistant for small, reviewable code transformations.

The product exists for developers who want AI assistance without surrendering
control of the edit loop. The assistant works on selected code, asks for a
small instruction when needed, proposes replacement text, and waits for the
developer to review a diff before anything changes in the editor.

## Positioning

Controlled Code Assistant is built around a simple contract:

- The developer selects code.
- The assistant proposes a replacement.
- The developer reviews the diff.
- The developer accepts or rejects the change.

This makes the tool useful for local transformations while avoiding the risk
profile of autonomous multi-file agents.

## Target Workflows

- Pseudocode to real code.
- Rewrite selected function.
- Generate function body from instruction.
- Keep developer mental model intact.
- Keep token usage low.

## Non-Goals For v1

- No autonomous planning.
- No multi-file editing.
- No shell execution.
- No background code modifications.
- No repository indexing by default.
- No backend server.
- No telemetry.

## User Promise

The assistant should feel like a controlled editor operation, not like a second
developer making changes behind the user's back.
