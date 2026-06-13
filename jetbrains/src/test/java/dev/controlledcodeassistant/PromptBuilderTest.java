package dev.controlledcodeassistant;

import dev.controlledcodeassistant.context.SelectionContext;
import dev.controlledcodeassistant.prompts.PromptBuilder;
import dev.controlledcodeassistant.prompts.PromptType;
import dev.controlledcodeassistant.settings.FunctionBodyInstructionMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptBuilderTest {
    @Test
    void buildsRewritePromptWithStrictOutputContract() {
        SelectionContext context = new SelectionContext("Example.java", "java", "return a+b;", "class Example {}");
        String prompt = new PromptBuilder().buildUserPrompt(PromptType.REWRITE_SELECTION, context, "Add spaces around operators.");

        assertTrue(prompt.contains("Example.java"));
        assertTrue(prompt.contains("return a+b;"));
        assertTrue(prompt.contains("Add spaces around operators."));
        assertTrue(prompt.contains("Return only replacement code"));
        assertFalse(prompt.contains("```"));
    }

    @Test
    void systemPromptForbidsChangesOutsideSelection() {
        assertTrue(PromptBuilder.SYSTEM_PROMPT.contains("Do not modify code outside the selected region."));
    }

    @Test
    void generateFunctionBodyPromptPreservesSelectedFunctionHeader() {
        SelectionContext context = new SelectionContext(
                "Example.java",
                "java",
                "int add(int a, int b) {\n    // return the sum\n}",
                ""
        );

        String prompt = new PromptBuilder().buildUserPrompt(
                PromptType.GENERATE_FUNCTION_BODY,
                context,
                "Use the comment inside the selected function/body as the behavior instruction.",
                FunctionBodyInstructionMode.COMMENT_INSIDE_FUNCTION
        );

        assertTrue(prompt.contains("return a complete replacement for the entire selected region"));
        assertTrue(prompt.contains("including that signature/declaration"));
        assertTrue(prompt.contains("Never drop code that is part of the selected region"));
    }

    @Test
    void generateFunctionBodyPromptCanRequestDocumentationComment() {
        SelectionContext context = new SelectionContext(
                "Example.java",
                "java",
                "int add(int a, int b) {\n    return 0;\n}",
                "/** old comment */"
        );

        String prompt = new PromptBuilder().buildUserPrompt(
                PromptType.GENERATE_FUNCTION_BODY,
                context,
                "Return the sum.",
                FunctionBodyInstructionMode.MANUAL,
                true
        );

        assertTrue(prompt.contains("Generate a language-appropriate documentation comment directly above the function/method"));
        assertTrue(prompt.contains("Include documented parameters"));
        assertTrue(prompt.contains("replace it with the new documentation comment"));
    }
}
