package dev.controlledcodeassistant.prompts;

import dev.controlledcodeassistant.context.SelectionContext;

public class PromptBuilder {
    public static final String SYSTEM_PROMPT = """
            You are a code transformation engine.
            You transform only the selected code.
            Return only the replacement code.
            Do not use markdown fences.
            Do not explain the change unless explicitly asked.
            Preserve existing behavior unless the user explicitly asks for a behavior change.
            Prefer minimal, readable changes.
            Do not modify code outside the selected region.""";

    public String buildUserPrompt(PromptType promptType, SelectionContext context, String userInstruction) {
        String selectedLabel = switch (promptType) {
            case REWRITE_SELECTION -> "Selected code";
            case IMPLEMENT_PSEUDOCODE -> "Selected pseudocode";
            case GENERATE_FUNCTION_BODY -> "Selected function body";
        };

        String task = switch (promptType) {
            case REWRITE_SELECTION -> "Rewrite only the selected code according to the instruction.";
            case IMPLEMENT_PSEUDOCODE -> "Implement only the selected pseudocode as real " + context.language() + " code.";
            case GENERATE_FUNCTION_BODY -> "Generate only the replacement function body. Preserve the surrounding function signature and code outside the selected region.";
        };

        return """
                File: %s
                Language: %s

                Nearby context:
                %s

                %s:
                %s

                User instruction:
                %s

                %s

                Output contract:
                Return only replacement code for the selected region.
                Do not include markdown fences.
                Do not include explanations.
                Do not include unchanged surrounding context.
                """.formatted(
                context.fileName(),
                context.language(),
                context.nearbyContext(),
                selectedLabel,
                context.selectedCode(),
                userInstruction == null ? "" : userInstruction,
                task
        ).trim();
    }
}
