package dev.controlledcodeassistant.settings;

import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.CredentialAttributesKt;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;

public class ApiKeyStore {
    private static final String SERVICE_NAME = "Controlled Code Assistant DeepSeek API Key";

    public String getApiKey() {
        return getApiKey("deepseek");
    }

    public void setApiKey(String apiKey) {
        setApiKey("deepseek", apiKey);
    }

    public String getApiKey(String providerProfileId) {
        return PasswordSafe.getInstance().getPassword(attributes(providerProfileId));
    }

    public void setApiKey(String providerProfileId, String apiKey) {
        PasswordSafe.getInstance().set(attributes(providerProfileId), new Credentials(providerProfileId, apiKey));
    }

    private CredentialAttributes attributes() {
        return attributes("deepseek");
    }

    private CredentialAttributes attributes(String providerProfileId) {
        return new CredentialAttributes(CredentialAttributesKt.generateServiceName(
                "ControlledCodeAssistant",
                SERVICE_NAME + " " + providerProfileId
        ));
    }
}
