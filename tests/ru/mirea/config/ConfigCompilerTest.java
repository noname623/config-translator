package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Тесты разбора и трансляции: числа, массивы, константы, вложенность, ошибки.
 */
class ConfigCompilerTest {

    private static Value num(String text) {
        return new Value.NumberValue(text);
    }

    private static Value arr(Value... items) {
        return new Value.ArrayValue(List.of(items));
    }

    private static List<Value> compile(String source) {
        return new ConfigCompiler().compile(source);
    }

    private static ConfigException failure(String source) {
        return assertThrows(ConfigException.class, () -> compile(source));
    }

    @ParameterizedTest(name = "число {0}")
    @ValueSource(strings = {
        "0", "42", "007", "-7", "3.14", "-0.5", "1.", "-2.", ".5", "-.25",
        "1e5", "1E5", "1e+5", "1e-5", "-2.5E-3", "3.e+2", ".5e1"
    })
    @DisplayName("числа всех допустимых форм сохраняют исходную запись")
    void parsesNumbers(String text) {
        assertEquals(List.of(num(text)), compile(text));
    }

    @Test
    @DisplayName("пустой вход даёт пустой результат")
    void emptyInput() {
        assertEquals(List.of(), compile(""));
        assertEquals(List.of(), compile("  \n\t "));
    }

    @Test
    @DisplayName("несколько значений верхнего уровня идут по порядку")
    void topLevelSequence() {
        assertEquals(List.of(num("1"), arr(num("2")), num("3")), compile("1 {2}\n3"));
    }

    @Test
    @DisplayName("массивы: пустой, плоский, без пробелов, многострочный")
    void parsesArrays() {
        assertEquals(List.of(arr()), compile("{}"));
        assertEquals(List.of(arr()), compile("{ }"));
        assertEquals(List.of(arr(num("1"))), compile("{1}"));
        assertEquals(List.of(arr(num("1"), num("2"), num("3"))), compile("{1, 2, 3}"));
        assertEquals(List.of(arr(num("1"), num("-2"))), compile("{1,-2}"));
        assertEquals(List.of(arr(num("1"), num("2"))), compile("{\n  1,\n  2\n}"));
    }

    @Test
    @DisplayName("вложенные массивы любой глубины")
    void parsesNestedArrays() {
        assertEquals(
                List.of(arr(num("1"), arr(num("2"), arr(num("3"))), arr())),
                compile("{1, {2, {3}}, {}}"));
        assertEquals(List.of(arr(arr(arr(arr())))), compile("{{{{}}}}"));
    }

    @Test
    @DisplayName("объявление константы не попадает в результат")
    void declarationProducesNoOutput() {
        assertEquals(List.of(), compile("x := 5"));
        assertEquals(List.of(), compile("x := {1, {2}}\ny := 3"));
    }

    @Test
    @DisplayName("константа-число подставляется на верхнем уровне")
    void numberConstant() {
        assertEquals(List.of(num("5")), compile("x := 5\n^[x]"));
        assertEquals(List.of(num("-1.5e3")), compile("x := -1.5e3\n^[x]"));
    }

    @Test
    @DisplayName("объявление допускает запись без пробелов")
    void declarationWithoutSpaces() {
        assertEquals(List.of(num("1")), compile("x:=1^[x]"));
    }

    @Test
    @DisplayName("константа внутри массива и вложенных массивов")
    void constantInsideArrays() {
        assertEquals(List.of(arr(num("1"), num("1"))), compile("x := 1\n{^[x], ^[x]}"));
        assertEquals(List.of(arr(arr(num("9")))), compile("x := 9\n{{^[x]}}"));
    }

    @Test
    @DisplayName("константа может хранить массив, в том числе вложенный")
    void arrayConstant() {
        assertEquals(List.of(arr(num("1"), arr(num("2")))), compile("a := {1, {2}}\n^[a]"));
    }

    @Test
    @DisplayName("константа может ссылаться на ранее объявленные константы")
    void constantReferencesConstant() {
        String source = "a := 1\nb := {^[a], 2}\nc := {^[b], ^[a]}\n^[c]";
        assertEquals(List.of(arr(arr(num("1"), num("2")), num("1"))), compile(source));
    }

    @Test
    @DisplayName("объявления и значения можно чередовать")
    void declarationsInterleavedWithValues() {
        assertEquals(List.of(num("1"), num("2"), num("3")), compile("1\nx := 2\n^[x]\n3"));
    }

    @Test
    @DisplayName("имена различаются по регистру")
    void namesAreCaseSensitive() {
        assertEquals(List.of(num("1"), num("2")), compile("A := 1\na := 2\n^[A] ^[a]"));
    }

    @Test
    @DisplayName("имя может совпадать с буквой экспоненты")
    void nameEqualToExponentLetter() {
        assertEquals(List.of(num("1e5")), compile("e := 1e5\n^[e]"));
    }

    @ParameterizedTest(name = "синтаксическая ошибка: {0}")
    @ValueSource(strings = {
        "{1, 2", "{1 2}", "{1,}", "{,1}", "1}", "{", "x", "x :=", ":= 1",
        "^[x", "^[]", "^[1]", "^[x] ]", "-", "- 5", "@", "1 + 2", "x = 1",
        "{x := 1}", "\"str\"", "x := y := 1", "x := ^[", "1e"
    })
    @DisplayName("некорректный текст вызывает ConfigException")
    void syntaxErrors(String source) {
        ConfigException e = failure(source);
        assertTrue(e.getMessage().contains("Синтаксическая ошибка"), e.getMessage());
    }

    @Test
    @DisplayName("сообщение о синтаксической ошибке содержит номер строки")
    void syntaxErrorHasLine() {
        assertTrue(failure("1\n{1 2}").getMessage().contains("строка 2"));
        assertTrue(failure("{1,}").getMessage().contains("строка 1"));
    }

    @Test
    @DisplayName("об ошибках лексера сообщается по каждой строке")
    void lexerErrorsAreAllReported() {
        String message = failure("@\n#").getMessage();
        assertTrue(message.contains("строка 1"), message);
        assertTrue(message.contains("строка 2"), message);
    }

    @Test
    @DisplayName("неопределённая константа")
    void undefinedConstant() {
        ConfigException e = failure("^[nope]");
        assertEquals("Ошибка трансляции, строка 1, столбец 3: "
                + "константа 'nope' не определена", e.getMessage());
    }

    @Test
    @DisplayName("константу нельзя использовать до объявления")
    void useBeforeDeclaration() {
        assertTrue(failure("^[x]\nx := 1").getMessage().contains("не определена"));
    }

    @Test
    @DisplayName("константа не может ссылаться на себя")
    void selfReference() {
        assertTrue(failure("x := ^[x]").getMessage().contains("не определена"));
    }

    @Test
    @DisplayName("неопределённая константа внутри вложенного массива")
    void undefinedConstantInsideArray() {
        assertTrue(failure("{1, {^[missing]}}").getMessage().contains("missing"));
    }

    @Test
    @DisplayName("повторное объявление константы")
    void redeclaration() {
        ConfigException e = failure("x := 1\nx := 2");
        assertEquals("Ошибка трансляции, строка 2, столбец 1: "
                + "константа 'x' уже объявлена", e.getMessage());
    }
}
