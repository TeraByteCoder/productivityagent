package dev.controlledcodeassistant;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import dev.controlledcodeassistant.context.CodeRange;
import dev.controlledcodeassistant.context.FunctionRangeDetector;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FunctionRangeDetectorTest {
    @Test
    void detectsOuterFunctionWhenCaretIsInsideNestedBlock() {
        String code = """
                class Example {
                    // old comment
                    int add(int a, int b) {
                        if (a > 0) {
                            return a + b;
                        }
                        return b;
                    }
                }
                """;
        Document document = document(code);
        int caretOffset = code.indexOf("return a + b");
        Editor editor = editor(document, caretOffset);

        Optional<CodeRange> range = new FunctionRangeDetector().detectFunctionAtCaret(editor, true);

        assertTrue(range.isPresent());
        assertTrue(range.get().text().contains("// old comment"));
        assertTrue(range.get().text().contains("int add(int a, int b)"));
        assertTrue(range.get().text().contains("if (a > 0)"));
        assertEquals(false, range.get().text().contains("class Example"));
    }

    private Editor editor(Document document, int caretOffset) {
        return (Editor) Proxy.newProxyInstance(
                Editor.class.getClassLoader(),
                new Class<?>[]{Editor.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getDocument" -> document;
                    case "getCaretModel" -> caretModel(caretOffset);
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private Document document(String text) {
        return (Document) Proxy.newProxyInstance(
                Document.class.getClassLoader(),
                new Class<?>[]{Document.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getText" -> text;
                    case "getTextLength" -> text.length();
                    case "getLineCount" -> lineCount(text);
                    case "getLineNumber" -> lineNumber(text, (int) args[0]);
                    case "getLineStartOffset" -> lineStartOffset(text, (int) args[0]);
                    case "getLineEndOffset" -> lineEndOffset(text, (int) args[0]);
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private int lineCount(String text) {
        return (int) text.chars().filter(character -> character == '\n').count() + 1;
    }

    private int lineNumber(String text, int offset) {
        int line = 0;
        for (int index = 0; index < Math.min(offset, text.length()); index++) {
            if (text.charAt(index) == '\n') {
                line++;
            }
        }
        return line;
    }

    private int lineStartOffset(String text, int line) {
        if (line == 0) {
            return 0;
        }
        int currentLine = 0;
        for (int index = 0; index < text.length(); index++) {
            if (text.charAt(index) == '\n') {
                currentLine++;
                if (currentLine == line) {
                    return index + 1;
                }
            }
        }
        return text.length();
    }

    private int lineEndOffset(String text, int line) {
        int start = lineStartOffset(text, line);
        int newline = text.indexOf('\n', start);
        return newline < 0 ? text.length() : newline;
    }

    private Object caretModel(int caretOffset) {
        try {
            Class<?> caretModelClass = Class.forName("com.intellij.openapi.editor.CaretModel");
            return Proxy.newProxyInstance(
                    caretModelClass.getClassLoader(),
                    new Class<?>[]{caretModelClass},
                    (proxy, method, args) -> {
                        if (method.getName().equals("getOffset")) {
                            return caretOffset;
                        }
                        throw new UnsupportedOperationException(method.getName());
                    }
            );
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
