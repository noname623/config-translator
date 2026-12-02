package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Тесты модели значений.
 */
class ValueTest {

    @Test
    @DisplayName("массив хранит копию списка элементов")
    void arrayCopiesItems() {
        List<Value> source = new ArrayList<>();
        source.add(new Value.NumberValue("1"));
        Value.ArrayValue array = new Value.ArrayValue(source);
        source.add(new Value.NumberValue("2"));
        assertEquals(1, array.items().size());
    }

    @Test
    @DisplayName("элементы массива нельзя изменить")
    void arrayIsImmutable() {
        Value.ArrayValue array = new Value.ArrayValue(List.of());
        Value extra = new Value.NumberValue("1");
        assertThrows(UnsupportedOperationException.class, () -> array.items().add(extra));
    }

    @Test
    @DisplayName("числа сравниваются по записи")
    void numbersEqualByText() {
        assertEquals(new Value.NumberValue("1.0"), new Value.NumberValue("1.0"));
    }
}
