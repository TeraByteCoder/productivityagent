package dev.controlledcodeassistant.settings;

public enum FunctionBodyInstructionMode {
    MANUAL("Ask every time"),
    COMMENT_ABOVE_FUNCTION("Use comment above the function"),
    COMMENT_INSIDE_FUNCTION("Use comment inside the selected function/body");

    private final String label;

    FunctionBodyInstructionMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static FunctionBodyInstructionMode fromStoredValue(String value) {
        if (value == null || value.isBlank()) {
            return MANUAL;
        }
        try {
            return FunctionBodyInstructionMode.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return MANUAL;
        }
    }
}
