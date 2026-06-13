# Rewrite Selection Prompt

Use this prompt when the developer wants to rewrite selected code.

## Inputs

- `fileName`: current file name.
- `language`: detected programming language.
- `selectedCode`: exact selected code.
- `nearbyContext`: nearby code context, or empty when disabled.
- `userInstruction`: short user instruction.

## User Prompt Template

File: {{fileName}}
Language: {{language}}

Nearby context:
{{nearbyContext}}

Selected code:
{{selectedCode}}

User instruction:
{{userInstruction}}

Rewrite only the selected code according to the instruction.

Output contract:
Return only replacement code for the selected region.
Do not include markdown fences.
Do not include explanations.
Do not include unchanged surrounding context.
