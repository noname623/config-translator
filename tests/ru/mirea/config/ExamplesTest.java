package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Проверяет, что примеры из каталога {@code examples} транслируются
 * в ожидаемый XML.
 */
class ExamplesTest {

    private static final Path EXAMPLES = Path.of("examples");

    private static String read(String fileName) throws IOException {
        String text = Files.readString(EXAMPLES.resolve(fileName), StandardCharsets.UTF_8);
        return text.replace("\r\n", "\n");
    }

    @ParameterizedTest(name = "пример {0}")
    @ValueSource(strings = {"display", "weather", "physics"})
    void exampleProducesExpectedXml(String name) throws IOException {
        String source = read(name + ".cfg");
        String actual = new XmlRenderer().render(new ConfigCompiler().compile(source));
        assertEquals(read(name + ".xml"), actual);
    }
}
