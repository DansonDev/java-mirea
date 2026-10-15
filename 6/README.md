# Практическая работа 6

Нехорошев Борис, ЭФБО-17-25. Вариант 19.

Для запуска нужен JDK 21 или новее. Команды вводятся из этой папки.

```sh
javac -encoding UTF-8 -d out src/ru/edu/pr03/*.java
java -cp out ru.edu.pr03.SelfCheck
```

Результат: 51 из 51 проверок пройдены.

Для ручного ввода:

```sh
java -cp out ru.edu.pr03.SelfCheck --interactive
```

Пример: `1000001;false;HIGH;false`. Ответ: BOARD_REVIEW.
Выход: `exit` или пустая строка.

Без `--interactive` запускаются тесты из кода и `data/sample.csv`.
Вместо `--interactive` можно указать путь к другому CSV с тестами.

Отчёт — `REPORT.docx`. Ответы и пояснения — `DECISIONS.md`.
В папке `diagrams` находятся схемы в PNG и их исходники DOT.
