package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Тесты формирования XML.
 */
class XmlRendererTest {

    private static Value num(String text) {
        return new Value.NumberValue(text);
    }

    private static Value arr(Value... items) {
        return new Value.ArrayValue(List.of(items));
    }

    private static String render(Value... values) {
        return new XmlRenderer().render(List.of(values));
    }

    @Test
    @DisplayName("пустой список значений")
    void emptyConfig() {
        String expected = """
                <?xml version="1.0" encoding="UTF-8"?>
                <config/>
                """;
        assertEquals(expected, render());
    }

    @Test
    @DisplayName("число")
    void singleNumber() {
        String expected = """
                <?xml version="1.0" encoding="UTF-8"?>
                <config>
                  <number>1</number>
                </config>
                """;
        assertEquals(expected, render(num("1")));
    }

    @Test
    @DisplayName("пустой массив записывается самозакрывающимся элементом")
    void emptyArray() {
        String expected = """
                <?xml version="1.0" encoding="UTF-8"?>
                <config>
                  <array/>
                </config>
                """;
        assertEquals(expected, render(arr()));
    }

    @Test
    @DisplayName("вложенные массивы и несколько значений верхнего уровня")
    void nestedArrays() {
        String expected = """
                <?xml version="1.0" encoding="UTF-8"?>
                <config>
                  <array>
                    <number>1</number>
                    <array>
                      <number>-2.5e3</number>
                      <array/>
                    </array>
                  </array>
                  <number>.5</number>
                </config>
                """;
        Value nested = arr(num("1"), arr(num("-2.5e3"), arr()));
        assertEquals(expected, render(nested, num(".5")));
    }
}
