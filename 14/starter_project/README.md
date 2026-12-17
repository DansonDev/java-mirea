# Практическая работа №14. Проверка граничных условий

Нехорошев Борис, ЭФБО-17-25. Номер по списку группы — 19. Вариант 4 по формуле `19 % 8 + 1 = 4`.

При KPI от 90 включительно ставка равна 0,15, ниже порога — 0,05. Рейтинг 5 добавляет 0,05, стаж больше пяти лет — 0,02. Сумма ставок умножается на зарплату. Пакет ru.edu.pr11 оставлен из исходного проекта.

В пункте 5 метод kpiBoundaryCases проверяет 89.99 и 90.00. Старые примеры 79.99 и 80.00 в boundaryAtEightyPercent теперь дают по 5000 при окладе 100000 без надбавок. Метод addKpiBoundaryTest(double boundary) проверяет значение до порога, сам порог и значение после него.

Из каталога starter_project с JDK 21 и Maven 3.9 выполните

```bash
mvn test
mvn -Dtest=BonusCalculatorTest#kpiBoundaryCases test
mvn -Dtest=BonusCalculatorTest#addKpiBoundaryTest test
./run_selfcheck.sh
./run_selfcheck.sh --variant
./run_selfcheck.sh --csv data/sample.csv
./run_selfcheck.sh --interactive
```

Первый запуск Maven загружает зависимости. Отчёты JUnit находятся в target/surefire-reports. Скрипт отдельно компилирует основные классы без Maven. В Windows для самопроверки есть run_selfcheck.bat.

В интерактивном режиме введите путь data/sample.csv, затем exit. Можно указать другой путь. Файл UTF-8 начинается с salary;kpi;rating;years или salary;kpi;rating;years;expected. В пятой колонке укажите сумму или FAIL для ожидаемого отклонения данных. Программа продолжает чтение после ошибки. Ожидаемые отказы отмечены словом «ожидаемо».

[Отчёт](../REPORT.docx) · [Решения и тесты](../DECISIONS.md) · [Команды](../Команды.md) · [Диаграммы](../diagrams/)
