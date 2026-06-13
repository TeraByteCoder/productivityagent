import * as vscode from 'vscode';
import { runSelectionCommand } from './runSelectionCommand';
import { PromptType } from '../prompts/PromptType';

export async function generateFunctionBody(context: vscode.ExtensionContext): Promise<void> {
  await runSelectionCommand(context, {
    promptType: PromptType.GenerateFunctionBody,
    instructionPrompt: 'What should this function body do?',
    requireInstruction: true,
  });
}
