package ru.edu.pr03;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class SelfCheck {
    private static final ApprovalRouter router = new ApprovalRouter();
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
        // route: персональные данные важнее срочности.
        routeCheck(10000, true, RiskLevel.LOW, true, ApprovalRoute.SECURITY_REVIEW, null);
        // route: HIGH важнее срочности.
        routeCheck(10000, true, RiskLevel.HIGH, false, ApprovalRoute.DIRECTOR_REVIEW, null);
        // route: персональные данные важнее HIGH.
        routeCheck(10000, false, RiskLevel.HIGH, true, ApprovalRoute.SECURITY_REVIEW, null);
        // route: финансовый контроль важнее срочности.
        routeCheck(600000, true, RiskLevel.LOW, false, ApprovalRoute.FINANCE_REVIEW, null);
        // route: обычная срочная заявка.
        routeCheck(10000, true, RiskLevel.LOW, false, ApprovalRoute.FAST_TRACK, null);
        // route: ровно финансовый порог.
        routeCheck(500000, false, RiskLevel.LOW, false, ApprovalRoute.FINANCE_REVIEW, null);
        // route: стандартная заявка с LOW.
        routeCheck(10000, false, RiskLevel.LOW, false, ApprovalRoute.STANDARD, null);
        // route: MEDIUM сам по себе не повышает маршрут.
        routeCheck(10000, false, RiskLevel.MEDIUM, false, ApprovalRoute.STANDARD, null);
        // route: несрочная заявка с персональными данными.
        routeCheck(10000, false, RiskLevel.LOW, true, ApprovalRoute.SECURITY_REVIEW, null);
        // route: на один рубль ниже порога.
        routeCheck(499999, true, RiskLevel.LOW, false, ApprovalRoute.FAST_TRACK, null);
        // route: на один рубль выше порога.
        routeCheck(500001, false, RiskLevel.LOW, false, ApprovalRoute.FINANCE_REVIEW, null);
        // route: отрицательная сумма.
        routeCheck(-1, true, RiskLevel.LOW, false, null, "amount must be >= 0");
        // route: отсутствующий риск.
        routeCheck(10000, true, null, false, null, "risk is null");
        // route: HIGH важнее суммы; нулевая сумма допустима.
        routeCheck(600000, true, RiskLevel.HIGH, false, ApprovalRoute.DIRECTOR_REVIEW, null);
        routeCheck(0, false, RiskLevel.LOW, false, ApprovalRoute.STANDARD, null);
        // routeLine: ошибки пользовательского ввода.
        lineCheck("100;yes;LOW;false", "urgent");
        lineCheck("100;true;low;false", "risk");
        lineCheck("100; true;LOW;false", "urgent");
        lineCheck("100;true;LOW;false;", "4 значения");
        lineCheck("abc;true;LOW;false", "amount");
        lineCheck("999999999999999999999;true;LOW;false", "amount");
        lineCheck("100;true;LOW;1", "personal");
        // Вариант 19, часть А: ровно миллион и миллион плюс рубль при HIGH.
        routeCheck(1000000, false, RiskLevel.HIGH, false, ApprovalRoute.DIRECTOR_REVIEW, null);
        routeCheck(1000001, false, RiskLevel.HIGH, false, ApprovalRoute.BOARD_REVIEW, null);
        // Пересечения нового правила: безопасность выше совета; MEDIUM не подходит.
        routeCheck(2000000, true, RiskLevel.HIGH, true, ApprovalRoute.SECURITY_REVIEW, null);
        routeCheck(2000000, false, RiskLevel.MEDIUM, false, ApprovalRoute.FINANCE_REVIEW, null);
        // Вариант 19, часть Б: обе стороны строгой границы в addBoardEligibility.
        result(!router.addBoardEligibility(1000000, RiskLevel.HIGH), "addBoardEligibility: граница -> false");
        result(router.addBoardEligibility(1000001, RiskLevel.HIGH), "addBoardEligibility: выше границы -> true");
    }

    private static void routeCheck(long amount, boolean urgent, RiskLevel risk, boolean personal,
                                   ApprovalRoute expected, String error) {
        try {
            ApprovalRoute actual = router.route(amount, urgent, risk, personal);
            result(error == null && actual == expected,
                    "route " + amount + ";" + urgent + ";" + risk + ";" + personal + " -> " + actual);
        } catch (IllegalArgumentException e) {
            result(error != null && e.getMessage().contains(error), "route: " + e.getMessage());
        }
    }

    private static void lineCheck(String line, String error) {
        try {
            routeLine(line);
            result(false, "routeLine: " + line);
        } catch (IllegalArgumentException e) {
            result(e.getMessage().contains(error), "routeLine: " + e.getMessage());
        }
    }

    private static ApprovalRoute routeLine(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("ожидалось 4 значения");
        }
        if (!fields[0].matches("-?[0-9]+")) {
            throw new IllegalArgumentException("amount: требуется целое число без пробелов");
        }
        long amount;
        try {
            amount = Long.parseLong(fields[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("amount: число не помещается в long");
        }
        boolean urgent = parseBoolean(fields[1], "urgent");
        RiskLevel risk;
        try {
            risk = fields[2].equals("null") ? null : RiskLevel.valueOf(fields[2]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("risk: требуется LOW, MEDIUM или HIGH");
        }
        return router.route(amount, urgent, risk, parseBoolean(fields[3], "personal"));
    }

    private static boolean parseBoolean(String text, String name) {
        if (text.equals("true")) return true;
        if (text.equals("false")) return false;
        throw new IllegalArgumentException(name + ": требуется true или false без пробелов");
    }

    private static void dataChecks(String filename) throws IOException {
        int oldPassed = passed;
        int oldCount = count;
        int lineNumber = 0;
        for (String line : Files.readAllLines(Path.of(filename))) {
            lineNumber++;
            if (line.isEmpty() || line.startsWith("#") || line.equals("amount;urgent;risk;personal;expected")) {
                continue;
            }
            String[] fields = line.split(";", -1);
            if (fields.length != 5) {
                result(false, "data/" + lineNumber + ": нужно пять колонок");
                continue;
            }
            String input = fields[0] + ";" + fields[1] + ";" + fields[2] + ";" + fields[3];
            try {
                ApprovalRoute actual = routeLine(input);
                result(actual.name().equals(fields[4]), "data/" + lineNumber + " -> " + actual);
            } catch (IllegalArgumentException e) {
                result(fields[4].equals("ERROR"), "data/" + lineNumber + ": " + e.getMessage());
            }
        }
        System.out.println("Data-driven: " + (passed - oldPassed) + "/" + (count - oldCount) + " passed");
        if (count == oldCount) result(false, "sample.csv не содержит проверок");
    }

    private static void interactive() {
        System.out.println("Введите amount;urgent;risk;personal. Выход: exit или пустая строка.");
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isEmpty() || line.equals("exit")) {
                break;
            }
            try {
                System.out.println("Маршрут: " + routeLine(line));
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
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
