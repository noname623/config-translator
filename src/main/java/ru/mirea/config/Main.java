package ru.mirea.config;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Точка входа в приложение.
 */
public final class Main {

    private Main() {
    }

    /**
     * Запускает транслятор со стандартными потоками ввода-вывода.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.exit(new Cli(System.in, out, err).run(args));
    }
}
