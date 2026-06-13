import * as vscode from 'vscode';
import { runSelectionCommand } from './runSelectionCommand';
import { PromptType } from '../prompts/PromptType';

export async function rewriteSelection(context: vscode.ExtensionContext): Promise<void> {
  await runSelectionCommand(context, {
    promptType: PromptType.RewriteSelection,
    instructionPrompt: 'How should the selected code be rewritten?',
    requireInstruction: true,
  });
}
