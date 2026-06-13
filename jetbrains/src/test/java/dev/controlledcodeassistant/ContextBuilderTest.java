package dev.controlledcodeassistant;

import dev.controlledcodeassistant.context.ContextBuilder;
import dev.controlledcodeassistant.context.SelectionContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContextBuilderTest {
    @Test
    void buildsContextForExplicitSelectionValues() {
        SelectionContext context = new ContextBuilder().buildForSelection(
                "task.py",
                "python",
                "pass",
                "def task():"
        );

        assertEquals("task.py", context.fileName());
        assertEquals("python", context.language());
        assertEquals("pass", context.selectedCode());
        assertEquals("def task():", context.nearbyContext());
    }

    @Test
    void normalizesMissingMetadata() {
        SelectionContext context = new ContextBuilder().buildForSelection("", "", null, null);

        assertEquals("unknown", context.fileName());
        assertEquals("unknown", context.language());
        assertEquals("", context.selectedCode());
        assertEquals("", context.nearbyContext());
    }
}
