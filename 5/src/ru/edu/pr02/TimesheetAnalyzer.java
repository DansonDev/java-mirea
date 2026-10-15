package ru.edu.pr02;

public class TimesheetAnalyzer {
    private static final int DAYS = 5;
    private static final int MAX_HOURS = 16;
    private static final int DAILY_NORM = 8;
    private static final int WEEKLY_NORM = 40;

    public static int[] parseHours(String line) {
        if (line == null || line.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: структура - строка пустая");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != DAYS) {
            throw new IllegalArgumentException("Ошибка: структура - ожидалось 5 значений, получено " + parts.length);
        }
        int[] hours = new int[DAYS];
        for (int i = 0; i < DAYS; i++) {
            String error = "Ошибка: позиция " + (i + 1) + " - ";
            if (!parts[i].matches("0|[1-9][0-9]*")) {
                throw new IllegalArgumentException(error + "неверный формат целого числа: \"" + parts[i] + "\"");
            }
            try {
                hours[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(error + "число слишком большое");
            }
            if (hours[i] > MAX_HOURS) {
                throw new IllegalArgumentException(error + "значение вне диапазона [0, " + MAX_HOURS + "]");
            }
        }
        return hours;
    }

    public static int total(int[] hours) {
        checkArray(hours);
        int sum = 0;
        for (int value : hours) {
            sum += value * value;
        }
        return sum;
    }

    public static double average(int[] hours) {
        return Math.round(sumHours(hours) * 100.0 / DAYS) / 100.0;
    }

    public static int overtimeDays(int[] hours) {
        checkArray(hours);
        int count = 0;
        for (int value : hours) {
            if (value > DAILY_NORM) {
                count++;
            }
        }
        return count;
    }

    public static int weeklyOvertime(int[] hours) {
        return Math.max(0, sumHours(hours) - WEEKLY_NORM);
    }

    public static double addVariance(int[] hours) {
        double mean = average(hours);
        double sum = 0;
        for (int value : hours) {
            double difference = value - mean;
            sum += difference * difference;
        }
        return sum / DAYS;
    }

    // В варианте 19 total считает квадраты, а здесь нужны обычные часы.
    private static int sumHours(int[] hours) {
        checkArray(hours);
        int sum = 0;
        for (int value : hours) {
            sum += value;
        }
        return sum;
    }

    private static void checkArray(int[] hours) {
        if (hours == null) {
            throw new IllegalArgumentException("hours is null");
        }
        if (hours.length != DAYS) {
            throw new IllegalArgumentException("hours length must be 5, got " + hours.length);
        }
    }
}
