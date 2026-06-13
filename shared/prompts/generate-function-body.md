# Generate Function Body Prompt

Use this prompt when the selected region is an empty or placeholder function
body that should be replaced.

## Inputs

- `fileName`: current file name.
- `language`: detected programming language.
- `selectedCode`: exact selected function body or placeholder.
- `nearbyContext`: nearby code context, or empty when disabled.
- `userInstruction`: function behavior instruction.

## User Prompt Template

File: {{fileName}}
Language: {{language}}

Nearby context:
{{nearbyContext}}

Selected function body:
{{selectedCode}}

User instruction:
{{userInstruction}}

Generate only the replacement function body. Preserve the surrounding function
signature and code outside the selected region.

Output contract:
Return only replacement code for the selected region.
Do not include markdown fences.
Do not include explanations.
Do not include unchanged surrounding context.
