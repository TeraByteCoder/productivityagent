package dev.controlledcodeassistant.settings;

public record ProviderProfile(
        String id,
        String name,
        String baseUrl,
        String endpointPath,
        String model,
        boolean requiresApiKey,
        PromptCacheMode promptCacheMode,
        String promptCacheKey
) {
    public static ProviderProfile fromState(AssistantSettingsState.ProviderProfileState state) {
        return new ProviderProfile(
                state.id,
                state.name,
                state.baseUrl,
                state.endpointPath,
                state.model,
                state.requiresApiKey,
                PromptCacheMode.fromStoredValue(state.promptCacheMode),
                state.promptCacheKey == null ? "" : state.promptCacheKey
        );
    }
}
