package dev.controlledcodeassistant.actions;

import dev.controlledcodeassistant.prompts.PromptType;

public class GenerateFunctionBodyAction extends SelectionAiAction {
    public GenerateFunctionBodyAction() {
        super(
                PromptType.GENERATE_FUNCTION_BODY,
                "Generate Function Body",
                "What should this function body do?",
                true
        );
    }
}
