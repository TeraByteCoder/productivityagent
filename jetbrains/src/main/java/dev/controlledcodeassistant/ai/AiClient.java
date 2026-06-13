package dev.controlledcodeassistant.ai;

import java.io.IOException;

public interface AiClient {
    AiResponse complete(AiRequest request, String apiKey) throws IOException, InterruptedException;
}
