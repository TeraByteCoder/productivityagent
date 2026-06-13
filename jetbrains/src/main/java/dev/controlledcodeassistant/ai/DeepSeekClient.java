package dev.controlledcodeassistant.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class DeepSeekClient implements AiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final Gson gson = new Gson();

    public DeepSeekClient(String baseUrl) {
        this(baseUrl, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build());
    }

    public DeepSeekClient(String baseUrl, HttpClient httpClient) {
        this.baseUrl = trimTrailingSlash(baseUrl);
        this.httpClient = httpClient;
    }

    @Override
    public AiResponse complete(AiRequest request, String apiKey) throws IOException, InterruptedException {
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(toJson(request)))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("DeepSeek request failed with HTTP " + response.statusCode());
        }
        return extractResponse(response.body());
    }

    public String toJson(AiRequest request) {
        JsonObject root = new JsonObject();
        root.addProperty("model", request.model());
        root.addProperty("temperature", request.temperature());
        root.addProperty("max_tokens", request.maxOutputTokens());

        JsonArray messages = new JsonArray();
        for (AiRequest.Message message : request.messages()) {
            JsonObject item = new JsonObject();
            item.addProperty("role", message.role());
            item.addProperty("content", message.content());
            messages.add(item);
        }
        root.add("messages", messages);
        return gson.toJson(root);
    }

    public AiResponse extractResponse(String json) throws IOException {
        ChatCompletionResponse response = gson.fromJson(json, ChatCompletionResponse.class);
        if (response == null || response.choices == null || response.choices.isEmpty()) {
            throw new IOException("DeepSeek response did not contain choices");
        }
        Message message = response.choices.get(0).message;
        if (message == null || message.content == null) {
            throw new IOException("DeepSeek response did not contain replacement code");
        }
        return new AiResponse(stripMarkdownFences(message.content), usage(response.usage));
    }

    public String extractReplacement(String json) throws IOException {
        return extractResponse(json).replacementCode();
    }

    private String stripMarkdownFences(String content) {
        String trimmed = content.trim();
        if (!trimmed.startsWith("```")) {
            return content;
        }
        String withoutOpeningFence = trimmed.replaceFirst("^```[a-zA-Z0-9_-]*\\R?", "");
        return withoutOpeningFence.replaceFirst("\\R?```$", "");
    }

    private static String trimTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return "https://api.deepseek.com";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private static class ChatCompletionResponse {
        List<Choice> choices;
        Usage usage;
    }

    private static class Choice {
        Message message;
    }

    private static class Message {
        @SerializedName("content")
        String content;
    }

    private static class Usage {
        @SerializedName("prompt_tokens")
        int promptTokens;

        @SerializedName("completion_tokens")
        int completionTokens;

        @SerializedName("total_tokens")
        int totalTokens;
    }

    private TokenUsage usage(Usage usage) {
        if (usage == null) {
            return TokenUsage.empty();
        }
        return new TokenUsage(usage.promptTokens, usage.completionTokens, usage.totalTokens);
    }
}
