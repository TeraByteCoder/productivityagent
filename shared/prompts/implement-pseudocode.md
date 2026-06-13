# Implement Pseudocode Prompt

Use this prompt when the selected region contains pseudocode or comments that
should become real code.

## Inputs

- `fileName`: current file name.
- `language`: detected programming language.
- `selectedCode`: exact selected pseudocode.
- `nearbyContext`: nearby code context, or empty when disabled.
- `userInstruction`: optional implementation guidance.

## User Prompt Template

File: {{fileName}}
Language: {{language}}

Nearby context:
{{nearbyContext}}

Selected pseudocode:
{{selectedCode}}

User instruction:
{{userInstruction}}

Implement only the selected pseudocode as real {{language}} code.

Output contract:
Return only replacement code for the selected region.
Do not include markdown fences.
Do not include explanations.
Do not include unchanged surrounding context.
