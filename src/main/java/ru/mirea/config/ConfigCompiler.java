package ru.mirea.config;

import java.util.List;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import ru.mirea.config.parser.ConfigLexer;
import ru.mirea.config.parser.ConfigParser;

/**
 * Фасад разбора и трансляции: превращает текст на учебном конфигурационном
 * языке в список значений верхнего уровня.
 */
public final class ConfigCompiler {

    /**
     * Разбирает исходный текст с помощью ANTLR и вычисляет константы.
     *
     * @param source текст конфигурации
     * @return значения верхнего уровня в порядке следования; объявления
     *         констант в результат не попадают
     * @throws ConfigException при синтаксической ошибке или ошибке трансляции
     */
    public List<Value> compile(String source) {
        SyntaxErrorCollector errors = new SyntaxErrorCollector();
        ConfigLexer lexer = new ConfigLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);

        ConfigParser parser = new ConfigParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(errors);

        ConfigParser.ConfigContext tree = parser.config();
        if (errors.hasErrors()) {
            throw new ConfigException(errors.report());
        }
        return new ConfigTranslator().translate(tree);
    }
}
