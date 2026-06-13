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

        double requestCost = estimateCost(
                usage.promptTokens(),
                usage.completionTokens(),
                state.inputUsdPerMillionTokens,
                state.outputUsdPerMillionTokens
        );
        state.estimatedCostUsd += requestCost;

        String message = "Usage: " + usage.promptTokens() + " input, "
                + usage.completionTokens() + " output, "
                + usage.totalTokens() + " total tokens.";

        if (state.inputUsdPerMillionTokens > 0 || state.outputUsdPerMillionTokens > 0) {
            message += " Estimated cost: $" + COST_FORMAT.format(requestCost)
                    + " this request, $" + COST_FORMAT.format(state.estimatedCostUsd) + " total.";
        }
        return message;
    }

    private double estimateCost(
            int promptTokens,
            int completionTokens,
            double inputUsdPerMillionTokens,
            double outputUsdPerMillionTokens
    ) {
        return (promptTokens / 1_000_000.0 * inputUsdPerMillionTokens)
                + (completionTokens / 1_000_000.0 * outputUsdPerMillionTokens);
    }
}
