package ru.mirea.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Инструмент командной строки: читает конфигурацию из входного потока и
 * записывает XML в файл, путь к которому задан ключом {@code -o}.
 */
public final class Cli {

    /** Код возврата при успешной работе. */
    public static final int EXIT_OK = 0;

    /** Код возврата при синтаксической ошибке или ошибке трансляции. */
    public static final int EXIT_CONFIG_ERROR = 1;

    /** Код возврата при неверных аргументах командной строки. */
    public static final int EXIT_USAGE_ERROR = 2;

    /** Код возврата при ошибке чтения или записи. */
    public static final int EXIT_IO_ERROR = 3;

    private static final String BOM = "﻿";

    private final InputStream in;
    private final PrintStream out;
    private final PrintStream err;

    /**
     * Создаёт инструмент с заданными потоками ввода-вывода.
     *
     * @param in  входной поток с текстом конфигурации
     * @param out поток для справки
     * @param err поток для сообщений об ошибках
     */
    public Cli(InputStream in, PrintStream out, PrintStream err) {
        this.in = in;
        this.out = out;
        this.err = err;
    }

    /**
     * Выполняет программу.
     *
     * @param args аргументы командной строки
     * @return код возврата процесса
     */
    public int run(String[] args) {
        CliOptions options;
        try {
            options = CliOptions.parse(args);
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            err.println(CliOptions.USAGE);
            return EXIT_USAGE_ERROR;
        }
        if (options.help()) {
            out.println(CliOptions.USAGE);
            return EXIT_OK;
        }
        return translate(options.output());
    }

    private int translate(Path output) {
        try {
            String source = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            if (source.startsWith(BOM)) {
                source = source.substring(BOM.length());
            }
            String xml = new XmlRenderer().render(new ConfigCompiler().compile(source));
            Files.writeString(output, xml, StandardCharsets.UTF_8);
            return EXIT_OK;
        } catch (ConfigException e) {
            err.println(e.getMessage());
            return EXIT_CONFIG_ERROR;
        } catch (IOException e) {
            err.println("Ошибка ввода-вывода: " + e.getMessage());
            return EXIT_IO_ERROR;
        }
    }
}
