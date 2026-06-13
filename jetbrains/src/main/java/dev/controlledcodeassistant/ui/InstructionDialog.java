package dev.controlledcodeassistant.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

public class InstructionDialog {
    public String ask(Project project, String title, String prompt) {
        return Messages.showInputDialog(project, prompt, title, Messages.getQuestionIcon());
    }
}
