# Практическая работа 3–4

## Компиляция и запуск

Требуется JDK 17 или новее. В папке starter_project:

```sh
mkdir -p out
javac -encoding UTF-8 -d out src/ru/edu/pr01/OrderCalculator.java src/ru/edu/pr01/SelfCheck.java src/ru/edu/pr01/AdditionalChecks.java
java -cp out ru.edu.pr01.SelfCheck
java -cp out ru.edu.pr01.AdditionalChecks
java -cp out ru.edu.pr01.OrderCalculator
```

По списку я девятнадцатый. Вариант 4 получен по формуле 19 % 8 + 1. Введите количество, цену и скидку, каждое значение с новой строки. Например, для 10, 100 и 10 получится 900 рублей после скидки. При НДС 25% итог равен 1125 рублям.

Ставка VAT_RATE равна 25%. Исходный метод с четырьмя аргументами позволяет передать другую ставку для общих проверок. Ограничения на количество 1–10000, цену (0, 5000000] и скидку 0–30% сохранены. SelfCheck и AdditionalChecks проверяют оба способа расчёта. В data/boundary_checks.csv записаны примеры для консоли.

Для компиляции и запуска программы выполните `bash run_program.sh` на macOS/Linux или `run_program.bat` на Windows. Для проверок запустите `bash run_selfcheck.sh` или `run_selfcheck.bat` из папки starter_project.

В коде использованы обычные переменные, if, Scanner и отдельные методы расчёта. `readLine` читает непустую строку, `readDouble` превращает её в число, `isValid` проверяет диапазоны. `calculateTotal` проверяет все значения до вычисления. `roundMoney` округляет готовые значения до двух знаков. Арифметика выполняется в double и имеет обычные ограничения этого типа.

В соседней папке `../diagrams` находятся выполненные Activity-диаграмма и диаграмма классов в PNG, а также их редактируемые источники DOT и PlantUML. Два принципиальных решения описаны в `DECISIONS.md`.

Реализованы исходные TODO и сохранён пакет ru.edu.pr01. Материалы практик опубликованы в этом репозитории.
