package ru.edu.pr01;

public class AdditionalChecks {
    private static int passed = 0;

    public static void main(String[] args) {
        check("НДС 25% после скидки", OrderCalculator.calculateTotal(10, 100, 10) == 1125);
        check("НДС 25% без скидки", OrderCalculator.calculateTotal(1, 100, 0) == 125);
        check("Обычный расчёт", Math.abs(OrderCalculator.calculateTotal(10, 100, 10, 20) - 1080) < 0.001);
        check("Нижняя цена", Math.abs(OrderCalculator.calculateTotal(1, 0.01, 0, 20) - 0.01) < 0.001);
        check("Верхние границы", Math.abs(OrderCalculator.calculateTotal(10000, 5000000, 30, 20) - 42000000000.0) < 0.001);
        check("НДС после скидки", Math.abs(OrderCalculator.calculateTotal(1, 100, 30, 20) - 84) < 0.001);
        check("Без НДС", Math.abs(OrderCalculator.calculateTotal(1, 100, 30, 0) - 70) < 0.001);
        check("Дробные значения", Math.abs(OrderCalculator.calculateTotal(3, 19.99, 12.5, 20) - 62.96) < 0.001);
        check("Округление", Math.abs(OrderCalculator.calculateBase(1, 1.005) - 1.01) < 0.001);
        check("Количество 0", !OrderCalculator.isValid(0, 100, 0));
        check("Количество -1", !OrderCalculator.isValid(-1, 100, 0));
        check("Количество 10001", !OrderCalculator.isValid(10001, 100, 0));
        check("Цена 0", !OrderCalculator.isValid(1, 0, 0));
        check("Цена -1", !OrderCalculator.isValid(1, -1, 0));
        check("Цена выше максимума", !OrderCalculator.isValid(1, 5000000.01, 0));
        check("Скидка -1", !OrderCalculator.isValid(1, 100, -1));
        check("Скидка 30.01", !OrderCalculator.isValid(1, 100, 30.01));
        check("Скидка 30", OrderCalculator.isValid(1, 100, 30));
        check("NaN", !OrderCalculator.isValid(1, Double.NaN, 0));
        check("Infinity", !OrderCalculator.isValid(1, Double.POSITIVE_INFINITY, 0));

        System.out.println("Все проверки пройдены: " + passed);
    }

    private static void check(String name, boolean result) {
        if (!result) {
            throw new IllegalStateException("FAIL: " + name);
        }
        passed++;
        System.out.println("PASS: " + name);
    }
}
