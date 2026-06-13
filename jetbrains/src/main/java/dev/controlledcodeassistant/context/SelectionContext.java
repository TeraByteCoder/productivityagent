package dev.controlledcodeassistant.context;

public record SelectionContext(
        String fileName,
        String language,
        String selectedCode,
        String nearbyContext
) {
}
