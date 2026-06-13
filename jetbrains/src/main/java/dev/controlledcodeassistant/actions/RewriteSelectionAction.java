package dev.controlledcodeassistant.actions;

import dev.controlledcodeassistant.prompts.PromptType;

public class RewriteSelectionAction extends SelectionAiAction {
    public RewriteSelectionAction() {
        super(
                PromptType.REWRITE_SELECTION,
                "Rewrite Selected Code",
                "How should the selected code be rewritten?",
                true
        );
    }
}
