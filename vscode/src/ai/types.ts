export interface AiMessage {
  role: 'system' | 'user';
  content: string;
}

export interface AiRequest {
  model: string;
  temperature: number;
  maxOutputTokens: number;
  messages: AiMessage[];
}

export interface AiResponse {
  replacementCode: string;
}

export interface AssistantSettings {
  model: string;
  baseUrl: string;
  temperature: number;
  maxOutputTokens: number;
  includeNearbyContext: boolean;
}
