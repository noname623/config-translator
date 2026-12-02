package ru.mirea.config;

import java.nio.file.Path;

/**
 * Параметры командной строки.
 *
 * @param output путь к выходному XML-файлу; {@code null}, если запрошена справка
 * @param help   {@code true}, если нужно только вывести справку
 */
public record CliOptions(Path output, boolean help) {

    /** Текст справки по использованию. */
    public static final String USAGE = String.join("\n",
            "Использование: config-translator -o <файл.xml> < вход.cfg",
            "",
            "Читает конфигурацию со стандартного ввода и записывает XML в файл.",
            "",
            "Ключи:",
            "  -o, --output <путь>  путь к выходному XML-файлу (обязательный)",
            "  -h, --help           показать эту справку");

    /**
     * Разбирает аргументы командной строки.
     *
     * @param args аргументы {@code main}
     * @return разобранные параметры
     * @throws IllegalArgumentException при неизвестном ключе, отсутствии
     *         значения ключа или отсутствии обязательного ключа {@code -o}
     */
    public static CliOptions parse(String[] args) {
        Path output = null;
        boolean help = false;
        int index = 0;
        while (index < args.length) {
            String arg = args[index];
            switch (arg) {
                case "-h", "--help" -> help = true;
                case "-o", "--output" -> {
                    index++;
                    output = requireValue(args, index, arg);
                }
                default -> throw new IllegalArgumentException("Неизвестный параметр: " + arg);
            }
            index++;
        }
        if (!help && output == null) {
            throw new IllegalArgumentException("Не указан обязательный ключ -o/--output");
        }
        return new CliOptions(output, help);
    }

    private static Path requireValue(String[] args, int index, String key) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Для ключа " + key + " не указан путь");
        }
        return Path.of(args[index]);
    }
}
