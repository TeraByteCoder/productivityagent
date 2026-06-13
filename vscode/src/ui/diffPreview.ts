import * as vscode from 'vscode';

export async function showDiffAndAskToApply(
  originalText: string,
  replacementText: string,
): Promise<boolean> {
  const originalDocument = await vscode.workspace.openTextDocument({
    content: originalText,
    language: 'plaintext',
  });
  const replacementDocument = await vscode.workspace.openTextDocument({
    content: replacementText,
    language: 'plaintext',
  });

  await vscode.commands.executeCommand(
    'vscode.diff',
    originalDocument.uri,
    replacementDocument.uri,
    'Controlled Code Assistant Preview',
    { preview: true },
  );

  const answer = await vscode.window.showInformationMessage(
    'Apply the proposed replacement to the selected code?',
    { modal: true },
    'Apply',
    'Reject',
  );
  return answer === 'Apply';
}
