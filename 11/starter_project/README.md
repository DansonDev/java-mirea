# Практическая работа №11

Файлы, исключения и устойчивый пакетный импорт. Вариант 19.

Сборка без Maven из каталога `starter_project`.

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr08.SelfCheck
```

Параметр `--interactive` принимает строки `inn;name;email;source` до команды `exit`.
Параметр `--file путь` импортирует CSV с заголовком `inn;name;email;source` и печатает итог.

## Индивидуальный вариант 19

В карточку Client я добавил обязательное поле source. Парсер читает его четвёртым столбцом. Валидатор принимает только WEBSITE, REFERRAL и ADVERTISEMENT из перечисления ClientSource. Пустое или неизвестное значение считается ошибкой строки.

В ClientImporter.addSourceCount я подсчитываю принятых клиентов по источникам. Для подсчёта использую список из ImportResult. Ошибочные строки и повторные ИНН в этот список не попадают.

[Решения и проверки](../DECISIONS.md)
