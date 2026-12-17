# Практическая работа №15. Модуль уведомлений

Учебное приложение имитирует отправку EMAIL, SMS и INTERNAL. Для демонстрации расширения добавлен PUSH. В варианте 5 почта принимается только для доменов example.com, test.ru и edu.org.

[Отчёт](../REPORT.docx) · [Решения](../DECISIONS.md) · [Диаграммы](../diagrams) · [Примеры ввода](../Команды.md)

## Сборка и проверка

Из каталога starter_project с JDK 21 выполните `./run_selfcheck.sh` или команды ниже.

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr12.SelfCheck
```

## Режимы работы

```bash
./run_selfcheck.sh --interactive
./run_selfcheck.sh --csv data/sample.csv
./run_selfcheck.sh --variant
```

В ручном режиме введите `EMAIL;user@test.ru;hello`. Для выхода введите `exit`.
CSV начинается с заголовка `type;recipient;message`. Строки с # в начале пропускаются. Пробелы по краям полей запрещены.

В строке SelfCheck показаны итоги сравнений с ожидаемыми значениями. В режиме CSV метка PASS означает принятую запись, FAIL означает отказ с причиной. В sample.csv специально включены шесть некорректных записей.
