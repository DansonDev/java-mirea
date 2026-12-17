package ru.edu.pr07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {
    private static final DeliveryPolicyFactory FACTORY = new DeliveryPolicyFactory();
    private static final DeliveryService SERVICE = new DeliveryService(FACTORY);
    private static final String CSV_HEADER = "type;distanceKm;weightKg;orderAmount;expected";

    public static void main(String[] args) throws IOException {
        boolean passed;
        if (args.length == 0) {
            boolean unitsPassed = runUnits(1, 29);
            boolean dataPassed = runData();
            passed = unitsPassed && dataPassed;
        } else {
            passed = switch (args[0]) {
                case "--interactive" -> {
                    runInteractive();
                    yield true;
                }
                case "--data" -> runData();
                case "--variant" -> runUnits(19, 22);
                default -> {
                    System.out.println("Use --interactive, --data or --variant");
                    yield false;
                }
            };
        }
        if (!passed) {
            System.exit(1);
        }
    }

    private static boolean runUnits(int first, int last) {
        int passed = 0;
        for (int number = first; number <= last; number++) {
            try {
                if (runUnit(number)) {
                    System.out.println("PASS unit/" + number);
                    passed++;
                } else {
                    System.out.println("FAIL unit/" + number + ": unexpected result");
                }
            } catch (RuntimeException e) {
                System.out.println("FAIL unit/" + number + ": " + e.getMessage());
            }
        }
        System.out.println("Unit: " + passed + "/" + (last - first + 1) + " PASS");
        return passed == last - first + 1;
    }

    private static boolean runUnit(int number) {
        DeliveryRequest standard = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12000);
        DeliveryRequest standardHeavy = new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 5000);
        DeliveryRequest express = new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000);
        DeliveryRequest pickup = new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 8000);
        DeliveryPolicy standardPolicy = new StandardCourierPolicy();
        DeliveryPolicy expressPolicy = new ExpressPolicy();
        DeliveryPolicy pickupPolicy = new PickupPolicy();

        return switch (number) {
            // Самовывоз принимает любой допустимый запрос, стоимость всегда ноль.
            case 1 -> pickupPolicy.supports(pickup) && pickupPolicy.supports(standardHeavy);
            case 2 -> sameCost(pickupPolicy.calculateCost(pickup), 0.0)
                    && sameCost(pickupPolicy.calculateCost(standardHeavy), 0.0);
            // Стандартная доставка проверяет тип, вес и минимум тарифа.
            case 3 -> standardPolicy.supports(new DeliveryRequest(DeliveryType.STANDARD, 5, 15, 0));
            case 4 -> !standardPolicy.supports(express);
            case 5 -> !standardPolicy.supports(standardHeavy);
            case 6 -> sameCost(standardPolicy.calculateCost(standard), 600.0);
            case 7 -> sameCost(standardPolicy.calculateCost(
                    new DeliveryRequest(DeliveryType.STANDARD, 5, 1, 500)), 300.0);
            // Экспресс проверяет вес и добавляет страховую надбавку.
            case 8 -> expressPolicy.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 5, 0));
            case 9 -> !expressPolicy.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 15, 0));
            case 10 -> sameCost(expressPolicy.calculateCost(express), 1040.0);
            case 11 -> sameCost(expressPolicy.calculateCost(
                    new DeliveryRequest(DeliveryType.EXPRESS, 20, 5, 10000)), 2100.0);
            // Фабрика возвращает нужный класс для каждого базового типа.
            case 12 -> FACTORY.get(DeliveryType.STANDARD) instanceof StandardCourierPolicy;
            case 13 -> FACTORY.get(DeliveryType.EXPRESS) instanceof ExpressPolicy;
            case 14 -> FACTORY.get(DeliveryType.PICKUP) instanceof PickupPolicy;
            // Сервис делегирует расчёт и отклоняет слишком тяжёлый заказ.
            case 15 -> sameCost(SERVICE.calculate(standard), 600.0);
            case 16 -> calculateResult("STANDARD", "10", "25", "5000")
                    .equals("SKIP:weight or distance exceeds limit");
            case 17 -> sameCost(SERVICE.calculate(pickup), 0.0);
            case 18 -> sameCost(SERVICE.calculate(express), 1040.0);
            // Вариант 19. Минимальный тариф и доступность доставки.
            case 19 -> sameCost(SERVICE.calculate(new DeliveryRequest(DeliveryType.STANDARD, 5, 1, 0)), 300.0);
            case 20 -> sameCost(SERVICE.calculate(new DeliveryRequest(DeliveryType.STANDARD, 7, 1, 0)), 350.0);
            case 21 -> SERVICE.addStandardAvailable(new DeliveryRequest(DeliveryType.STANDARD, 6, 20, 0));
            case 22 -> !SERVICE.addStandardAvailable(standardHeavy) && !SERVICE.addStandardAvailable(express);
            // Границы веса, расстояния и повторный расчёт.
            case 23 -> sameCost(SERVICE.calculate(new DeliveryRequest(DeliveryType.STANDARD, 0, 20, 0)), 300.0);
            case 24 -> sameCost(SERVICE.calculate(new DeliveryRequest(DeliveryType.EXPRESS, 0, 10, 0)), 1000.0);
            case 25 -> calculateResult("PICKUP", "0", "0", "0").equals("SKIP:weight must be finite and > 0");
            case 26 -> sameCost(SERVICE.calculate(standard), SERVICE.calculate(standard));
            // Фабрика и предельные значения для дрона.
            case 27 -> FACTORY.get(DeliveryType.DRONE) instanceof DronePolicy
                    && sameCost(SERVICE.calculate(new DeliveryRequest(DeliveryType.DRONE, 20, 5, 0)), 4000.0);
            case 28 -> calculateResult("DRONE", "20.01", "5", "0").equals("SKIP:weight or distance exceeds limit");
            case 29 -> calculateResult("DRONE", "20", "5.01", "0").equals("SKIP:weight or distance exceeds limit");
            default -> throw new IllegalArgumentException("unknown unit number");
        };
    }

    private static boolean sameCost(double actual, double expected) {
        return Math.abs(actual - expected) < 0.001;
    }

    private static boolean runData() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("data/sample.csv"));
        if (lines.isEmpty() || !lines.get(0).equals(CSV_HEADER)) {
            System.out.println("FAIL data: invalid CSV header");
            return false;
        }

        int passed = 0;
        int total = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            total++;
            String[] parts = line.split(";", -1);
            if (parts.length != 5) {
                System.out.println("FAIL data/" + (i + 1) + ": expected 5 columns");
                continue;
            }
            String actual = calculateResult(parts[0], parts[1], parts[2], parts[3]);
            if (matchesExpected(actual, parts[4])) {
                System.out.println("PASS data/" + (i + 1) + " " + actual);
                passed++;
            } else {
                System.out.println("FAIL data/" + (i + 1) + ": " + actual + ", expected " + parts[4]);
            }
        }
        System.out.println("Data: " + passed + "/" + total + " PASS");
        return passed == total;
    }

    private static boolean matchesExpected(String actual, String expected) {
        if (actual.startsWith("OK:cost=") && expected.startsWith("OK:cost=")) {
            try {
                return sameCost(Double.parseDouble(actual.substring(8)),
                                Double.parseDouble(expected.substring(8)));
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return actual.equals(expected);
    }

    private static String calculateResult(String type, String distance, String weight, String amount) {
        try {
            if (type.isEmpty()) {
                throw new IllegalArgumentException("missing delivery type");
            }
            DeliveryType deliveryType;
            try {
                deliveryType = DeliveryType.valueOf(type);
            } catch (IllegalArgumentException e) {
                return "SKIP:unknown delivery type";
            }
            DeliveryRequest req = new DeliveryRequest(deliveryType, readNumber(distance, "distance"),
                    readNumber(weight, "weight"), readNumber(amount, "order amount"));
            return "OK:cost=" + SERVICE.calculate(req);
        } catch (IllegalArgumentException e) {
            return "SKIP:" + e.getMessage();
        }
    }

    private static double readNumber(String value, String field) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException("missing " + field);
        }
        if (!value.equals(value.strip())) {
            throw new IllegalArgumentException(field + " contains surrounding spaces");
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " is not a number");
        }
    }

    private static void runInteractive() {
        System.out.println("Enter type distanceKm weightKg orderAmount | available weightKg | exit");
        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().strip();
                if (line.isEmpty() || line.equals("exit")) {
                    return;
                }
                String[] parts = line.split("\\s+");
                if (parts.length == 2 && parts[0].equals("available")) {
                    try {
                        double weight = readNumber(parts[1], "weight");
                        DeliveryRequest req = new DeliveryRequest(DeliveryType.STANDARD, 0, weight, 0);
                        System.out.println("available=" + SERVICE.addStandardAvailable(req));
                    } catch (IllegalArgumentException e) {
                        System.out.println("SKIP:" + e.getMessage());
                    }
                } else if (parts.length == 4) {
                    System.out.println(calculateResult(parts[0], parts[1], parts[2], parts[3]));
                } else {
                    System.out.println("SKIP:expected type distanceKm weightKg orderAmount");
                }
            }
        }
    }
}
