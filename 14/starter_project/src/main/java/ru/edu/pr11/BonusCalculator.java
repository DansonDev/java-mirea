package ru.edu.pr11;

public class BonusCalculator {
    public double calculate(EmployeePerformance p) {
        if (!Double.isFinite(p.salary()) || p.salary() < 0) {
            throw new IllegalArgumentException("Зарплата должна быть неотрицательной");
        }
        if (!Double.isFinite(p.kpiPercent()) || p.kpiPercent() < 0 || p.kpiPercent() > 100) {
            throw new IllegalArgumentException("KPI должен быть от 0 до 100");
        }
        if (p.rating() < 1 || p.rating() > 5) {
            throw new IllegalArgumentException("Рейтинг должен быть от 1 до 5");
        }
        if (p.years() < 0) {
            throw new IllegalArgumentException("Стаж должен быть неотрицательным");
        }

        double rate = p.kpiPercent() >= 80 ? 0.15 : 0.05;
        if (p.rating() == 5) {
            rate += 0.10;
        }
        if (p.years() > 5) {
            rate += 0.02;
        }
        return p.salary() * rate;
    }
}
