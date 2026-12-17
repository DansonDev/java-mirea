package ru.edu.pr01;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Scanner;

public class OrderCalculator {
    public static final int MAX_QUANTITY = 10000;
    public static final double MAX_PRICE = 5000000;
    public static final double MAX_DISCOUNT = 30;
    public static final double VAT_RATE = 25;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.print("Количество: ");
            int quantity = Integer.parseInt(readLine(scanner));
            System.out.print("Цена единицы: ");
            double price = readDouble(scanner);
            System.out.print("Скидка в процентах: ");
            double discount = readDouble(scanner);
            double vatRate = VAT_RATE;
            System.out.println("Ставка НДС: " + vatRate + "%");

            // calculateTotal сначала проверяет введённые значения.
            double total = calculateTotal(quantity, price, discount);
            double base = calculateBase(quantity, price);
            double afterDiscount = applyDiscount(base, discount);
            double vat = calculateVat(afterDiscount, vatRate);

            System.out.printf(Locale.forLanguageTag("ru-RU"),
                    "Базовая сумма: %.2f руб.%nСкидка: %.2f руб.%n"
                    + "После скидки: %.2f руб.%nНДС: %.2f руб.%nИтого: %.2f руб.%n",
                    base, roundMoney(base - afterDiscount), afterDiscount, vat, total);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: количество должно быть целым, остальные значения — числами.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        scanner.close();
    }

    // Считываем строку, чтобы можно было заметить пустое значение.
    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            throw new IllegalArgumentException("не хватает входных данных.");
        }
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            throw new IllegalArgumentException("значение не должно быть пустым.");
        }
        return line;
    }

    private static double readDouble(Scanner scanner) {
        return Double.parseDouble(readLine(scanner).replace(',', '.'));
    }

    public static boolean isValid(int quantity, double price, double discount) {
        return quantity >= 1 && quantity <= MAX_QUANTITY
                && Double.isFinite(price) && price > 0 && price <= MAX_PRICE
                && Double.isFinite(discount) && discount >= 0 && discount <= MAX_DISCOUNT;
    }

    public static double calculateBase(int quantity, double price) {
        return roundMoney(quantity * price);
    }

    public static double applyDiscount(double base, double discount) {
        double discountAmount = roundMoney(base * discount / 100);
        return roundMoney(base - discountAmount);
    }

    public static double calculateVat(double afterDiscount, double vatRate) {
        return roundMoney(afterDiscount * vatRate / 100);
    }

    public static double calculateTotal(int quantity, double price, double discount) {
        return calculateTotal(quantity, price, discount, VAT_RATE);
    }

    public static double calculateTotal(int quantity, double price, double discount, double vatRate) {
        if (!isValid(quantity, price, discount)) {
            throw new IllegalArgumentException("количество: 1–" + MAX_QUANTITY
                    + "; цена: больше 0 и до " + MAX_PRICE
                    + "; скидка: от 0 до " + MAX_DISCOUNT + "%.");
        }
        if (!Double.isFinite(vatRate) || vatRate < 0 || vatRate > 100) {
            throw new IllegalArgumentException("ставка НДС должна быть от 0 до 100%.");
        }

        double base = calculateBase(quantity, price);
        double afterDiscount = applyDiscount(base, discount);
        double vat = calculateVat(afterDiscount, vatRate);
        return roundMoney(afterDiscount + vat);
    }

    // Округляем до двух знаков: например, 1.005 превращается в 1.01.
    private static double roundMoney(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
