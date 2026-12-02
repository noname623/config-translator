package ru.mirea.config;

import java.util.List;

/**
 * Значение учебного конфигурационного языка: число или массив.
 */
public sealed interface Value {

    /**
     * Число. Хранится в исходной текстовой записи без преобразования.
     *
     * @param text запись числа так, как она встретилась во входном тексте
     */
    record NumberValue(String text) implements Value {
    }

    /**
     * Массив значений.
     *
     * @param items элементы массива в порядке следования
     */
    record ArrayValue(List<Value> items) implements Value {

        /**
         * Создаёт массив, делая неизменяемую копию списка элементов.
         */
        public ArrayValue {
            items = List.copyOf(items);
        }
    }
}
