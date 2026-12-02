package ru.mirea.config;

import java.util.List;

/**
 * Формирует XML-документ по списку значений верхнего уровня.
 *
 * <p>Число записывается как {@code <number>}, массив как {@code <array>},
 * корневой элемент называется {@code config}. Текст числа состоит только из
 * цифр, точки, знаков и буквы экспоненты, поэтому экранирование не требуется.
 */
public final class XmlRenderer {

    private static final String DECLARATION = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
    private static final String INDENT = "  ";

    /**
     * Строит текст XML-документа.
     *
     * @param values значения верхнего уровня
     * @return XML с отступами; строки разделены символом {@code \n}
     */
    public String render(List<Value> values) {
        StringBuilder out = new StringBuilder(DECLARATION).append('\n');
        if (values.isEmpty()) {
            return out.append("<config/>\n").toString();
        }
        out.append("<config>\n");
        for (Value value : values) {
            writeValue(value, 1, out);
        }
        return out.append("</config>\n").toString();
    }

    private void writeValue(Value value, int depth, StringBuilder out) {
        switch (value) {
            case Value.NumberValue number -> writeNumber(number, depth, out);
            case Value.ArrayValue array -> writeArray(array, depth, out);
        }
    }

    private void writeNumber(Value.NumberValue number, int depth, StringBuilder out) {
        out.append(INDENT.repeat(depth))
                .append("<number>").append(number.text()).append("</number>\n");
    }

    private void writeArray(Value.ArrayValue array, int depth, StringBuilder out) {
        String indent = INDENT.repeat(depth);
        if (array.items().isEmpty()) {
            out.append(indent).append("<array/>\n");
            return;
        }
        out.append(indent).append("<array>\n");
        for (Value item : array.items()) {
            writeValue(item, depth + 1, out);
        }
        out.append(indent).append("</array>\n");
    }
}
