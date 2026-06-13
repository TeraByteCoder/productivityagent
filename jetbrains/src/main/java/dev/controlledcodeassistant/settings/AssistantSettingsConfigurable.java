package dev.controlledcodeassistant.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ShowSettingsUtil;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class AssistantSettingsConfigurable implements Configurable {
    private final ApiKeyStore apiKeyStore = new ApiKeyStore();
    private JComboBox<AssistantSettingsState.ProviderProfileState> providerProfileBox;
    private JTextField providerNameField;
    private JTextField modelField;
    private JTextField baseUrlField;
    private JTextField endpointPathField;
    private JCheckBox requiresApiKeyBox;
    private JComboBox<PromptCacheMode> promptCacheModeBox;
    private JTextField promptCacheKeyField;
    private JTextField temperatureField;
    private JTextField maxOutputTokensField;
    private JCheckBox includeNearbyContextBox;
    private JComboBox<FunctionBodyInstructionMode> functionBodyInstructionModeBox;
    private JCheckBox generateFunctionDocCommentBox;
    private JTextField inputPriceField;
    private JTextField cachedInputPriceField;
    private JTextField outputPriceField;
    private JPasswordField apiKeyField;
    private boolean loadingProfile;
    private String loadedProviderId;

    @Override
    public @Nls String getDisplayName() {
        return "Controlled Code Assistant";
    }

    @Override
    public @Nullable JComponent createComponent() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        providerProfileBox = new JComboBox<>();
        refreshProviderProfileBox(state);
        providerProfileBox.addActionListener(event -> {
            if (loadingProfile) {
                return;
            }
            saveCurrentProfileFields();
            AssistantSettingsState.ProviderProfileState selected = selectedProviderProfile();
            if (selected != null) {
                state.activeProviderId = selected.id;
                loadProviderFields(selected);
            }
        });

        providerNameField = new JTextField(30);
        modelField = new JTextField(30);
        baseUrlField = new JTextField(30);
        endpointPathField = new JTextField(20);
        requiresApiKeyBox = new JCheckBox("Requires API key");
        promptCacheModeBox = new JComboBox<>(PromptCacheMode.values());
        promptCacheKeyField = new JTextField(30);
        temperatureField = new JTextField(String.valueOf(state.temperature), 8);
        maxOutputTokensField = new JTextField(String.valueOf(state.maxOutputTokens), 8);
        includeNearbyContextBox = new JCheckBox("Include nearby context", state.includeNearbyContext);
        functionBodyInstructionModeBox = new JComboBox<>(FunctionBodyInstructionMode.values());
        functionBodyInstructionModeBox.setSelectedItem(FunctionBodyInstructionMode.fromStoredValue(state.functionBodyInstructionMode));
        generateFunctionDocCommentBox = new JCheckBox(
                "Generate and replace function documentation comment above the function",
                state.generateFunctionDocComment
        );
        inputPriceField = new JTextField(String.valueOf(state.inputUsdPerMillionTokens), 8);
        cachedInputPriceField = new JTextField(String.valueOf(state.cachedInputUsdPerMillionTokens), 8);
        outputPriceField = new JTextField(String.valueOf(state.outputUsdPerMillionTokens), 8);
        apiKeyField = new JPasswordField(30);
        loadProviderFields(state.activeProviderProfileState());

        JPanel panel = new JPanel(new GridBagLayout());
        addRow(panel, 0, "Provider profile", providerProfilePanel(state));
        addRow(panel, 1, "Profile name", providerNameField);
        addRow(panel, 2, "Model", modelField);
        addRow(panel, 3, "Base URL", baseUrlField);
        addRow(panel, 4, "Endpoint path", endpointPathField);
        addRow(panel, 5, "", requiresApiKeyBox);
        addRow(panel, 6, "API key", apiKeyField);
        addRow(panel, 7, "Prompt caching", promptCacheModeBox);
        addRow(panel, 8, "Cache key", promptCacheKeyField);
        addRow(panel, 9, "Temperature", temperatureField);
        addRow(panel, 10, "Max output tokens", maxOutputTokensField);
        addRow(panel, 11, "", includeNearbyContextBox);
        addRow(panel, 12, "Function body instruction", functionBodyInstructionModeBox);
        addRow(panel, 13, "", generateFunctionDocCommentBox);
        addRow(panel, 14, "Input $ / 1M tokens", inputPriceField);
        addRow(panel, 15, "Cached input $ / 1M tokens", cachedInputPriceField);
        addRow(panel, 16, "Output $ / 1M tokens", outputPriceField);
        addRow(panel, 17, "Tracked usage", usagePanel(state));
        addRow(panel, 18, "Keyboard shortcuts", shortcutsPanel());
        return panel;
    }

    @Override
    public boolean isModified() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        AssistantSettingsState.ProviderProfileState profile = state.activeProviderProfileState();
        return !providerNameField.getText().equals(profile.name)
                || !modelField.getText().equals(profile.model)
                || !baseUrlField.getText().equals(profile.baseUrl)
                || !endpointPathField.getText().equals(profile.endpointPath)
                || requiresApiKeyBox.isSelected() != profile.requiresApiKey
                || !selectedPromptCacheMode().name().equals(profile.promptCacheMode)
                || !promptCacheKeyField.getText().equals(nullToEmpty(profile.promptCacheKey))
                || !temperatureField.getText().equals(String.valueOf(state.temperature))
                || !maxOutputTokensField.getText().equals(String.valueOf(state.maxOutputTokens))
                || includeNearbyContextBox.isSelected() != state.includeNearbyContext
                || !selectedFunctionBodyInstructionMode().name().equals(state.functionBodyInstructionMode)
                || generateFunctionDocCommentBox.isSelected() != state.generateFunctionDocComment
                || !inputPriceField.getText().equals(String.valueOf(state.inputUsdPerMillionTokens))
                || !cachedInputPriceField.getText().equals(String.valueOf(state.cachedInputUsdPerMillionTokens))
                || !outputPriceField.getText().equals(String.valueOf(state.outputUsdPerMillionTokens))
                || !new String(apiKeyField.getPassword()).equals(nullToEmpty(apiKeyStore.getApiKey(profile.id)));
    }

    @Override
    public void apply() {
        saveCurrentProfileFields();
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        AssistantSettingsState.ProviderProfileState profile = state.activeProviderProfileState();
        state.model = profile.model;
        state.baseUrl = profile.baseUrl;
        state.endpointPath = profile.endpointPath;
        state.requiresApiKey = profile.requiresApiKey;
        state.promptCacheMode = profile.promptCacheMode;
        state.promptCacheKey = profile.promptCacheKey;
        state.temperature = parseDouble(temperatureField.getText(), AssistantSettingsState.DEFAULT_TEMPERATURE);
        state.maxOutputTokens = parseInt(maxOutputTokensField.getText(), AssistantSettingsState.DEFAULT_MAX_OUTPUT_TOKENS);
        state.includeNearbyContext = includeNearbyContextBox.isSelected();
        state.functionBodyInstructionMode = selectedFunctionBodyInstructionMode().name();
        state.generateFunctionDocComment = generateFunctionDocCommentBox.isSelected();
        state.inputUsdPerMillionTokens = parseDouble(inputPriceField.getText(), 0.0);
        state.cachedInputUsdPerMillionTokens = parseDouble(cachedInputPriceField.getText(), 0.0);
        state.outputUsdPerMillionTokens = parseDouble(outputPriceField.getText(), 0.0);
        apiKeyStore.setApiKey(profile.id, new String(apiKeyField.getPassword()).trim());
        refreshProviderProfileBox(state);
    }

    @Override
    public void reset() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        refreshProviderProfileBox(state);
        loadProviderFields(state.activeProviderProfileState());
        temperatureField.setText(String.valueOf(state.temperature));
        maxOutputTokensField.setText(String.valueOf(state.maxOutputTokens));
        includeNearbyContextBox.setSelected(state.includeNearbyContext);
        functionBodyInstructionModeBox.setSelectedItem(FunctionBodyInstructionMode.fromStoredValue(state.functionBodyInstructionMode));
        generateFunctionDocCommentBox.setSelected(state.generateFunctionDocComment);
        inputPriceField.setText(String.valueOf(state.inputUsdPerMillionTokens));
        cachedInputPriceField.setText(String.valueOf(state.cachedInputUsdPerMillionTokens));
        outputPriceField.setText(String.valueOf(state.outputUsdPerMillionTokens));
    }

    private JPanel providerProfilePanel(AssistantSettingsState.StateData state) {
        JPanel panel = new JPanel(new GridBagLayout());
        JButton addButton = new JButton("Add");
        addButton.addActionListener(event -> {
            saveCurrentProfileFields();
            state.addProviderProfile();
            refreshProviderProfileBox(state);
            loadProviderFields(state.activeProviderProfileState());
        });
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(event -> {
            state.removeActiveProviderProfile();
            refreshProviderProfileBox(state);
            loadProviderFields(state.activeProviderProfileState());
        });
        addInline(panel, 0, providerProfileBox);
        addInline(panel, 1, addButton);
        addInline(panel, 2, deleteButton);
        return panel;
    }

    private void refreshProviderProfileBox(AssistantSettingsState.StateData state) {
        if (providerProfileBox == null) {
            return;
        }
        loadingProfile = true;
        providerProfileBox.removeAllItems();
        state.ensureProviderProfiles();
        for (AssistantSettingsState.ProviderProfileState profile : state.providerProfiles) {
            providerProfileBox.addItem(profile);
            if (profile.id.equals(state.activeProviderId)) {
                providerProfileBox.setSelectedItem(profile);
            }
        }
        loadingProfile = false;
    }

    private void loadProviderFields(AssistantSettingsState.ProviderProfileState profile) {
        if (profile == null || providerNameField == null) {
            return;
        }
        loadedProviderId = profile.id;
        providerNameField.setText(nullToEmpty(profile.name));
        modelField.setText(nullToEmpty(profile.model));
        baseUrlField.setText(nullToEmpty(profile.baseUrl));
        endpointPathField.setText(nullToEmpty(profile.endpointPath));
        requiresApiKeyBox.setSelected(profile.requiresApiKey);
        promptCacheModeBox.setSelectedItem(PromptCacheMode.fromStoredValue(profile.promptCacheMode));
        promptCacheKeyField.setText(nullToEmpty(profile.promptCacheKey));
        apiKeyField.setText(nullToEmpty(apiKeyStore.getApiKey(profile.id)));
    }

    private void saveCurrentProfileFields() {
        AssistantSettingsState.ProviderProfileState profile = loadedProviderProfile();
        if (profile == null || providerNameField == null) {
            return;
        }
        profile.name = providerNameField.getText().trim();
        profile.model = modelField.getText().trim();
        profile.baseUrl = baseUrlField.getText().trim();
        profile.endpointPath = endpointPath(endpointPathField.getText());
        profile.requiresApiKey = requiresApiKeyBox.isSelected();
        profile.promptCacheMode = selectedPromptCacheMode().name();
        profile.promptCacheKey = promptCacheKeyField.getText().trim();
        apiKeyStore.setApiKey(profile.id, new String(apiKeyField.getPassword()).trim());
        AssistantSettingsState.getInstance().getState().activeProviderId = profile.id;
    }

    private AssistantSettingsState.ProviderProfileState loadedProviderProfile() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        if (loadedProviderId != null) {
            for (AssistantSettingsState.ProviderProfileState profile : state.providerProfiles) {
                if (profile.id.equals(loadedProviderId)) {
                    return profile;
                }
            }
        }
        return selectedProviderProfile();
    }

    private AssistantSettingsState.ProviderProfileState selectedProviderProfile() {
        Object selectedItem = providerProfileBox == null ? null : providerProfileBox.getSelectedItem();
        if (selectedItem instanceof AssistantSettingsState.ProviderProfileState profile) {
            return profile;
        }
        return AssistantSettingsState.getInstance().getState().activeProviderProfileState();
    }

    private JPanel usagePanel(AssistantSettingsState.StateData state) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel(state.totalPromptTokens + " input, "
                + state.totalCompletionTokens + " output, "
                + state.totalTokens + " total tokens, "
                + state.totalCachedPromptTokens + " cached input tokens. Estimated cost: $"
                + String.format("%.6f", state.estimatedCostUsd));
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(event -> {
            state.totalPromptTokens = 0;
            state.totalCompletionTokens = 0;
            state.totalTokens = 0;
            state.totalCachedPromptTokens = 0;
            state.totalCacheMissPromptTokens = 0;
            state.estimatedCostUsd = 0.0;
            label.setText("0 input, 0 output, 0 total tokens, 0 cached input tokens. Estimated cost: $0.000000");
        });
        addInline(panel, 0, label);
        addInline(panel, 1, resetButton);
        return panel;
    }

    private JPanel shortcutsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel("Defaults: Ctrl+Alt+R, Ctrl+Alt+P, Ctrl+Alt+B. Change them in Keymap.");
        JButton keymapButton = new JButton("Open Keymap");
        keymapButton.addActionListener(event ->
                ShowSettingsUtil.getInstance().showSettingsDialog(null, "Keymap"));
        addInline(panel, 0, label);
        addInline(panel, 1, keymapButton);
        return panel;
    }

    private void addInline(JPanel panel, int column, JComponent component) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, column == 0 ? 0 : 8, 0, 0);
        constraints.anchor = GridBagConstraints.WEST;
        panel.add(component, constraints);
    }

    private void addRow(JPanel panel, int row, String label, JComponent component) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.insets = new Insets(4, 4, 4, 8);
        labelConstraints.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.insets = new Insets(4, 4, 4, 4);
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(component, fieldConstraints);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private double parseDouble(String value, double fallback) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private FunctionBodyInstructionMode selectedFunctionBodyInstructionMode() {
        Object selectedItem = functionBodyInstructionModeBox.getSelectedItem();
        if (selectedItem instanceof FunctionBodyInstructionMode mode) {
            return mode;
        }
        return FunctionBodyInstructionMode.MANUAL;
    }

    private PromptCacheMode selectedPromptCacheMode() {
        Object selectedItem = promptCacheModeBox.getSelectedItem();
        if (selectedItem instanceof PromptCacheMode mode) {
            return mode;
        }
        return PromptCacheMode.AUTO;
    }

    private String endpointPath(String value) {
        String trimmed = value == null || value.isBlank() ? "/chat/completions" : value.trim();
        return trimmed.startsWith("/") ? trimmed : "/" + trimmed;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
