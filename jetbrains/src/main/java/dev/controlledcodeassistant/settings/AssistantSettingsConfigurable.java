package dev.controlledcodeassistant.settings;

import com.intellij.openapi.options.Configurable;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.JCheckBox;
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
        apiKeyField = new JPasswordField(nullToEmpty(apiKeyStore.getApiKey()), 30);

        JPanel panel = new JPanel(new GridBagLayout());
        addRow(panel, 0, "Model", modelField);
        addRow(panel, 1, "Base URL", baseUrlField);
        addRow(panel, 2, "Temperature", temperatureField);
        addRow(panel, 3, "Max output tokens", maxOutputTokensField);
        addRow(panel, 4, "DeepSeek API key", apiKeyField);
        addRow(panel, 5, "", includeNearbyContextBox);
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
        apiKeyField.setText(nullToEmpty(apiKeyStore.getApiKey()));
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

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
