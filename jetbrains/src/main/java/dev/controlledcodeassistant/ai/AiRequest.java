package dev.controlledcodeassistant.ai;

import java.util.List;

public record AiRequest(
        String model,
        double temperature,
        int maxOutputTokens,
        List<Message> messages
) {
    public record Message(String role, String content) {
    }
}
