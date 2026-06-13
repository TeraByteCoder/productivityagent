package dev.controlledcodeassistant.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service(Service.Level.APP)
@State(name = "ControlledCodeAssistantSettings", storages = @Storage("controlledCodeAssistant.xml"))
public final class AssistantSettingsState implements PersistentStateComponent<AssistantSettingsState.StateData> {
    public static final String DEFAULT_MODEL = "deepseek-v4-flash";
    public static final String DEFAULT_BASE_URL = "https://api.deepseek.com";
    public static final String DEFAULT_ENDPOINT_PATH = "/chat/completions";
    public static final double DEFAULT_TEMPERATURE = 0.1;
    public static final int DEFAULT_MAX_OUTPUT_TOKENS = 2048;
    public static final boolean DEFAULT_INCLUDE_NEARBY_CONTEXT = true;
    public static final String DEFAULT_FUNCTION_BODY_INSTRUCTION_MODE = FunctionBodyInstructionMode.MANUAL.name();
    public static final boolean DEFAULT_GENERATE_FUNCTION_DOC_COMMENT = false;

    private StateData state = new StateData();

    public static AssistantSettingsState getInstance() {
        return ApplicationManager.getApplication().getService(AssistantSettingsState.class);
    }

    @Override
    public @NotNull StateData getState() {
        state.ensureProviderProfiles();
        return state;
    }

    @Override
    public void loadState(@NotNull StateData state) {
        this.state = state;
        this.state.ensureProviderProfiles();
    }

    public ProviderProfile activeProviderProfile() {
        return ProviderProfile.fromState(getState().activeProviderProfileState());
    }

    public static final class StateData {
        public String model = DEFAULT_MODEL;
        public String baseUrl = DEFAULT_BASE_URL;
        public String endpointPath = DEFAULT_ENDPOINT_PATH;
        public boolean requiresApiKey = true;
        public String promptCacheMode = PromptCacheMode.AUTO.name();
        public String promptCacheKey = "controlled-code-assistant";
        public String activeProviderId = "deepseek";
        public List<ProviderProfileState> providerProfiles = new ArrayList<>();
        public double temperature = DEFAULT_TEMPERATURE;
        public int maxOutputTokens = DEFAULT_MAX_OUTPUT_TOKENS;
        public boolean includeNearbyContext = DEFAULT_INCLUDE_NEARBY_CONTEXT;
        public String functionBodyInstructionMode = DEFAULT_FUNCTION_BODY_INSTRUCTION_MODE;
        public boolean generateFunctionDocComment = DEFAULT_GENERATE_FUNCTION_DOC_COMMENT;
        public long totalPromptTokens = 0;
        public long totalCompletionTokens = 0;
        public long totalTokens = 0;
        public long totalCachedPromptTokens = 0;
        public long totalCacheMissPromptTokens = 0;
        public double inputUsdPerMillionTokens = 0.0;
        public double cachedInputUsdPerMillionTokens = 0.0;
        public double outputUsdPerMillionTokens = 0.0;
        public double estimatedCostUsd = 0.0;

        public void ensureProviderProfiles() {
            if (providerProfiles == null) {
                providerProfiles = new ArrayList<>();
            }
            if (providerProfiles.isEmpty()) {
                providerProfiles.add(defaultDeepSeekProfile());
                providerProfiles.add(defaultLocalProfile());
            }
            if (activeProviderId == null || activeProviderId.isBlank()) {
                activeProviderId = providerProfiles.get(0).id;
            }
        }

        public ProviderProfileState activeProviderProfileState() {
            ensureProviderProfiles();
            for (ProviderProfileState profile : providerProfiles) {
                if (profile.id.equals(activeProviderId)) {
                    return profile;
                }
            }
            activeProviderId = providerProfiles.get(0).id;
            return providerProfiles.get(0);
        }

        public ProviderProfileState addProviderProfile() {
            ProviderProfileState profile = new ProviderProfileState();
            profile.id = UUID.randomUUID().toString();
            profile.name = "New provider";
            profile.baseUrl = "http://localhost:1234/v1";
            profile.endpointPath = "/chat/completions";
            profile.model = "local-model";
            profile.requiresApiKey = false;
            profile.promptCacheMode = PromptCacheMode.CACHE_PROMPT.name();
            profile.promptCacheKey = "controlled-code-assistant";
            providerProfiles.add(profile);
            activeProviderId = profile.id;
            return profile;
        }

        public void removeActiveProviderProfile() {
            ensureProviderProfiles();
            if (providerProfiles.size() <= 1) {
                return;
            }
            String idToRemove = activeProviderId;
            providerProfiles.removeIf(profile -> profile.id.equals(idToRemove));
            activeProviderId = providerProfiles.get(0).id;
        }

        private ProviderProfileState defaultDeepSeekProfile() {
            ProviderProfileState profile = new ProviderProfileState();
            profile.id = "deepseek";
            profile.name = "DeepSeek";
            profile.baseUrl = DEFAULT_BASE_URL;
            profile.endpointPath = DEFAULT_ENDPOINT_PATH;
            profile.model = DEFAULT_MODEL;
            profile.requiresApiKey = true;
            profile.promptCacheMode = PromptCacheMode.AUTO.name();
            profile.promptCacheKey = "controlled-code-assistant";
            return profile;
        }

        private ProviderProfileState defaultLocalProfile() {
            ProviderProfileState profile = new ProviderProfileState();
            profile.id = "local-openai-compatible";
            profile.name = "Local OpenAI-compatible";
            profile.baseUrl = "http://localhost:1234/v1";
            profile.endpointPath = "/chat/completions";
            profile.model = "local-model";
            profile.requiresApiKey = false;
            profile.promptCacheMode = PromptCacheMode.CACHE_PROMPT.name();
            profile.promptCacheKey = "controlled-code-assistant";
            return profile;
        }
    }

    public static final class ProviderProfileState {
        public String id = UUID.randomUUID().toString();
        public String name = "Provider";
        public String baseUrl = DEFAULT_BASE_URL;
        public String endpointPath = DEFAULT_ENDPOINT_PATH;
        public String model = DEFAULT_MODEL;
        public boolean requiresApiKey = true;
        public String promptCacheMode = PromptCacheMode.AUTO.name();
        public String promptCacheKey = "controlled-code-assistant";

        @Override
        public String toString() {
            return name == null || name.isBlank() ? id : name;
        }
    }
}
