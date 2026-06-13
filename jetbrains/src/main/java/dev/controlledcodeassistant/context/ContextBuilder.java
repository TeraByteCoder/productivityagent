package dev.controlledcodeassistant.context;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.vfs.VirtualFile;

public class ContextBuilder {
    private static final int CONTEXT_LINES = 8;

    public SelectionContext build(Editor editor, boolean includeNearbyContext) {
        String selectedText = editor.getSelectionModel().getSelectedText();
        CodeRange range = selectionRange(editor, selectedText == null ? "" : selectedText);
        return build(editor, range, includeNearbyContext);
    }

    public SelectionContext build(Editor editor, CodeRange range, boolean includeNearbyContext) {
        Document document = editor.getDocument();
        VirtualFile file = FileDocumentManager.getInstance().getFile(document);
        String fileName = file == null ? "unknown" : file.getName();
        String language = file == null || file.getExtension() == null ? "unknown" : file.getExtension();
        String nearbyContext = includeNearbyContext ? nearbyContext(document, range.startOffset(), range.endOffset()) : "";
        return buildForSelection(fileName, language, range.text(), nearbyContext);
    }

    public CodeRange selectionRange(Editor editor) {
        String selectedText = editor.getSelectionModel().getSelectedText();
        return selectionRange(editor, selectedText == null ? "" : selectedText);
    }

    private CodeRange selectionRange(Editor editor, String selectedText) {
        return new CodeRange(
                editor.getSelectionModel().getSelectionStart(),
                editor.getSelectionModel().getSelectionEnd(),
                selectedText,
                false
        );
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
        return nearbyContext(document, editor.getSelectionModel().getSelectionStart(), editor.getSelectionModel().getSelectionEnd());
    }

    private String nearbyContext(Document document, int startOffset, int endOffset) {
        int startLine = document.getLineNumber(startOffset);
        int endLine = document.getLineNumber(Math.max(startOffset, Math.min(endOffset, document.getTextLength()) - 1));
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
