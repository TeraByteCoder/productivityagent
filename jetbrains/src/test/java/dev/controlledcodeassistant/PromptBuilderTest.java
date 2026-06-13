package dev.controlledcodeassistant;

import dev.controlledcodeassistant.context.SelectionContext;
import dev.controlledcodeassistant.prompts.PromptBuilder;
import dev.controlledcodeassistant.prompts.PromptType;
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
}
