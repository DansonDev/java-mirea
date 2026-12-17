package ru.edu.pr09;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.BooleanSupplier;

public class SelfCheck {
    private static final double LARGE_SALE_MIN = 50_000;
    private static final SalesAnalyticsService SERVICE = new SalesAnalyticsService();

    private int passed;
    private int failed;

    public static void main(String[] args) {
        SelfCheck check = new SelfCheck();
        try {
            if (args.length == 0) {
                check.runBaseChecks();
                check.runVariantChecks();
                check.runInputChecks();
                System.out.println("SelfCheck: " + check.passed + " PASS, " + check.failed + " FAIL");
                check.runCsv(Path.of("data/sample.csv"));
            } else if (args.length == 1 && args[0].equals("--interactive")) {
                check.runInteractive();
            } else if (args.length == 1 && args[0].equals("--variant")) {
                check.runVariantChecks();
            } else if (args.length == 1 && args[0].equals("--csv")) {
                check.runCsv(Path.of("data/sample.csv"));
            } else if (args.length == 2 && args[0].equals("--csv")) {
                check.runCsv(Path.of(args[1]));
            } else {
                throw new IllegalArgumentException("Режимы: --interactive, --variant, --csv [файл]");
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        }
        if (check.failed > 0) {
            System.exit(1);
        }
    }

    private void runBaseChecks() {
        Sale first = new Sale("S1", "Ivanov", "Moscow", 150_000);
        Sale second = new Sale("S2", "Petrova", "SPb", 92_000);
        Sale third = new Sale("S3", "Ivanov", "Moscow", 240_000);
        Sale fourth = new Sale("S4", "Lee", "Kazan", 45_000);
        List<Sale> sales = new ArrayList<>(List.of(first, second, third, fourth));
        List<Sale> original = List.copyOf(sales);

        check("01 topSales: порог 50000, лимит 3",
                () -> SERVICE.topSales(sales, LARGE_SALE_MIN, 3).equals(List.of(third, first, second)));
        check("02 topSales: пустой список", () -> SERVICE.topSales(List.of(), 0, 3).isEmpty());
        check("03 topSales: все ниже порога", () -> SERVICE.topSales(sales, 300_000, 3).isEmpty());
        check("04 topSales: лимит 2", () -> SERVICE.topSales(sales, 0, 2).equals(List.of(third, first)));
        check("05 R1: исходный список сохранён", () -> sales.equals(original));
        check("06 maxSale: S3", () -> SERVICE.maxSale(sales).orElseThrow().equals(third));
        check("07 maxSale: Optional.empty", () -> SERVICE.maxSale(List.of()).isEmpty());
        check("08 maxSale: одна продажа", () -> SERVICE.maxSale(List.of(first)).orElseThrow().equals(first));
        check("09 totalsByManager: три менеджера", () -> SERVICE.totalsByManager(sales)
                .equals(Map.of("Ivanov", 390_000.0, "Petrova", 92_000.0, "Lee", 45_000.0)));
        check("10 totalsByManager: пустой Map", () -> SERVICE.totalsByManager(List.of()).isEmpty());
        check("11 totalsByManager: один менеджер", () -> SERVICE.totalsByManager(List.of(first, third))
                .equals(Map.of("Ivanov", 390_000.0)));
        check("12 averageByRegion: Moscow = 195000.0",
                () -> SERVICE.averageByRegion(sales, "Moscow") == 195_000.0);
        check("13 averageByRegion: Ufa = 0.0", () -> SERVICE.averageByRegion(sales, "Ufa") == 0.0);
        check("14 averageByRegion: пустой список", () -> SERVICE.averageByRegion(List.of(), "Moscow") == 0.0);
        check("15 Comparator: первой идёт максимальная сумма",
                () -> SERVICE.topSales(sales, 0, 3).get(0).equals(third));
        Comparator<Sale> byAmountThenManager = Comparator.comparingDouble(Sale::amount).reversed()
                .thenComparing(Sale::manager);
        Sale sameAmount = new Sale("S5", "Lee", "Moscow", first.amount());
        check("16 Comparator: пример сравнения по менеджеру при равной сумме",
                () -> List.of(sameAmount, first).stream().sorted(byAmountThenManager).toList()
                        .equals(List.of(first, sameAmount)));
        check("17 R5: повторный вызов даёт тот же результат",
                () -> SERVICE.topSales(sales, 0, 3).equals(SERVICE.topSales(sales, 0, 3)));
        check("18 Stream: результат собирается в отдельный список",
                () -> SERVICE.topSales(sales, 0, 4) != sales && sales.equals(original));
    }

    private void runVariantChecks() {
        Sale moscow = new Sale("S5", "Lee", "Moscow", 150_000);
        Sale kazan = new Sale("S6", "Petrova", "Kazan", 150_000);
        Sale ufa = new Sale("S7", "Lee", "Ufa", 49_999);
        Sale kazanSmall = new Sale("S8", "Ivanov", "Kazan", 50_000);
        List<Sale> sales = List.of(moscow, ufa, kazanSmall, kazan);

        check("19 вариант А: при равной сумме Kazan перед Moscow",
                () -> SERVICE.topSales(sales, LARGE_SALE_MIN, 2).equals(List.of(kazan, moscow)));
        check("20 вариант А: лимит применяется после сравнения регионов",
                () -> SERVICE.topSales(sales, LARGE_SALE_MIN, 1).equals(List.of(kazan)));
        check("21 вариант Б: регион по возрастанию, сумма внутри региона по убыванию",
                () -> SERVICE.sortByRegionThenAmount(sales).equals(List.of(kazan, kazanSmall, moscow, ufa)));
        check("22 вариант Б: пустой список", () -> SERVICE.sortByRegionThenAmount(List.of()).isEmpty());
    }

    private void runInputChecks() {
        List<Sale> sales = List.of(new Sale("S8", "Ivanov", "Kazan", 50_000),
                new Sale("S7", "Lee", "Ufa", 49_999));
        check("23 граница: 50000 входит, 49999 исключается",
                () -> SERVICE.topSales(sales, LARGE_SALE_MIN, 3).equals(List.of(sales.get(0))));
        check("24 граница: лимит 0", () -> SERVICE.topSales(sales, 0, 0).isEmpty());
        check("25 ошибка: отрицательный лимит", () -> rejects(() -> SERVICE.topSales(sales, 0, -1)));
        check("26 ошибка: пустой регион", () -> rejects(() -> parseSale("S9;Lee;;50000".split(";", -1))));
        check("27 ошибка: сумма abc", () -> rejects(() -> parseSale("S9;Lee;Ufa;abc".split(";", -1))));
        check("28 ошибка: повтор ID", () -> rejects(() -> addSale(new ArrayList<>(sales), sales.get(0))));
        check("29 ошибка: нулевая сумма", () -> rejects(() -> parseSale("S9;Lee;Ufa;0".split(";", -1))));
        check("30 ошибка: пробел вокруг поля", () -> rejects(() -> parseSale("S9;Lee ;Ufa;1".split(";", -1))));
    }

    private void check(String name, BooleanSupplier condition) {
        boolean ok;
        try {
            ok = condition.getAsBoolean();
        } catch (RuntimeException e) {
            ok = false;
            name += " (" + e.getMessage() + ")";
        }
        printResult(name, ok);
    }

    private void printResult(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }

    private boolean rejects(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private void runCsv(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        String header = lines.isEmpty() ? "" : lines.get(0);
        boolean hasExpected = header.equals("id;manager;region;amount;expected");
        if (!hasExpected && !header.equals("id;manager;region;amount")) {
            throw new IllegalArgumentException("Неверный заголовок CSV");
        }

        List<Sale> sales = new ArrayList<>();
        List<String> expected = new ArrayList<>();
        System.out.println("Data-driven: " + path);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            try {
                String[] fields = line.split(";", -1);
                if (fields.length != (hasExpected ? 5 : 4)) {
                    throw new IllegalArgumentException("Неверное число столбцов");
                }
                addSale(sales, parseSale(fields));
                expected.add(hasExpected ? fields[4] : "");
            } catch (IllegalArgumentException e) {
                printResult("CSV строка " + (i + 1) + ": " + e.getMessage(), false);
            }
        }

        List<Sale> top = SERVICE.topSales(sales, LARGE_SALE_MIN, sales.size());
        List<Sale> regional = SERVICE.sortByRegionThenAmount(sales);
        for (int i = 0; i < sales.size(); i++) {
            Sale sale = sales.get(i);
            String actual = (top.indexOf(sale) + 1) + "," + (regional.indexOf(sale) + 1);
            String name = "CSV " + sale.id() + ": " + actual;
            if (hasExpected) {
                printResult(name + " (expected " + expected.get(i) + ")", actual.equals(expected.get(i)));
            } else {
                System.out.println(name);
            }
        }
        System.out.println("Топ: " + saleIds(top));
        System.out.println("По регионам: " + saleIds(regional));
        System.out.println("Максимум: " + SERVICE.maxSale(sales).map(Sale::id).orElse("нет продаж"));
        System.out.println("Суммы по менеджерам: " + SERVICE.totalsByManager(sales));
        System.out.println("Среднее по Moscow: " + SERVICE.averageByRegion(sales, "Moscow"));
    }

    private void runInteractive() {
        List<Sale> sales = new ArrayList<>();
        System.out.println("Введите id;manager;region;amount");
        System.out.println("Команды: top [min limit], max, totals, average REGION, regions, exit");

        try (Scanner input = new Scanner(System.in)) {
            while (input.hasNextLine()) {
                String line = input.nextLine();
                String[] words = line.strip().split("\\s+", 3);
                if (words[0].equals("exit") && words.length == 1) {
                    return;
                }
                try {
                    if (line.indexOf(';') >= 0) {
                        String[] fields = line.split(";", -1);
                        if (fields.length != 4) {
                            throw new IllegalArgumentException("Ожидаются четыре поля через ;");
                        }
                        Sale sale = parseSale(fields);
                        addSale(sales, sale);
                        System.out.println("Добавлено: " + sale.id() + ", " + sale.manager()
                                + ", " + sale.region() + ", " + sale.amount());
                    } else {
                        runCommand(sales, words);
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        }
    }

    private void runCommand(List<Sale> sales, String[] words) {
        switch (words[0]) {
            case "top":
                if (words.length == 1) {
                    System.out.println("Топ: " + saleIds(SERVICE.topSales(sales, LARGE_SALE_MIN, 3)));
                } else if (words.length == 3) {
                    double min = parseNumber(words[1]);
                    int limit = Integer.parseInt(words[2]);
                    System.out.println("Топ: " + saleIds(SERVICE.topSales(sales, min, limit)));
                } else {
                    throw new IllegalArgumentException("Формат команды: top [min limit]");
                }
                break;
            case "max":
                Optional<Sale> maximum = SERVICE.maxSale(sales);
                System.out.println("Максимум: " + maximum);
                break;
            case "totals":
                System.out.println("Суммы по менеджерам: " + SERVICE.totalsByManager(sales));
                break;
            case "average":
                if (words.length < 2) {
                    throw new IllegalArgumentException("Формат команды: average REGION");
                }
                String region = words.length == 2 ? words[1] : words[1] + " " + words[2];
                System.out.println("Среднее по " + region + ": " + SERVICE.averageByRegion(sales, region));
                break;
            case "regions":
                System.out.println("По регионам: " + saleIds(SERVICE.sortByRegionThenAmount(sales)));
                break;
            default:
                throw new IllegalArgumentException("Введите продажу или команду из списка");
        }
    }

    private Sale parseSale(String[] fields) {
        for (int i = 0; i < 4; i++) {
            if (fields[i].isBlank() || !fields[i].equals(fields[i].strip())) {
                throw new IllegalArgumentException("Поля должны быть непустыми и без пробелов по краям");
            }
        }
        double amount = parseNumber(fields[3]);
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля");
        }
        return new Sale(fields[0], fields[1], fields[2], amount);
    }

    private double parseNumber(String value) {
        double number;
        try {
            number = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ожидается число: " + value);
        }
        if (!Double.isFinite(number)) {
            throw new IllegalArgumentException("Число должно быть конечным");
        }
        return number;
    }

    private void addSale(List<Sale> sales, Sale sale) {
        for (Sale existing : sales) {
            if (existing.id().equals(sale.id())) {
                throw new IllegalArgumentException("ID уже есть: " + sale.id());
            }
        }
        sales.add(sale);
    }

    private List<String> saleIds(List<Sale> sales) {
        return sales.stream().map(Sale::id).toList();
    }
}
