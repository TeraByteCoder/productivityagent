import * as vscode from 'vscode';

export async function askForInstruction(prompt: string): Promise<string | undefined> {
  return vscode.window.showInputBox({
    prompt,
    ignoreFocusOut: true,
  });
}
