package dev.controlledcodeassistant.settings;

public enum PromptCacheMode {
    AUTO("Provider automatic / track usage only"),
    PROMPT_CACHE_KEY("Send prompt_cache_key"),
    CACHE_PROMPT("Send cache_prompt=true"),
    OFF("Off");

    private final String label;

    PromptCacheMode(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static PromptCacheMode fromStoredValue(String value) {
        if (value == null || value.isBlank()) {
            return AUTO;
        }
        try {
            return PromptCacheMode.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return AUTO;
        }
    }
}
