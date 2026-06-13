import { SelectionContext } from '../context/ContextBuilder';
import { PromptType } from './PromptType';

export const systemPrompt = `You are a code transformation engine.
You transform only the selected code.
Return only the replacement code.
Do not use markdown fences.
Do not explain the change unless explicitly asked.
Preserve existing behavior unless the user explicitly asks for a behavior change.
Prefer minimal, readable changes.
Do not modify code outside the selected region.`;

export class PromptBuilder {
  public buildUserPrompt(promptType: PromptType, context: SelectionContext, userInstruction: string): string {
    const selectedLabel = this.selectedLabel(promptType);
    const task = this.task(promptType, context.language);

    return `File: ${context.fileName}
Language: ${context.language}

Nearby context:
${context.nearbyContext}

${selectedLabel}:
${context.selectedCode}

User instruction:
${userInstruction ?? ''}

${task}

Output contract:
Return only replacement code for the selected region.
Do not include markdown fences.
Do not include explanations.
Do not include unchanged surrounding context.`.trim();
  }

  private selectedLabel(promptType: PromptType): string {
    switch (promptType) {
      case PromptType.RewriteSelection:
        return 'Selected code';
      case PromptType.ImplementPseudocode:
        return 'Selected pseudocode';
      case PromptType.GenerateFunctionBody:
        return 'Selected function body';
    }
  }

  private task(promptType: PromptType, language: string): string {
    switch (promptType) {
      case PromptType.RewriteSelection:
        return 'Rewrite only the selected code according to the instruction.';
      case PromptType.ImplementPseudocode:
        return `Implement only the selected pseudocode as real ${language} code.`;
      case PromptType.GenerateFunctionBody:
        return 'Generate only the replacement function body. Preserve the surrounding function signature and code outside the selected region.';
    }
  }
}
