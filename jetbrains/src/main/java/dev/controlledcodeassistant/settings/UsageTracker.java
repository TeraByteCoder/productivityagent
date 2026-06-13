package dev.controlledcodeassistant.settings;

import dev.controlledcodeassistant.ai.TokenUsage;

import java.text.DecimalFormat;

public class UsageTracker {
    private static final DecimalFormat COST_FORMAT = new DecimalFormat("0.000000");

    public String recordUsage(TokenUsage usage, AssistantSettingsState.StateData state) {
        if (usage == null || !usage.hasAnyTokens()) {
            return "Token usage was not returned by the provider.";
        }

        state.totalPromptTokens += usage.promptTokens();
        state.totalCompletionTokens += usage.completionTokens();
        state.totalTokens += usage.totalTokens();
        state.totalCachedPromptTokens += usage.cachedPromptTokens();
        state.totalCacheMissPromptTokens += usage.cacheMissPromptTokens();

        double requestCost = estimateCost(
                usage.promptTokens(),
                usage.cachedPromptTokens(),
                usage.completionTokens(),
                state.inputUsdPerMillionTokens,
                state.cachedInputUsdPerMillionTokens,
                state.outputUsdPerMillionTokens
        );
        state.estimatedCostUsd += requestCost;

        String message = "Usage: " + usage.promptTokens() + " input, "
                + usage.completionTokens() + " output, "
                + usage.totalTokens() + " total tokens.";
        if (usage.cachedPromptTokens() > 0 || usage.cacheMissPromptTokens() > 0) {
            message += " Cache: " + usage.cachedPromptTokens() + " hit, "
                    + usage.cacheMissPromptTokens() + " miss input tokens.";
        }

        if (state.inputUsdPerMillionTokens > 0 || state.cachedInputUsdPerMillionTokens > 0 || state.outputUsdPerMillionTokens > 0) {
            message += " Estimated cost: $" + COST_FORMAT.format(requestCost)
                    + " this request, $" + COST_FORMAT.format(state.estimatedCostUsd) + " total.";
        }
        return message;
    }

    private double estimateCost(
            int promptTokens,
            int cachedPromptTokens,
            int completionTokens,
            double inputUsdPerMillionTokens,
            double cachedInputUsdPerMillionTokens,
            double outputUsdPerMillionTokens
    ) {
        int nonCachedPromptTokens = Math.max(0, promptTokens - cachedPromptTokens);
        return (nonCachedPromptTokens / 1_000_000.0 * inputUsdPerMillionTokens)
                + (cachedPromptTokens / 1_000_000.0 * cachedInputUsdPerMillionTokens)
                + (completionTokens / 1_000_000.0 * outputUsdPerMillionTokens);
    }
}
