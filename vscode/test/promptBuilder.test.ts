import assert from 'node:assert/strict';
import test from 'node:test';
import { DeepSeekClient } from '../src/ai/DeepSeekClient';
import { ContextBuilder } from '../src/context/ContextBuilder';
import { PromptBuilder, systemPrompt } from '../src/prompts/PromptBuilder';
import { PromptType } from '../src/prompts/PromptType';

test('prompt builder includes selected code and strict output contract', () => {
  const context = {
    fileName: 'example.ts',
    language: 'typescript',
    selectedCode: 'return a+b;',
    nearbyContext: 'function add(a: number, b: number) {',
  };

  const prompt = new PromptBuilder().buildUserPrompt(
    PromptType.RewriteSelection,
    context,
    'Add spaces around operators.',
  );

  assert.match(prompt, /example\.ts/);
  assert.match(prompt, /return a\+b;/);
  assert.match(prompt, /Return only replacement code/);
  assert.equal(prompt.includes('```'), false);
});

test('system prompt prevents editing outside the selected region', () => {
  assert.match(systemPrompt, /Do not modify code outside the selected region\./);
});

test('context builder normalizes empty metadata', () => {
  const context = new ContextBuilder().buildForSelection('', '', '', '');

  assert.equal(context.fileName, 'unknown');
  assert.equal(context.language, 'unknown');
  assert.equal(context.selectedCode, '');
});

test('DeepSeek client serializes OpenAI-compatible request shape', () => {
  const json = new DeepSeekClient('https://api.deepseek.com').toJson({
    model: 'deepseek-v4-flash',
    temperature: 0.1,
    maxOutputTokens: 2048,
    messages: [
      { role: 'system', content: 'system' },
      { role: 'user', content: 'user' },
    ],
  });

  assert.deepEqual(JSON.parse(json), {
    model: 'deepseek-v4-flash',
    temperature: 0.1,
    max_tokens: 2048,
    messages: [
      { role: 'system', content: 'system' },
      { role: 'user', content: 'user' },
    ],
  });
});
