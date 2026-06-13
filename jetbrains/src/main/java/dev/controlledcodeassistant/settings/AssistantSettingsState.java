package dev.controlledcodeassistant.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

@Service(Service.Level.APP)
@State(name = "ControlledCodeAssistantSettings", storages = @Storage("controlledCodeAssistant.xml"))
public final class AssistantSettingsState implements PersistentStateComponent<AssistantSettingsState.StateData> {
    public static final String DEFAULT_MODEL = "deepseek-v4-flash";
    public static final String DEFAULT_BASE_URL = "https://api.deepseek.com";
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
        return state;
    }

    @Override
    public void loadState(@NotNull StateData state) {
        this.state = state;
    }

    public static final class StateData {
        public String model = DEFAULT_MODEL;
        public String baseUrl = DEFAULT_BASE_URL;
        public double temperature = DEFAULT_TEMPERATURE;
        public int maxOutputTokens = DEFAULT_MAX_OUTPUT_TOKENS;
        public boolean includeNearbyContext = DEFAULT_INCLUDE_NEARBY_CONTEXT;
        public String functionBodyInstructionMode = DEFAULT_FUNCTION_BODY_INSTRUCTION_MODE;
        public boolean generateFunctionDocComment = DEFAULT_GENERATE_FUNCTION_DOC_COMMENT;
        public long totalPromptTokens = 0;
        public long totalCompletionTokens = 0;
        public long totalTokens = 0;
        public double inputUsdPerMillionTokens = 0.0;
        public double outputUsdPerMillionTokens = 0.0;
        public double estimatedCostUsd = 0.0;
    }
}
