import type * as vscode from 'vscode';

export interface SelectionContext {
  fileName: string;
  language: string;
  selectedCode: string;
  nearbyContext: string;
}

const contextLines = 8;

export class ContextBuilder {
  public hasSelectedText(editor: vscode.TextEditor): boolean {
    return !editor.selection.isEmpty && editor.document.getText(editor.selection).trim().length > 0;
  }

  public build(editor: vscode.TextEditor, includeNearbyContext: boolean): SelectionContext {
    const selectedCode = editor.document.getText(editor.selection);
    const fileName = this.fileNameFromPath(editor.document.fileName);
    const language = editor.document.languageId || 'unknown';
    const nearbyContext = includeNearbyContext ? this.nearbyContext(editor) : '';
    return this.buildForSelection(fileName, language, selectedCode, nearbyContext);
  }

  public buildForSelection(
    fileName: string,
    language: string,
    selectedCode: string,
    nearbyContext: string,
  ): SelectionContext {
    return {
      fileName: fileName.trim() || 'unknown',
      language: language.trim() || 'unknown',
      selectedCode: selectedCode ?? '',
      nearbyContext: nearbyContext ?? '',
    };
  }

  private nearbyContext(editor: vscode.TextEditor): string {
    const vscodeApi = require('vscode') as typeof import('vscode');
    const startLine = Math.max(0, editor.selection.start.line - contextLines);
    const endLine = Math.min(editor.document.lineCount - 1, editor.selection.end.line + contextLines);
    const start = new vscodeApi.Position(startLine, 0);
    const end = editor.document.lineAt(endLine).range.end;
    return editor.document.getText(new vscodeApi.Range(start, end));
  }

  private fileNameFromPath(path: string): string {
    const parts = path.split(/[\\/]/);
    return parts[parts.length - 1] || 'unknown';
  }
}
