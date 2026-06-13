# Controlled Code Assistant

Controlled Code Assistant is a developer-controlled AI coding assistant for IDEs.
It helps transform selected code while keeping the programmer in charge of every
change.

It targets JetBrains IDEs first and includes a matching VS Code extension so the
same selection-first workflow can be used in both environments.

## What It Is

- A lightweight IDE assistant for small, reviewable code transformations.
- A selection-first workflow for rewriting selected code, implementing
  pseudocode, and generating function bodies.
- A token-efficient integration that sends minimal context by default.
- A preview-first editor tool: AI edits, developer decides.

## What It Is Not

- Not a fully autonomous coding agent.
- Not a multi-file planning system.
- Not a terminal runner.
- Not a backend service.
- Not a telemetry collector.
- Not a tool that silently applies changes.

## Features

- Rewrite selected code with a short instruction.
- Implement selected pseudocode.
- Generate a selected function body.
- Use DeepSeek by default through an OpenAI-compatible chat completion request.
- Configure provider profiles, model, base URL, endpoint path, temperature,
  token limit, caching mode, and nearby-context usage.
- Use hosted APIs with secure API keys or local OpenAI-compatible APIs without
  an API key.
- Preview diffs before applying any replacement.
- Store API keys in IDE secure storage.
- Share prompt contracts between JetBrains and VS Code implementations.

## Screenshots

Screenshots are not included in the MVP repository yet.

- JetBrains diff preview: placeholder.
- VS Code diff preview: placeholder.
- Settings UI: placeholder.

## Safety Principles

- AI edits, developer decides.
- Never auto-apply changes without preview.
- Work on selected code by default.
- Use minimal context by default.
- Do not perform autonomous multi-file changes in v1.
- Do not execute terminal commands from the assistant.
- Do not make hidden background changes.
- Do not commit API keys.

## Configure DeepSeek

The default provider is DeepSeek.

Default model:

```text
deepseek-v4-flash
```

Default base URL:

```text
https://api.deepseek.com
```

### JetBrains API Key

Open `Settings | Tools | Controlled Code Assistant`, then select or create a
provider profile. API keys are stored per profile with the JetBrains password
safe, not in the project. Local OpenAI-compatible providers can disable
`Requires API key`.

Prompt caching is provider-specific. DeepSeek context caching is automatic and
cache hit/miss tokens are tracked when returned by the API. Other compatible
providers can use `prompt_cache_key` or `cache_prompt=true` when supported.

### VS Code API Key

Run the command:

```text
Controlled Code Assistant: Set DeepSeek API Key
```

The key is stored with VS Code SecretStorage.

## JetBrains Local Development

Requirements:

- JDK 17 or newer.
- Internet access for the first Gradle dependency download.

Commands:

```bash
cd jetbrains
./gradlew runIde
./gradlew buildPlugin
```

If `./gradlew` is not present, use a local Gradle installation once:

```bash
cd jetbrains
gradle wrapper
./gradlew runIde
```

## VS Code Local Development

Requirements:

- Node.js 20 or newer.
- npm.

Commands:

```bash
cd vscode
npm install
npm run compile
npm test
```

To run the extension, open the `vscode/` folder in VS Code and start the
extension host from the debugger.

## Development Commands

JetBrains:

```bash
cd jetbrains
./gradlew test
./gradlew buildPlugin
```

VS Code:

```bash
cd vscode
npm install
npm run compile
npm test
```

Evals:

```bash
cd evals
python3 run_eval.py
```

## Roadmap

- Improve language-aware nearby context.
- Add more tests around diff and replacement edge cases.
- Add optional provider configuration beyond DeepSeek-compatible APIs.
- Add extension packaging instructions.
- Add screenshots and short demo recordings.
- Explore opt-in repository symbols without enabling autonomous multi-file edits.

## Contributing

Contributions are welcome when they preserve the project boundaries:

- Keep changes explicit and reviewable.
- Do not introduce autonomous agent behavior.
- Do not add terminal execution by the AI.
- Do not add telemetry without a clear proposal and explicit opt-in.
- Do not commit secrets or test fixtures containing private code.
- Prefer boring, readable code over clever abstractions.
