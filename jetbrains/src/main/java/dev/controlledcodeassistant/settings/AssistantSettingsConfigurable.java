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
    private JTextField modelField;
    private JTextField baseUrlField;
    private JTextField temperatureField;
    private JTextField maxOutputTokensField;
    private JCheckBox includeNearbyContextBox;
    private JComboBox<FunctionBodyInstructionMode> functionBodyInstructionModeBox;
    private JCheckBox generateFunctionDocCommentBox;
    private JTextField inputPriceField;
    private JTextField outputPriceField;
    private JPasswordField apiKeyField;

    @Override
    public @Nls String getDisplayName() {
        return "Controlled Code Assistant";
    }

    @Override
    public @Nullable JComponent createComponent() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        modelField = new JTextField(state.model, 30);
        baseUrlField = new JTextField(state.baseUrl, 30);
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
        outputPriceField = new JTextField(String.valueOf(state.outputUsdPerMillionTokens), 8);
        apiKeyField = new JPasswordField(nullToEmpty(apiKeyStore.getApiKey()), 30);

        JPanel panel = new JPanel(new GridBagLayout());
        addRow(panel, 0, "Model", modelField);
        addRow(panel, 1, "Base URL", baseUrlField);
        addRow(panel, 2, "Temperature", temperatureField);
        addRow(panel, 3, "Max output tokens", maxOutputTokensField);
        addRow(panel, 4, "DeepSeek API key", apiKeyField);
        addRow(panel, 5, "", includeNearbyContextBox);
        addRow(panel, 6, "Function body instruction", functionBodyInstructionModeBox);
        addRow(panel, 7, "", generateFunctionDocCommentBox);
        addRow(panel, 8, "Input $ / 1M tokens", inputPriceField);
        addRow(panel, 9, "Output $ / 1M tokens", outputPriceField);
        addRow(panel, 10, "Tracked usage", usagePanel(state));
        addRow(panel, 11, "Keyboard shortcuts", shortcutsPanel());
        return panel;
    }

    @Override
    public boolean isModified() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        return !modelField.getText().equals(state.model)
                || !baseUrlField.getText().equals(state.baseUrl)
                || !temperatureField.getText().equals(String.valueOf(state.temperature))
                || !maxOutputTokensField.getText().equals(String.valueOf(state.maxOutputTokens))
                || includeNearbyContextBox.isSelected() != state.includeNearbyContext
                || !selectedFunctionBodyInstructionMode().name().equals(state.functionBodyInstructionMode)
                || generateFunctionDocCommentBox.isSelected() != state.generateFunctionDocComment
                || !inputPriceField.getText().equals(String.valueOf(state.inputUsdPerMillionTokens))
                || !outputPriceField.getText().equals(String.valueOf(state.outputUsdPerMillionTokens))
                || !new String(apiKeyField.getPassword()).equals(nullToEmpty(apiKeyStore.getApiKey()));
    }

    @Override
    public void apply() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        state.model = modelField.getText().trim();
        state.baseUrl = baseUrlField.getText().trim();
        state.temperature = parseDouble(temperatureField.getText(), AssistantSettingsState.DEFAULT_TEMPERATURE);
        state.maxOutputTokens = parseInt(maxOutputTokensField.getText(), AssistantSettingsState.DEFAULT_MAX_OUTPUT_TOKENS);
        state.includeNearbyContext = includeNearbyContextBox.isSelected();
        state.functionBodyInstructionMode = selectedFunctionBodyInstructionMode().name();
        state.generateFunctionDocComment = generateFunctionDocCommentBox.isSelected();
        state.inputUsdPerMillionTokens = parseDouble(inputPriceField.getText(), 0.0);
        state.outputUsdPerMillionTokens = parseDouble(outputPriceField.getText(), 0.0);
        apiKeyStore.setApiKey(new String(apiKeyField.getPassword()).trim());
    }

    @Override
    public void reset() {
        AssistantSettingsState.StateData state = AssistantSettingsState.getInstance().getState();
        modelField.setText(state.model);
        baseUrlField.setText(state.baseUrl);
        temperatureField.setText(String.valueOf(state.temperature));
        maxOutputTokensField.setText(String.valueOf(state.maxOutputTokens));
        includeNearbyContextBox.setSelected(state.includeNearbyContext);
        functionBodyInstructionModeBox.setSelectedItem(FunctionBodyInstructionMode.fromStoredValue(state.functionBodyInstructionMode));
        generateFunctionDocCommentBox.setSelected(state.generateFunctionDocComment);
        inputPriceField.setText(String.valueOf(state.inputUsdPerMillionTokens));
        outputPriceField.setText(String.valueOf(state.outputUsdPerMillionTokens));
        apiKeyField.setText(nullToEmpty(apiKeyStore.getApiKey()));
    }

    private JPanel usagePanel(AssistantSettingsState.StateData state) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel(state.totalPromptTokens + " input, "
                + state.totalCompletionTokens + " output, "
                + state.totalTokens + " total tokens. Estimated cost: $"
                + String.format("%.6f", state.estimatedCostUsd));
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(event -> {
            state.totalPromptTokens = 0;
            state.totalCompletionTokens = 0;
            state.totalTokens = 0;
            state.estimatedCostUsd = 0.0;
            label.setText("0 input, 0 output, 0 total tokens. Estimated cost: $0.000000");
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

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
