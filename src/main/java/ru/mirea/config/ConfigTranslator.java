package ru.mirea.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.antlr.v4.runtime.Token;
import ru.mirea.config.parser.ConfigBaseVisitor;
import ru.mirea.config.parser.ConfigParser;

/**
 * Обходит дерево разбора, объявляет константы и вычисляет их использование
 * на этапе трансляции. Константа вычисляется в момент объявления, поэтому
 * ссылаться можно только на уже объявленные константы.
 */
public final class ConfigTranslator extends ConfigBaseVisitor<Value> {

    private final Map<String, Value> constants = new HashMap<>();

    /**
     * Транслирует корень дерева разбора.
     *
     * @param tree дерево разбора правила {@code config}
     * @return значения верхнего уровня; объявления констант пропускаются
     * @throws ConfigException если константа не определена или объявлена повторно
     */
    public List<Value> translate(ConfigParser.ConfigContext tree) {
        List<Value> result = new ArrayList<>();
        for (ConfigParser.ItemContext item : tree.item()) {
            if (item.declaration() != null) {
                declare(item.declaration());
            } else {
                result.add(visit(item.value()));
            }
        }
        return result;
    }

    /**
     * Вычисляет число: его запись сохраняется без изменений.
     *
     * @param ctx узел числа
     * @return числовое значение
     */
    @Override
    public Value visitNumberValue(ConfigParser.NumberValueContext ctx) {
        return new Value.NumberValue(ctx.NUMBER().getText());
    }

    /**
     * Вычисляет массив, рекурсивно вычисляя его элементы.
     *
     * @param ctx узел массива
     * @return значение-массив
     */
    @Override
    public Value visitArrayValue(ConfigParser.ArrayValueContext ctx) {
        List<Value> items = new ArrayList<>();
        for (ConfigParser.ValueContext child : ctx.value()) {
            items.add(visit(child));
        }
        return new Value.ArrayValue(items);
    }

    /**
     * Подставляет значение ранее объявленной константы.
     *
     * @param ctx узел вычисления константы {@code ^[имя]}
     * @return значение константы
     * @throws ConfigException если константа не определена
     */
    @Override
    public Value visitConstantRef(ConfigParser.ConstantRefContext ctx) {
        Token token = ctx.NAME().getSymbol();
        Value value = constants.get(token.getText());
        if (value == null) {
            throw error(token, "константа '" + token.getText() + "' не определена");
        }
        return value;
    }

    private void declare(ConfigParser.DeclarationContext ctx) {
        Token token = ctx.NAME().getSymbol();
        String name = token.getText();
        if (constants.containsKey(name)) {
            throw error(token, "константа '" + name + "' уже объявлена");
        }
        constants.put(name, visit(ctx.value()));
    }

    private static ConfigException error(Token token, String message) {
        return new ConfigException("Ошибка трансляции, строка " + token.getLine()
                + ", столбец " + (token.getCharPositionInLine() + 1) + ": " + message);
    }
}
