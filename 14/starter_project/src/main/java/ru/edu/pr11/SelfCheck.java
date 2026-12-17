package ru.edu.pr11;

import java.util.Scanner;

public class SelfCheck {
    private int total;
    private int passed;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--interactive")) {
            interactive();
            return;
        }
        if (args.length > 0 && args[0].equals("--csv")) {
            String file = args.length > 1 ? args[1] : "data/sample.csv";
            if (!BonusCsv.read(file)) {
                System.exit(1);
            }
            return;
        }

        SelfCheck checks = new SelfCheck();
        if (args.length == 0) {
            checks.basicChecks();
        } else if (!args[0].equals("--variant")) {
            System.out.println("Режимы: --csv [файл], --interactive, --variant");
            System.exit(1);
        }
        checks.variantChecks();
        boolean ok = checks.passed == checks.total;
        System.out.println((ok ? "PASS " : "FAIL ") + checks.passed + "/" + checks.total);
        if (!ok) {
            System.exit(1);
        }
    }

    private static void interactive() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Введите путь к CSV или exit для выхода");
            if (!scanner.hasNextLine()) {
                return;
            }
            String file = scanner.nextLine().trim();
            if (file.equalsIgnoreCase("exit")) {
                return;
            }
            BonusCsv.read(file);
        }
    }

    private void check(String name, boolean ok) {
        total++;
        if (ok) {
            passed++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + total + ". " + name);
    }

    private boolean amount(EmployeePerformance p, double expected) {
        BonusCalculator calculator = new BonusCalculator();
        double actual = calculator.calculate(p);
        return Math.abs(actual - expected) < 0.01;
    }

    private boolean rejected(EmployeePerformance p) {
        try {
            new BonusCalculator().calculate(p);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private void basicChecks() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);
        check("Поля record", p.salary() == 100000 && p.kpiPercent() == 80
                && p.rating() == 4 && p.years() == 2);
        check("Типовой расчёт", amount(p, 15000));
        check("KPI 79.99", amount(new EmployeePerformance(100000, 79.99, 4, 2), 5000));
        check("KPI 80.00", amount(new EmployeePerformance(100000, 80, 4, 2), 15000));
        check("Рейтинг 5", amount(new EmployeePerformance(100000, 80, 5, 2), 25000));
        check("Стаж 6", amount(new EmployeePerformance(100000, 80, 4, 6), 17000));
        boolean full = amount(new EmployeePerformance(100000, 80, 5, 6), 27000);
        check("Обе надбавки", full);
        check("Зарплата -1", rejected(new EmployeePerformance(-1, 80, 4, 2)));
        boolean badKpi = rejected(new EmployeePerformance(100000, -1, 4, 2));
        check("KPI -1", badKpi);
        check("Рейтинг 0", rejected(new EmployeePerformance(100000, 80, 0, 2)));
        check("Рейтинг 6", rejected(new EmployeePerformance(100000, 80, 6, 2)));
        check("Стаж -1", rejected(new EmployeePerformance(100000, 80, 4, -1)));
        check("Нулевая зарплата", amount(new EmployeePerformance(0, 80, 4, 2), 0));
        check("R4. Повтор после других расчётов", amount(new EmployeePerformance(100000, 80, 4, 2), 15000));
        check("R5. Отдельно KPI выше 100", rejected(new EmployeePerformance(100000, 101, 4, 2)));
        check("Две стороны порога", amount(new EmployeePerformance(50000, 79.99, 4, 2), 2500)
                && amount(new EmployeePerformance(50000, 80, 4, 2), 7500));
        check("Исключение при неверном рейтинге", rejected(new EmployeePerformance(100000, 80, -1, 2)));
        check("Сумма ставок при KPI 70", amount(new EmployeePerformance(100000, 70, 5, 6), 17000));
    }

    private void variantChecks() {
        check("А. Рейтинг 4 без надбавки", amount(new EmployeePerformance(50000, 80, 4, 2), 7500));
        check("А. Рейтинг 5 даёт ещё 10%", amount(new EmployeePerformance(50000, 80, 5, 2), 12500));
        check("Б. Отрицательная зарплата", rejected(new EmployeePerformance(-1, 90, 5, 6)));
        check("Б. Отрицательный стаж", rejected(new EmployeePerformance(50000, 90, 5, -1)));
    }
}
