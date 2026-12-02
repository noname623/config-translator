package ru.mirea.config;

import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

/**
 * Накапливает сообщения о синтаксических ошибках лексера и парсера ANTLR,
 * чтобы сообщить пользователю обо всех найденных ошибках сразу.
 */
public final class SyntaxErrorCollector extends BaseErrorListener {

    private static final String LINE_SEPARATOR = "\n";

    private final List<String> errors = new ArrayList<>();

    /**
     * Запоминает сообщение об ошибке с номером строки и столбца (с единицы).
     *
     * @param recognizer      лексер или парсер, обнаруживший ошибку
     * @param offendingSymbol символ, на котором возникла ошибка
     * @param line            номер строки, начиная с единицы
     * @param charPositionInLine позиция в строке, начиная с нуля
     * @param msg             сообщение ANTLR
     * @param e               исключение распознавания, может быть {@code null}
     */
    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
            int line, int charPositionInLine, String msg, RecognitionException e) {
        errors.add("Синтаксическая ошибка, строка " + line
                + ", столбец " + (charPositionInLine + 1) + ": " + msg);
    }

    /**
     * Сообщает, были ли зафиксированы ошибки.
     *
     * @return {@code true}, если найдена хотя бы одна ошибка
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * Формирует итоговый отчёт: по одной ошибке на строку.
     *
     * @return текст отчёта
     */
    public String report() {
        return String.join(LINE_SEPARATOR, errors);
    }
}
