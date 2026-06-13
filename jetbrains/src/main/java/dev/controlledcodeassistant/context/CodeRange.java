package dev.controlledcodeassistant.context;

public record CodeRange(
        int startOffset,
        int endOffset,
        String text,
        boolean autoDetected
) {
}
