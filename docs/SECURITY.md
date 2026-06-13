# Security

Controlled Code Assistant is designed around explicit local control.

## API Keys

- API keys are stored locally using IDE secure storage.
- JetBrains uses the IDE password safe.
- VS Code uses SecretStorage.
- JetBrains provider profiles store API keys separately per profile.
- Local provider profiles can be configured without an API key.
- API keys must never be committed.
- The repository ignores common secret file patterns, but users remain
  responsible for not adding secrets to source control.

## Code Sent To Providers

Selected code is sent to the configured model provider. Nearby context may also
be sent when the user enables it in settings.

No whole-repository context is sent by default.

## No Telemetry In v1

The MVP does not collect telemetry, analytics, or usage events.

## No Autonomous Shell Execution

The assistant does not execute shell commands and does not run user code.

## No Automatic Code Application

AI output is shown as a diff preview before it can be applied. The user must
review and accept changes. Rejected changes are not written to the editor.

## No Hidden Background Changes

The assistant does not perform background repository edits. It only proposes a
replacement for the active selection involved in the command.

## User Review Required

The model can be wrong. Users must review generated code for correctness,
security, licensing, style, and performance before accepting a change.
