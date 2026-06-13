package dev.controlledcodeassistant.settings;

import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.CredentialAttributesKt;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;

public class ApiKeyStore {
    private static final String SERVICE_NAME = "Controlled Code Assistant DeepSeek API Key";

    public String getApiKey() {
        return PasswordSafe.getInstance().getPassword(attributes());
    }

    public void setApiKey(String apiKey) {
        PasswordSafe.getInstance().set(attributes(), new Credentials("deepseek", apiKey));
    }

    private CredentialAttributes attributes() {
        return new CredentialAttributes(CredentialAttributesKt.generateServiceName("ControlledCodeAssistant", SERVICE_NAME));
    }
}
