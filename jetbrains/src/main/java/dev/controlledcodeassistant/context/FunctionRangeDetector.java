package dev.controlledcodeassistant.context;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;

import java.util.Optional;

public class FunctionRangeDetector {
    public Optional<CodeRange> detectFunctionAtCaret(Editor editor, boolean includeLeadingComment) {
        Document document = editor.getDocument();
        String text = document.getText();
        int caretOffset = editor.getCaretModel().getOffset();
        int openingBrace = findEnclosingFunctionOpeningBrace(document, text, caretOffset);
        if (openingBrace < 0) {
            return Optional.empty();
        }

        int closingBrace = findMatchingClosingBrace(text, openingBrace);
        if (closingBrace < 0 || caretOffset > closingBrace) {
            return Optional.empty();
        }

        int startLine = declarationStartLine(document, openingBrace);
        if (includeLeadingComment) {
            startLine = leadingCommentStartLine(document, startLine);
        }

        int startOffset = document.getLineStartOffset(startLine);
        int endOffset = Math.min(text.length(), closingBrace + 1);
        return Optional.of(new CodeRange(startOffset, endOffset, text.substring(startOffset, endOffset), true));
    }

    public CodeRange includeLeadingComment(Document document, CodeRange range) {
        int startLine = document.getLineNumber(range.startOffset());
        int commentStartLine = leadingCommentStartLine(document, startLine);
        if (commentStartLine == startLine) {
            return range;
        }
        int startOffset = document.getLineStartOffset(commentStartLine);
        String text = document.getText().substring(startOffset, range.endOffset());
        return new CodeRange(startOffset, range.endOffset(), text, range.autoDetected());
    }

    private int findEnclosingFunctionOpeningBrace(Document document, String text, int caretOffset) {
        int[] openingBraces = new int[Math.max(1, text.length())];
        int count = 0;
        int safeOffset = Math.min(caretOffset, text.length() - 1);
        for (int index = 0; index <= safeOffset; index++) {
            char current = text.charAt(index);
            if (current == '{') {
                openingBraces[count++] = index;
            } else if (current == '}' && count > 0) {
                count--;
            }
        }

        for (int index = count - 1; index >= 0; index--) {
            int openingBrace = openingBraces[index];
            int closingBrace = findMatchingClosingBrace(text, openingBrace);
            if (closingBrace >= caretOffset && looksLikeFunctionDeclaration(document, openingBrace)) {
                return openingBrace;
            }
        }
        return -1;
    }

    private boolean looksLikeFunctionDeclaration(Document document, int openingBrace) {
        int startLine = declarationStartLine(document, openingBrace);
        int braceLine = document.getLineNumber(openingBrace);
        StringBuilder declaration = new StringBuilder();
        for (int line = startLine; line <= braceLine; line++) {
            declaration.append(lineText(document, line).trim()).append(" ");
        }
        String normalized = declaration.toString().trim();
        String lower = normalized.toLowerCase();
        return normalized.contains("(")
                && normalized.contains(")")
                && !lower.startsWith("if ")
                && !lower.startsWith("if(")
                && !lower.startsWith("for ")
                && !lower.startsWith("for(")
                && !lower.startsWith("while ")
                && !lower.startsWith("while(")
                && !lower.startsWith("switch ")
                && !lower.startsWith("switch(")
                && !lower.startsWith("catch ")
                && !lower.startsWith("catch(")
                && !lower.startsWith("try")
                && !lower.startsWith("else")
                && !lower.startsWith("do ")
                && !lower.startsWith("synchronized ");
    }

    private int findMatchingClosingBrace(String text, int openingBrace) {
        int balance = 0;
        for (int index = openingBrace; index < text.length(); index++) {
            char current = text.charAt(index);
            if (current == '{') {
                balance++;
            } else if (current == '}') {
                balance--;
                if (balance == 0) {
                    return index;
                }
            }
        }
        return -1;
    }

    private int declarationStartLine(Document document, int openingBrace) {
        int line = document.getLineNumber(openingBrace);
        while (line > 0) {
            String previous = lineText(document, line - 1).trim();
            if (previous.isBlank() || isCommentLine(previous)) {
                break;
            }
            if (previous.startsWith("@") || previous.endsWith(",") || previous.endsWith("(") || previous.contains("(")) {
                line--;
                continue;
            }
            break;
        }
        return line;
    }

    private int leadingCommentStartLine(Document document, int declarationStartLine) {
        int line = declarationStartLine - 1;
        while (line >= 0 && lineText(document, line).trim().isBlank()) {
            line--;
        }
        if (line < 0 || !isCommentLine(lineText(document, line).trim())) {
            return declarationStartLine;
        }

        while (line > 0) {
            String previous = lineText(document, line - 1).trim();
            if (!isCommentLine(previous) && !isBlockCommentBoundary(previous)) {
                break;
            }
            line--;
            if (previous.startsWith("/**") || previous.startsWith("/*")) {
                break;
            }
        }
        return line;
    }

    private boolean isCommentLine(String line) {
        return line.startsWith("//")
                || line.startsWith("*")
                || line.startsWith("/*")
                || line.startsWith("/**")
                || line.endsWith("*/");
    }

    private boolean isBlockCommentBoundary(String line) {
        return line.startsWith("/*") || line.startsWith("/**") || line.endsWith("*/");
    }

    private String lineText(Document document, int line) {
        return document.getText().substring(document.getLineStartOffset(line), document.getLineEndOffset(line));
    }
}
