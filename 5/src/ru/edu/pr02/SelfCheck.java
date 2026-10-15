package ru.edu.pr02;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

public class SelfCheck {
    private static int passed;
    private static int count;

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--interactive")) {
            interactive();
            return;
        }
        unitChecks();
        System.out.println("Unit: " + passed + "/" + count + " passed");
        dataChecks(args.length > 0 ? args[0] : "data/sample.csv");
        System.out.println("Итого: " + passed + "/" + count + " PASS");
        if (passed != count) {
            System.exit(1);
        }
    }

    private static void unitChecks() {
        // parseHours: корректная строка и семь обязательных проверок разбора.
        parseCheck("8;9;10;8;8", new int[]{8, 9, 10, 8, 8}, null);
        parseCheck("", null, "структура"); // Пустая строка.
        parseCheck("8;8;17;8;8", null, "позиция 3"); // Верхняя граница превышена.
        parseCheck("8;abc;8;8;8", null, "позиция 2"); // Не число.
        parseCheck("8;8;8;8", null, "структура"); // Четыре значения.
        parseCheck("8;8;8;8;8;", null, "структура"); // Лишний разделитель.
        parseCheck("08;8;8;8;8", null, "позиция 1"); // Ведущий ноль.
        // total: типовой массив, нижняя и верхняя границы.
        metricCheck("total", new int[]{8, 9, 10, 8, 8}, 373, null);
        metricCheck("total", new int[]{0, 0, 0, 0, 0}, 0, null);
        metricCheck("total", new int[]{16, 16, 16, 16, 16}, 1280, null);
        // average: обычное, целое и дробное среднее.
        metricCheck("average", new int[]{8, 9, 10, 8, 8}, 8.6, null);
        metricCheck("average", new int[]{8, 8, 8, 8, 8}, 8.0, null);
        metricCheck("average", new int[]{7, 8, 9, 8, 7}, 7.8, null);
        // overtimeDays: нет переработки, два дня, точная граница 8.
        metricCheck("overtimeDays", new int[]{8, 8, 8, 8, 8}, 0, null);
        metricCheck("overtimeDays", new int[]{9, 8, 7, 10, 8}, 2, null);
        metricCheck("overtimeDays", new int[]{8, 9, 8, 8, 8}, 1, null);
        // weeklyOvertime: ровно 40 часов, больше нормы, меньше нормы.
        metricCheck("weeklyOvertime", new int[]{8, 8, 8, 8, 8}, 0, null);
        metricCheck("weeklyOvertime", new int[]{10, 10, 10, 10, 10}, 10, null);
        metricCheck("weeklyOvertime", new int[]{6, 6, 6, 6, 6}, 0, null);
        // parseHours: собственные проверки формата и переполнения int.
        parseCheck(null, null, "структура");
        parseCheck("8; 9;8;8;8", null, "позиция 2");
        parseCheck("8;;8;8;8", null, "позиция 2");
        parseCheck("+8;8;8;8;8", null, "позиция 1");
        parseCheck("8;8.5;8;8;8", null, "позиция 2");
        parseCheck("8;-3;8;8;8", null, "позиция 2");
        parseCheck("8;999999999999999999999;8;8;8", null, "позиция 2");
        // Контракты расчётных методов: null и неправильная длина.
        String[] methods = {"total", "average", "overtimeDays", "weeklyOvertime", "addVariance"};
        for (String method : methods) {
            metricCheck(method, null, 0, "hours is null");
            metricCheck(method, new int[]{8, 8}, 0, "length must be 5");
        }
        // Вариант 19, часть А: сумма квадратов для разных часов и одного рабочего дня.
        metricCheck("total", new int[]{1, 2, 3, 4, 5}, 55, null);
        metricCheck("total", new int[]{0, 0, 16, 0, 0}, 256, null);
        // Вариант 19, часть Б: нулевая и ненулевая дисперсия (деление на 5).
        metricCheck("addVariance", new int[]{8, 8, 8, 8, 8}, 0, null);
        metricCheck("addVariance", new int[]{1, 2, 3, 4, 5}, 2, null);
    }

    private static void parseCheck(String line, int[] expected, String error) {
        try {
            int[] actual = TimesheetAnalyzer.parseHours(line);
            result(error == null && Arrays.equals(actual, expected), "parseHours: " + line);
        } catch (IllegalArgumentException e) {
            result(error != null && e.getMessage().contains(error), "parseHours: " + line + " -> " + e.getMessage());
        }
    }

    private static void metricCheck(String method, int[] hours, double expected, String error) {
        try {
            double actual;
            switch (method) {
                case "total": actual = TimesheetAnalyzer.total(hours); break;
                case "average": actual = TimesheetAnalyzer.average(hours); break;
                case "overtimeDays": actual = TimesheetAnalyzer.overtimeDays(hours); break;
                case "weeklyOvertime": actual = TimesheetAnalyzer.weeklyOvertime(hours); break;
                case "addVariance": actual = TimesheetAnalyzer.addVariance(hours); break;
                default: throw new IllegalStateException("Неизвестный метод: " + method);
            }
            result(error == null && Math.abs(actual - expected) < 0.000001,
                    method + " " + Arrays.toString(hours) + ": " + actual + " (ожидалось " + expected + ")");
        } catch (IllegalArgumentException e) {
            result(error != null && e.getMessage().contains(error), method + ": " + e.getMessage());
        }
    }

    private static void dataChecks(String filename) throws IOException {
        int oldPassed = passed;
        int oldCount = count;
        int lineNumber = 0;
        for (String line : Files.readAllLines(Path.of(filename))) {
            lineNumber++;
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] fields = line.split("\\|", -1);
            if (fields.length != 3) {
                result(false, "data/" + lineNumber + ": нужно три колонки");
                continue;
            }
            String input = fields[0].equals("EMPTY") ? "" : fields[0];
            try {
                int[] hours = TimesheetAnalyzer.parseHours(input);
                String actual = String.format(Locale.ROOT, "OK:sum=%d,avg=%.2f,od=%d,wo=%d",
                        TimesheetAnalyzer.total(hours), TimesheetAnalyzer.average(hours),
                        TimesheetAnalyzer.overtimeDays(hours), TimesheetAnalyzer.weeklyOvertime(hours));
                result(actual.equals(fields[1]), "data/" + lineNumber + ": " + fields[2] + " -> " + actual);
            } catch (IllegalArgumentException e) {
                boolean ok = fields[1].startsWith("ERROR:") && !fields[1].equals("ERROR:")
                        && e.getMessage().contains(fields[1].substring(6));
                result(ok, "data/" + lineNumber + ": " + e.getMessage());
            }
        }
        System.out.println("Data-driven: " + (passed - oldPassed) + "/" + (count - oldCount) + " passed");
        if (count == oldCount) result(false, "sample.csv не содержит проверок");
    }

    private static void interactive() {
        System.out.println("Введите часы за 5 дней через ;. Выход: exit или пустая строка.");
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isEmpty() || line.equals("exit")) {
                break;
            }
            try {
                int[] hours = TimesheetAnalyzer.parseHours(line);
                System.out.println("Сумма квадратов: " + TimesheetAnalyzer.total(hours));
                System.out.printf(Locale.ROOT, "Среднее: %.2f%n", TimesheetAnalyzer.average(hours));
                System.out.println("Дней с переработкой: " + TimesheetAnalyzer.overtimeDays(hours));
                System.out.println("Недельная переработка: " + TimesheetAnalyzer.weeklyOvertime(hours));
                System.out.printf(Locale.ROOT, "Дисперсия: %.2f%n", TimesheetAnalyzer.addVariance(hours));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void result(boolean ok, String name) {
        count++;
        if (ok) {
            passed++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }
}
