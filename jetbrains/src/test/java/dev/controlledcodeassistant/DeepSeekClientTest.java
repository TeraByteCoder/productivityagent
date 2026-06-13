package dev.controlledcodeassistant;

import com.google.gson.JsonParser;
import dev.controlledcodeassistant.ai.AiResponse;
import dev.controlledcodeassistant.ai.AiRequest;
import dev.controlledcodeassistant.ai.DeepSeekClient;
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
                    "total_tokens": 15
                  }
                }
                """;

        AiResponse response = new DeepSeekClient("https://api.deepseek.com").extractResponse(responseJson);

        assertEquals("return a + b;", response.replacementCode());
        assertEquals(10, response.usage().promptTokens());
        assertEquals(5, response.usage().completionTokens());
        assertEquals(15, response.usage().totalTokens());
    }
}
