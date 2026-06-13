import { AiClient } from './AiClient';
import { AiRequest, AiResponse } from './types';

interface ChatCompletionResponse {
  choices?: Array<{
    message?: {
      content?: string;
    };
  }>;
}

export class DeepSeekClient implements AiClient {
  public constructor(private readonly baseUrl: string) {}

  public async complete(request: AiRequest, apiKey: string): Promise<AiResponse> {
    const response = await fetch(`${this.trimTrailingSlash(this.baseUrl)}/chat/completions`, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${apiKey}`,
        'Content-Type': 'application/json',
      },
      body: this.toJson(request),
    });

    if (!response.ok) {
      throw new Error(`DeepSeek request failed with HTTP ${response.status}`);
    }

    const body = (await response.json()) as ChatCompletionResponse;
    const replacementCode = body.choices?.[0]?.message?.content;
    if (replacementCode === undefined) {
      throw new Error('DeepSeek response did not contain replacement code');
    }

    return { replacementCode: this.stripMarkdownFences(replacementCode) };
  }

  public toJson(request: AiRequest): string {
    return JSON.stringify({
      model: request.model,
      temperature: request.temperature,
      max_tokens: request.maxOutputTokens,
      messages: request.messages,
    });
  }

  private trimTrailingSlash(value: string): string {
    return value.endsWith('/') ? value.slice(0, -1) : value;
  }

  private stripMarkdownFences(value: string): string {
    const trimmed = value.trim();
    if (!trimmed.startsWith('```')) {
      return value;
    }
    return trimmed.replace(/^```[a-zA-Z0-9_-]*\r?\n?/, '').replace(/\r?\n?```$/, '');
  }
}
