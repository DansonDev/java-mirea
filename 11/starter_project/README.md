# Практическая работа №11

Файлы, исключения и устойчивый пакетный импорт. Вариант 5.

Сборка без Maven из каталога `starter_project`.

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr08.SelfCheck
```

Параметр `--interactive` принимает строки `inn;name;email` до команды `exit`.
Параметр `--file путь` импортирует CSV с заголовком `inn;name;email` и печатает итог.
