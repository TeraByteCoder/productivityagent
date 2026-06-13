package dev.controlledcodeassistant.ai;

public record TokenUsage(
        int promptTokens,
        int completionTokens,
        int totalTokens,
        int cachedPromptTokens,
        int cacheMissPromptTokens
) {
    public static TokenUsage empty() {
        return new TokenUsage(0, 0, 0, 0, 0);
    }

    public boolean hasAnyTokens() {
        return promptTokens > 0
                || completionTokens > 0
                || totalTokens > 0
                || cachedPromptTokens > 0
                || cacheMissPromptTokens > 0;
    }
}
