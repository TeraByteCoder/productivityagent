package dev.controlledcodeassistant.actions;

import dev.controlledcodeassistant.prompts.PromptType;

public class ImplementPseudocodeAction extends SelectionAiAction {
    public ImplementPseudocodeAction() {
        super(
                PromptType.IMPLEMENT_PSEUDOCODE,
                "Implement Pseudocode",
                "Optional implementation guidance:",
                false
        );
    }
}
