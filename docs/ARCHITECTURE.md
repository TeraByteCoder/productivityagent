# Architecture

Controlled Code Assistant has two IDE integrations and shared prompt contracts.
Both integrations use the same behavior:

1. Read the active editor selection.
2. Build a minimal request from selected code, file name, language, optional
   nearby context, and user instruction.
3. Send an OpenAI-compatible chat completion request to the configured provider.
4. Receive replacement code only.
5. Show a diff preview.
6. Apply only after explicit user acceptance.

## JetBrains Plugin

The JetBrains plugin is implemented in Java.

Main components:

- `actions`: IDE actions for rewrite, pseudocode implementation, and function
  body generation.
- `context`: selection-first context extraction from the active editor.
- `prompts`: prompt construction and prompt type definitions.
- `ai`: request/response models and the DeepSeek HTTP client.
- `settings`: persistent non-secret settings and secure API key storage.
- `ui`: instruction prompts, notifications, and diff preview.
- `write`: editor replacement using a write command so normal undo works.

The plugin uses the IntelliJ Platform Gradle Plugin 2.x style and is intended
to be built locally without marketplace publishing credentials.

## VS Code Extension

The VS Code extension is implemented in TypeScript.

Main components:

- `commands`: command handlers for the three supported workflows.
- `context`: selection-first context extraction from the active editor.
- `prompts`: prompt construction and prompt type definitions.
- `ai`: request/response types and the DeepSeek HTTP client.
- `ui`: instruction input and diff preview.

The extension stores the API key in VS Code SecretStorage and exposes normal
configuration through VS Code settings.

## Shared Prompt Contract

Prompt templates live in `shared/prompts/`. They define the required inputs and
strict output contract for each workflow.

The system prompt is intentionally narrow:

```text
You are a code transformation engine.
You transform only the selected code.
Return only the replacement code.
Do not use markdown fences.
Do not explain the change unless explicitly asked.
Preserve existing behavior unless the user explicitly asks for a behavior change.
Prefer minimal, readable changes.
Do not modify code outside the selected region.
```

For v1, the provider is asked for replacement text only. IDE integrations own
diff generation and application.

## AI Provider Abstraction

Both integrations use a small `AiClient` abstraction. The default implementation
targets DeepSeek with an OpenAI-compatible chat completion request shape.

The JetBrains integration supports provider profiles. A profile contains a
display name, base URL, endpoint path, model, API-key requirement, prompt-cache
mode, and cache key. API keys are stored separately in secure storage per
profile.

The model and base URL are configurable. The default model is:

```text
deepseek-v4-flash
```

Prompt caching is provider-specific. DeepSeek context caching is automatic.
Other compatible providers can optionally receive `prompt_cache_key` or
`cache_prompt=true` when the selected profile enables those modes.

## Selection-First Context Builder

The context builder uses selected code as the primary input. Nearby context can
be included when enabled, but whole-repository context is not sent by default.

This keeps requests smaller, easier to reason about, and less likely to expose
unrelated source code.

## Diff-Before-Apply Workflow

The AI response is never applied directly. The IDE integration creates a diff
between the selected text and the proposed replacement. Only explicit user
acceptance triggers editor replacement.

JetBrains replacements run inside a write command. VS Code replacements run
inside a workspace edit on the active editor selection.
