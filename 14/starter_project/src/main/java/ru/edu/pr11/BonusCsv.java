package ru.edu.pr11;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

class BonusCsv {
    static boolean read(String file) {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(file))) {
            String header = reader.readLine();
            String fields = "salary;kpi;rating;years";
            boolean extended = (fields + ";expected").equals(header);
            if (!extended && !fields.equals(header)) {
                System.out.println("FAIL Неверный заголовок CSV");
                return false;
            }
            int count = 0;
            int errors = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                count++;
                System.out.print((count + 1) + ". " + line + " → ");
                try {
                    if (!calculateRow(line, extended)) {
                        errors++;
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("FAIL " + e.getMessage());
                    errors++;
                }
            }
            System.out.println("Строк: " + count + ", неожиданных ошибок: " + errors);
            return count > 0 && errors == 0;
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("FAIL Не удалось открыть CSV: " + file);
            return false;
        }
    }

    private static boolean calculateRow(String line, boolean extended) {
        String[] parts = line.split(";", -1);
        if (parts.length != (extended ? 5 : 4)) {
            throw new IllegalArgumentException("Неверное число полей");
        }
        double salary = Double.parseDouble(parts[0].trim());
        double kpi = Double.parseDouble(parts[1].trim());
        int rating = Integer.parseInt(parts[2].trim());
        int years = Integer.parseInt(parts[3].trim());
        EmployeePerformance p = new EmployeePerformance(salary, kpi, rating, years);
        String expected = extended ? parts[4].trim() : "";
        double actual;
        try {
            actual = new BonusCalculator().calculate(p);
        } catch (IllegalArgumentException e) {
            boolean correct = expected.equals("FAIL");
            System.out.println("FAIL " + e.getMessage() + (correct ? " (ожидаемо)" : ""));
            return correct;
        }
        boolean ok = !extended || (!expected.equals("FAIL")
                && Math.abs(actual - Double.parseDouble(expected)) < 0.01);
        System.out.printf(Locale.ROOT, "%.2f %s%n", actual, ok ? "PASS" : "FAIL");
        return ok;
    }
}
