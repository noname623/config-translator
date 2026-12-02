package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Тесты инструмента командной строки и разбора его ключей.
 */
class CliTest {

    private static final String EXPECTED_XML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <config>
              <array>
                <number>1</number>
                <number>2</number>
              </array>
            </config>
            """;

    @TempDir
    Path dir;

    private record Result(int code, String out, String err) {
    }

    private static Result run(String input, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        Cli cli = new Cli(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        int code = cli.run(args);
        return new Result(code, out.toString(StandardCharsets.UTF_8),
                err.toString(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("успешная трансляция записывает XML в файл из ключа -o")
    void writesXmlToFile() throws IOException {
        Path target = dir.resolve("out.xml");
        Result result = run("x := 1\n{^[x], 2}", "-o", target.toString());
        assertEquals(Cli.EXIT_OK, result.code());
        assertEquals(EXPECTED_XML, Files.readString(target, StandardCharsets.UTF_8));
        assertEquals("", result.err());
    }

    @Test
    @DisplayName("длинная форма ключа --output")
    void longOutputKey() throws IOException {
        Path target = dir.resolve("long.xml");
        Result result = run("{1, 2}", "--output", target.toString());
        assertEquals(Cli.EXIT_OK, result.code());
        assertEquals(EXPECTED_XML, Files.readString(target, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("справка имеет приоритет: трансляция не выполняется, файл не создаётся")
    void helpHasPriority() throws IOException {
        Path target = dir.resolve("order.xml");
        Result result = run("{1, 2}", "-o", target.toString(), "-h");
        assertEquals(Cli.EXIT_OK, result.code());
        assertFalse(Files.exists(target));
    }

    @Test
    @DisplayName("BOM в начале входа игнорируется")
    void byteOrderMarkIsIgnored() throws IOException {
        Path target = dir.resolve("bom.xml");
        Result result = run("﻿{1, 2}", "-o", target.toString());
        assertEquals(Cli.EXIT_OK, result.code());
        assertEquals(EXPECTED_XML, Files.readString(target, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("синтаксическая ошибка: сообщение в stderr, файл не создаётся")
    void syntaxErrorDoesNotCreateFile() {
        Path target = dir.resolve("bad.xml");
        Result result = run("{1 2}", "-o", target.toString());
        assertEquals(Cli.EXIT_CONFIG_ERROR, result.code());
        assertTrue(result.err().contains("Синтаксическая ошибка"), result.err());
        assertFalse(Files.exists(target));
    }

    @Test
    @DisplayName("ошибка трансляции: неопределённая константа")
    void translationError() {
        Path target = dir.resolve("undefined.xml");
        Result result = run("^[nope]", "-o", target.toString());
        assertEquals(Cli.EXIT_CONFIG_ERROR, result.code());
        assertTrue(result.err().contains("не определена"), result.err());
        assertFalse(Files.exists(target));
    }

    @Test
    @DisplayName("без ключа -o программа сообщает об ошибке использования")
    void missingOutputKey() {
        Result result = run("1");
        assertEquals(Cli.EXIT_USAGE_ERROR, result.code());
        assertTrue(result.err().contains("-o"), result.err());
    }

    @Test
    @DisplayName("неизвестный ключ")
    void unknownOption() {
        Result result = run("1", "--bogus");
        assertEquals(Cli.EXIT_USAGE_ERROR, result.code());
        assertTrue(result.err().contains("--bogus"), result.err());
    }

    @Test
    @DisplayName("ключ -o без пути")
    void outputKeyWithoutValue() {
        Result result = run("1", "-o");
        assertEquals(Cli.EXIT_USAGE_ERROR, result.code());
    }

    @Test
    @DisplayName("справка выводится в stdout")
    void help() {
        Result result = run("", "--help");
        assertEquals(Cli.EXIT_OK, result.code());
        assertTrue(result.out().contains("Использование"), result.out());
    }

    @Test
    @DisplayName("ошибка записи: каталога назначения не существует")
    void unwritableTarget() {
        Path target = dir.resolve("no/such/dir/out.xml");
        Result result = run("1", "-o", target.toString());
        assertEquals(Cli.EXIT_IO_ERROR, result.code());
        assertTrue(result.err().contains("Ошибка ввода-вывода"), result.err());
    }

    @Test
    @DisplayName("разбор ключей: короткая и длинная формы")
    void parsesOptions() {
        assertEquals(Path.of("a.xml"), CliOptions.parse(new String[] {"-o", "a.xml"}).output());
        assertEquals(Path.of("b.xml"),
                CliOptions.parse(new String[] {"--output", "b.xml"}).output());
        assertTrue(CliOptions.parse(new String[] {"-h"}).help());
    }

    @Test
    @DisplayName("разбор ключей: некорректные аргументы")
    void rejectsInvalidOptions() {
        assertThrows(IllegalArgumentException.class, () -> CliOptions.parse(new String[] {}));
        assertThrows(IllegalArgumentException.class,
                () -> CliOptions.parse(new String[] {"-o"}));
        assertThrows(IllegalArgumentException.class,
                () -> CliOptions.parse(new String[] {"-o", "a.xml", "extra"}));
    }
}
