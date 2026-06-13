#!/usr/bin/env python3
from pathlib import Path


ROOT = Path(__file__).parent

SYSTEM_PROMPT = """You are a code transformation engine.
You transform only the selected code.
Return only the replacement code.
Do not use markdown fences.
Do not explain the change unless explicitly asked.
Preserve existing behavior unless the user explicitly asks for a behavior change.
Prefer minimal, readable changes.
Do not modify code outside the selected region."""


def build_prompt(file_name: str, language: str, selected_code: str) -> str:
    return f"""File: {file_name}
Language: {language}

Nearby context:


Selected code:
{selected_code}

User instruction:
Make the selected code clearer without changing behavior.

Rewrite only the selected code according to the instruction.

Output contract:
Return only replacement code for the selected region.
Do not include markdown fences.
Do not include explanations.
Do not include unchanged surrounding context."""


def main() -> int:
    fixtures = [
        ROOT / "fixtures/java/rewrite_selection_input.java",
        ROOT / "fixtures/java/implement_pseudocode_input.java",
        ROOT / "fixtures/python/rewrite_selection_input.py",
    ]

    for fixture in fixtures:
        if not fixture.exists():
            raise FileNotFoundError(f"Missing fixture: {fixture}")
        prompt = build_prompt(fixture.name, fixture.suffix.lstrip("."), fixture.read_text())
        assert "Return only replacement code" in prompt
        assert "Do not include markdown fences" in prompt
        assert "```" not in prompt

    assert "Do not modify code outside the selected region." in SYSTEM_PROMPT
    print(f"Eval checks passed for {len(fixtures)} fixtures.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
