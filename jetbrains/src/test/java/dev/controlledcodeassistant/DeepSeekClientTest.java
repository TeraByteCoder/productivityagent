package dev.controlledcodeassistant;

import com.google.gson.JsonParser;
import dev.controlledcodeassistant.ai.AiResponse;
import dev.controlledcodeassistant.ai.AiRequest;
import dev.controlledcodeassistant.ai.DeepSeekClient;
import dev.controlledcodeassistant.settings.PromptCacheMode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeepSeekClientTest {
    @Test
    void serializesOpenAiCompatibleRequestShape() {
        AiRequest request = new AiRequest(
                "deepseek-v4-flash",
                0.1,
                2048,
                List.of(
                        new AiRequest.Message("system", "system"),
                        new AiRequest.Message("user", "user")
                )
        );

        var json = JsonParser.parseString(new DeepSeekClient("https://api.deepseek.com").toJson(request)).getAsJsonObject();

        assertEquals("deepseek-v4-flash", json.get("model").getAsString());
        assertEquals(0.1, json.get("temperature").getAsDouble());
        assertEquals(2048, json.get("max_tokens").getAsInt());
        assertEquals("system", json.getAsJsonArray("messages").get(0).getAsJsonObject().get("role").getAsString());
        assertEquals("user", json.getAsJsonArray("messages").get(1).getAsJsonObject().get("role").getAsString());
    }

    @Test
    void serializesPromptCacheKeyWhenConfigured() {
        AiRequest request = new AiRequest(
                "gpt-5-mini",
                0.1,
                2048,
                List.of(new AiRequest.Message("user", "user"))
        );

        var json = JsonParser.parseString(new DeepSeekClient(
                "https://api.openai.com/v1",
                "/chat/completions",
                true,
                PromptCacheMode.PROMPT_CACHE_KEY,
                "controlled-code-assistant"
        ).toJson(request)).getAsJsonObject();

        assertEquals("controlled-code-assistant", json.get("prompt_cache_key").getAsString());
    }

    @Test
    void serializesLocalCachePromptWhenConfigured() {
        AiRequest request = new AiRequest(
                "local-model",
                0.1,
                2048,
                List.of(new AiRequest.Message("user", "user"))
        );

        var json = JsonParser.parseString(new DeepSeekClient(
                "http://localhost:1234/v1",
                "/chat/completions",
                false,
                PromptCacheMode.CACHE_PROMPT,
                ""
        ).toJson(request)).getAsJsonObject();

        assertEquals(true, json.get("cache_prompt").getAsBoolean());
    }

    @Test
    void parsesReplacementAndTokenUsage() throws Exception {
        String responseJson = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "return a + b;"
                      }
                    }
                  ],
                  "usage": {
                    "prompt_tokens": 10,
                    "completion_tokens": 5,
                    "total_tokens": 15,
                    "prompt_cache_hit_tokens": 6,
                    "prompt_cache_miss_tokens": 4
                  }
                }
                """;

        AiResponse response = new DeepSeekClient("https://api.deepseek.com").extractResponse(responseJson);

        assertEquals("return a + b;", response.replacementCode());
        assertEquals(10, response.usage().promptTokens());
        assertEquals(5, response.usage().completionTokens());
        assertEquals(15, response.usage().totalTokens());
        assertEquals(6, response.usage().cachedPromptTokens());
        assertEquals(4, response.usage().cacheMissPromptTokens());
    }

    @Test
    void parsesOpenAiCachedTokensUsageShape() throws Exception {
        String responseJson = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "return a + b;"
                      }
                    }
                  ],
                  "usage": {
                    "prompt_tokens": 10,
                    "completion_tokens": 5,
                    "total_tokens": 15,
                    "prompt_tokens_details": {
                      "cached_tokens": 8
                    }
                  }
                }
                """;

        AiResponse response = new DeepSeekClient("https://api.deepseek.com").extractResponse(responseJson);

        assertEquals(8, response.usage().cachedPromptTokens());
    }
}
