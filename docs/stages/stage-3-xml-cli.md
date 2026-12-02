# Этап 3. XML и командная строка (ветка `feature/xml-cli`)

## Что реализовано к этому этапу

Всё из этапов 1–2, а также:

- `XmlRenderer` — формирование XML;
- `Cli`, `CliOptions`, `Main` — командная строка, коды возврата;
- скрипты запуска `run.sh` и `run.bat`.

Теперь программу можно запускать целиком.

## Подготовка

```bash
git checkout feature/xml-cli
mvn -q -DskipTests package
ls target/config-translator.jar
```

Для краткости ниже `java -jar target/config-translator.jar` записано как
`tr`:

```bash
tr() { java -jar target/config-translator.jar "$@"; }
```

В Windows вместо этого используйте `run.bat`; на Linux и macOS подойдёт
`./run.sh` (при необходимости он сам соберёт проект).

## Проверка 1. Успешная трансляция

```bash
echo '{1, 2}' | tr -o out.xml; echo "код: $?"
cat out.xml
```

Ожидается код `0` и файл:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<config>
  <array>
    <number>1</number>
    <number>2</number>
  </array>
</config>
```

## Проверка 2. Константы и вложенность

```bash
printf 'x := 5\n{^[x], {^[x]}}\n' | tr -o out.xml; cat out.xml
```

Ожидается:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<config>
  <array>
    <number>5</number>
    <array>
      <number>5</number>
    </array>
  </array>
</config>
```

## Проверка 3. Особые случаи вывода

| Команда | Что должно быть в файле |
|---------|-------------------------|
| `printf '' \| tr -o e.xml` | после строки `<?xml ...?>` одна строка `<config/>` |
| `echo 'x := 1' \| tr -o e.xml` | то же: объявления в вывод не попадают |
| `echo '{}' \| tr -o e.xml` | внутри `<config>` один элемент `<array/>` |
| `echo '.5 -2.5E-3' \| tr -o e.xml` | элементы `<number>.5</number>` и `<number>-2.5E-3</number>` |
| `echo 1 \| tr --output e.xml` | длинная форма ключа тоже работает: в файле `<number>1</number>` |

## Проверка 4. Ошибки и коды возврата

| Команда | Ожидаемое поведение |
|---------|---------------------|
| `echo '{1 2}' \| tr -o bad.xml; echo $?` | в stderr `Синтаксическая ошибка, строка 1, ...`, код `1`, файл `bad.xml` **не создан** |
| `echo '^[nope]' \| tr -o bad.xml; echo $?` | в stderr `Ошибка трансляции, строка 1, столбец 3: константа 'nope' не определена`, код `1` |
| `echo 1 \| tr; echo $?` | сообщение о том, что не указан ключ `-o/--output`, и справка, код `2` |
| `echo 1 \| tr --bogus; echo $?` | `Неизвестный параметр: --bogus`, код `2` |
| `echo 1 \| tr -o; echo $?` | `Для ключа -o не указан путь`, код `2` |
| `echo 1 \| tr -o /no/such/dir/o.xml; echo $?` | `Ошибка ввода-вывода: ...`, код `3` |
| `tr -h; echo $?` | справка в stdout, код `0` |

Если выходной файл уже существовал, при ошибке трансляции он остаётся
нетронутым.

## Проверка 5. Скрипт запуска

```bash
echo '{1}' | ./run.sh -o s.xml && cat s.xml
```

Ожидается тот же XML, что и при прямом запуске jar.
