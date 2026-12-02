package ru.mirea.config;

/**
 * Ошибка обработки конфигурации: синтаксическая или ошибка трансляции.
 * Сообщение уже содержит позицию ошибки во входном тексте.
 */
public final class ConfigException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение с готовым к показу пользователю сообщением.
     *
     * @param message текст сообщения об ошибке
     */
    public ConfigException(String message) {
        super(message);
    }
}
