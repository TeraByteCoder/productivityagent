import * as vscode from 'vscode';
import { runSelectionCommand } from './runSelectionCommand';
import { PromptType } from '../prompts/PromptType';

export async function implementPseudocode(context: vscode.ExtensionContext): Promise<void> {
  await runSelectionCommand(context, {
    promptType: PromptType.ImplementPseudocode,
    instructionPrompt: 'Optional implementation guidance:',
    requireInstruction: false,
  });
}
