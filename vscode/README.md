# Controlled Code Assistant VS Code Extension

This extension provides selection-first AI code transformations for VS Code.
It never applies AI output without a diff preview and explicit acceptance.

## Commands

- `controlledCodeAssistant.rewriteSelection`
- `controlledCodeAssistant.implementPseudocode`
- `controlledCodeAssistant.generateFunctionBody`
- `controlledCodeAssistant.setApiKey`

## Development

```bash
npm install
npm run compile
npm test
```

Open this folder in VS Code and start an extension host session to run locally.

## Configuration Defaults

```json
{
  "controlledCodeAssistant.model": "deepseek-v4-flash",
  "controlledCodeAssistant.baseUrl": "https://api.deepseek.com",
  "controlledCodeAssistant.temperature": 0.1,
  "controlledCodeAssistant.maxOutputTokens": 2048,
  "controlledCodeAssistant.includeNearbyContext": true
}
```

The DeepSeek API key is stored in SecretStorage by running:

```text
Controlled Code Assistant: Set DeepSeek API Key
```
