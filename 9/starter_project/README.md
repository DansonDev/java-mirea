# Практическая работа №9

Коллекции Java и складской учёт оборудования. Пакет `ru.edu.pr06`, вариант 5.

Сборка и запуск из каталога `starter_project`:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr06.SelfCheck
```

Без аргументов SelfCheck выполняет unit-проверки и читает `data/sample.csv`.
Режимы `--interactive`, `--data [путь]` и `--variant` запускаются отдельно.
Команды и примеры ввода приведены в [Команды.md](../Команды.md).
