import { AiRequest, AiResponse } from './types';

export interface AiClient {
  complete(request: AiRequest, apiKey: string): Promise<AiResponse>;
}
