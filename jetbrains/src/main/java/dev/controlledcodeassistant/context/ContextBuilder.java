package dev.controlledcodeassistant.context;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.vfs.VirtualFile;

public class ContextBuilder {
    private static final int CONTEXT_LINES = 8;

    public SelectionContext build(Editor editor, boolean includeNearbyContext) {
        String selectedText = editor.getSelectionModel().getSelectedText();
        Document document = editor.getDocument();
        VirtualFile file = FileDocumentManager.getInstance().getFile(document);
        String fileName = file == null ? "unknown" : file.getName();
        String language = file == null || file.getExtension() == null ? "unknown" : file.getExtension();
        String nearbyContext = includeNearbyContext ? nearbyContext(document, editor) : "";
        return buildForSelection(fileName, language, selectedText == null ? "" : selectedText, nearbyContext);
    }

    public SelectionContext buildForSelection(
            String fileName,
            String language,
            String selectedCode,
            String nearbyContext
    ) {
        return new SelectionContext(
                emptyToUnknown(fileName),
                emptyToUnknown(language),
                selectedCode == null ? "" : selectedCode,
                nearbyContext == null ? "" : nearbyContext
        );
    }

    public boolean hasSelection(Editor editor) {
        String selectedText = editor.getSelectionModel().getSelectedText();
        return selectedText != null && !selectedText.isBlank();
    }

    private String nearbyContext(Document document, Editor editor) {
        int selectionStart = editor.getSelectionModel().getSelectionStart();
        int selectionEnd = editor.getSelectionModel().getSelectionEnd();
        int startLine = document.getLineNumber(selectionStart);
        int endLine = document.getLineNumber(selectionEnd);
        int contextStartLine = Math.max(0, startLine - CONTEXT_LINES);
        int contextEndLine = Math.min(document.getLineCount() - 1, endLine + CONTEXT_LINES);
        int contextStartOffset = document.getLineStartOffset(contextStartLine);
        int contextEndOffset = document.getLineEndOffset(contextEndLine);
        return document.getText().substring(contextStartOffset, contextEndOffset);
    }

    private String emptyToUnknown(String value) {
        return value == null || value.isBlank() ? "unknown" : value;
    }
}
