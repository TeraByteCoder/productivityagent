package dev.controlledcodeassistant;

import dev.controlledcodeassistant.settings.AssistantSettingsState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsDefaultsTest {
    @Test
    void defaultsMatchProductContract() {
        AssistantSettingsState.StateData state = new AssistantSettingsState.StateData();

        assertEquals("deepseek-v4-flash", state.model);
        assertEquals("https://api.deepseek.com", state.baseUrl);
        assertEquals(0.1, state.temperature);
        assertEquals(2048, state.maxOutputTokens);
        assertTrue(state.includeNearbyContext);
        assertEquals("MANUAL", state.functionBodyInstructionMode);
        assertTrue(!state.generateFunctionDocComment);
        assertEquals(0, state.totalTokens);
        assertEquals(0.0, state.inputUsdPerMillionTokens);
        assertEquals(0.0, state.outputUsdPerMillionTokens);
    }
}
