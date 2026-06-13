package dev.controlledcodeassistant.write;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;

public class SelectionReplacer {
    public void replace(Project project, Editor editor, String replacementText) {
        int start = editor.getSelectionModel().getSelectionStart();
        int end = editor.getSelectionModel().getSelectionEnd();
        WriteCommandAction.runWriteCommandAction(project, "Apply Controlled Code Assistant Replacement", null, () -> {
            editor.getDocument().replaceString(start, end, replacementText);
            editor.getSelectionModel().removeSelection();
        });
    }
}
