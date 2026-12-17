# Практическая работа №15. Модуль уведомлений

Учебное приложение имитирует отправку EMAIL, SMS и INTERNAL. Для пункта 16 защиты добавлен PUSH. В варианте 19 по списку группы реализован канал DISCORD. Программа не выполняет сетевых запросов.

Для DISCORD метод `supports` проверяет начало адреса `https://discord.com/api/webhooks/`. Учебный адрес `https://discord.com/api/webhooks/demo` подходит, произвольный HTTPS-адрес отклоняется. Для EMAIL достаточно непустого адреса с символом @.

В режиме `--variant` метод `SelfCheck.addDiscordCount` считает успешные отправки DISCORD в одном наборе. После трёх базовых каналов счётчик равен 0, после первой отправки — 1, после отказа — 1, после второй отправки — 2.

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

В ручном режиме введите `DISCORD;https://discord.com/api/webhooks/demo;Hello`. Для выхода введите `exit`.
CSV начинается с заголовка `type;recipient;message`. Строки с # в начале пропускаются. Пробелы по краям полей запрещены.

В строке SelfCheck показаны итоги сравнений с ожидаемыми значениями. В режиме CSV метка PASS означает принятую запись, FAIL означает отказ с причиной. В sample.csv специально включены шесть некорректных записей.
