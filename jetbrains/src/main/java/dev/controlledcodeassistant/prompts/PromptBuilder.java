package dev.controlledcodeassistant.prompts;

import dev.controlledcodeassistant.context.SelectionContext;
import dev.controlledcodeassistant.settings.FunctionBodyInstructionMode;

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
        return buildUserPrompt(promptType, context, userInstruction, FunctionBodyInstructionMode.MANUAL);
    }

    public String buildUserPrompt(
            PromptType promptType,
            SelectionContext context,
            String userInstruction,
            FunctionBodyInstructionMode functionBodyInstructionMode
    ) {
        return buildUserPrompt(promptType, context, userInstruction, functionBodyInstructionMode, false);
    }

    public String buildUserPrompt(
            PromptType promptType,
            SelectionContext context,
            String userInstruction,
            FunctionBodyInstructionMode functionBodyInstructionMode,
            boolean generateFunctionDocComment
    ) {
        String selectedLabel = switch (promptType) {
            case REWRITE_SELECTION -> "Selected code";
            case IMPLEMENT_PSEUDOCODE -> "Selected pseudocode";
            case GENERATE_FUNCTION_BODY -> "Selected function or function body";
        };

        String task = switch (promptType) {
            case REWRITE_SELECTION -> "Rewrite only the selected code according to the instruction.";
            case IMPLEMENT_PSEUDOCODE -> "Implement only the selected pseudocode as real " + context.language() + " code.";
            case GENERATE_FUNCTION_BODY -> functionBodyTask(functionBodyInstructionMode, generateFunctionDocComment);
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

    private String functionBodyTask(FunctionBodyInstructionMode mode, boolean generateFunctionDocComment) {
        String instructionSource = switch (mode) {
            case MANUAL -> "Use the user instruction as the behavior specification.";
            case COMMENT_ABOVE_FUNCTION -> "Use the comment directly above the selected function as the behavior specification. If that comment is missing, infer behavior from the function name, signature, and selected code.";
            case COMMENT_INSIDE_FUNCTION -> "Use comments inside the selected function/body as the behavior specification. If comments are missing, infer behavior from the function name, signature, and selected code.";
        };

        String documentationRule = generateFunctionDocComment
                ? "Generate a language-appropriate documentation comment directly above the function/method. Include documented parameters, return value, thrown errors/exceptions, and type information when the language convention supports it. The documentation syntax must be valid source code for the target language. If the selected region contains an existing comment directly above the function, replace it with the new documentation comment.\n"
                : "Do not add a new documentation comment above the function unless it is already part of the selected region and needed by the user instruction.\n";

        return instructionSource + "\n"
                + "If the selected region includes a function or method signature/declaration, return a complete replacement for the entire selected region, including that signature/declaration.\n"
                + "If the selected region is only the function body, return only the replacement body.\n"
                + documentationRule
                + "Never drop code that is part of the selected region unless the user explicitly asks to remove it.\n"
                + "Do not include code outside the selected region.";
    }
}
