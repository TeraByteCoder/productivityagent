import * as vscode from 'vscode';
import { DeepSeekClient } from '../ai/DeepSeekClient';
import { AiRequest, AssistantSettings } from '../ai/types';
import { ContextBuilder } from '../context/ContextBuilder';
import { PromptBuilder, systemPrompt } from '../prompts/PromptBuilder';
import { PromptType } from '../prompts/PromptType';
import { showDiffAndAskToApply } from '../ui/diffPreview';
import { askForInstruction } from '../ui/instructionInput';

const apiKeySecretName = 'controlledCodeAssistant.deepSeekApiKey';

interface SelectionCommandOptions {
  promptType: PromptType;
  instructionPrompt: string;
  requireInstruction: boolean;
}

export async function runSelectionCommand(
  extensionContext: vscode.ExtensionContext,
  options: SelectionCommandOptions,
): Promise<void> {
  const editor = vscode.window.activeTextEditor;
  if (!editor) {
    vscode.window.showErrorMessage('Open a file before running Controlled Code Assistant.');
    return;
  }

  const contextBuilder = new ContextBuilder();
  if (!contextBuilder.hasSelectedText(editor)) {
    vscode.window.showErrorMessage('Select code before running Controlled Code Assistant.');
    return;
  }

  const apiKey = await extensionContext.secrets.get(apiKeySecretName);
  if (!apiKey) {
    vscode.window.showErrorMessage('Set your DeepSeek API key before using Controlled Code Assistant.');
    return;
  }

  const instruction = await askForInstruction(options.instructionPrompt);
  if (instruction === undefined || (options.requireInstruction && instruction.trim().length === 0)) {
    vscode.window.showInformationMessage('No instruction provided. No changes were made.');
    return;
  }

  const settings = readSettings();
  const selection = editor.selection;
  const originalText = editor.document.getText(selection);
  const selectionContext = contextBuilder.build(editor, settings.includeNearbyContext);
  const userPrompt = new PromptBuilder().buildUserPrompt(options.promptType, selectionContext, instruction);
  const request: AiRequest = {
    model: settings.model,
    temperature: settings.temperature,
    maxOutputTokens: settings.maxOutputTokens,
    messages: [
      { role: 'system', content: systemPrompt },
      { role: 'user', content: userPrompt },
    ],
  };

  try {
    const client = new DeepSeekClient(settings.baseUrl);
    const response = await vscode.window.withProgress(
      {
        location: vscode.ProgressLocation.Notification,
        title: 'Controlled Code Assistant: requesting replacement code',
        cancellable: false,
      },
      () => client.complete(request, apiKey),
    );

    if (response.replacementCode.trim().length === 0) {
      vscode.window.showErrorMessage('The model returned an empty replacement. No changes were made.');
      return;
    }

    const accepted = await showDiffAndAskToApply(originalText, response.replacementCode);
    if (!accepted) {
      return;
    }

    await editor.edit((editBuilder) => {
      editBuilder.replace(selection, response.replacementCode);
    });
  } catch (error) {
    const message = error instanceof Error ? error.message : String(error);
    vscode.window.showErrorMessage(`AI request failed: ${message}`);
  }
}

export function readSettings(): AssistantSettings {
  const config = vscode.workspace.getConfiguration('controlledCodeAssistant');
  return {
    model: config.get<string>('model', 'deepseek-v4-flash'),
    baseUrl: config.get<string>('baseUrl', 'https://api.deepseek.com'),
    temperature: config.get<number>('temperature', 0.1),
    maxOutputTokens: config.get<number>('maxOutputTokens', 2048),
    includeNearbyContext: config.get<boolean>('includeNearbyContext', true),
  };
}

export async function setApiKey(context: vscode.ExtensionContext): Promise<void> {
  const apiKey = await vscode.window.showInputBox({
    prompt: 'DeepSeek API key',
    password: true,
    ignoreFocusOut: true,
  });
  if (apiKey === undefined) {
    return;
  }
  await context.secrets.store(apiKeySecretName, apiKey.trim());
  vscode.window.showInformationMessage('DeepSeek API key saved in VS Code SecretStorage.');
}
