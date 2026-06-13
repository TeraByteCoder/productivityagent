import * as vscode from 'vscode';
import { generateFunctionBody } from './commands/generateFunctionBody';
import { implementPseudocode } from './commands/implementPseudocode';
import { rewriteSelection } from './commands/rewriteSelection';
import { setApiKey } from './commands/runSelectionCommand';

export function activate(context: vscode.ExtensionContext): void {
  context.subscriptions.push(
    vscode.commands.registerCommand('controlledCodeAssistant.rewriteSelection', () => rewriteSelection(context)),
    vscode.commands.registerCommand('controlledCodeAssistant.implementPseudocode', () => implementPseudocode(context)),
    vscode.commands.registerCommand('controlledCodeAssistant.generateFunctionBody', () => generateFunctionBody(context)),
    vscode.commands.registerCommand('controlledCodeAssistant.setApiKey', () => setApiKey(context)),
  );
}

export function deactivate(): void {}
