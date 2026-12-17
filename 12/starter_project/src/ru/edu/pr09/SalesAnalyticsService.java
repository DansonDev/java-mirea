package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SalesAnalyticsService {
    public static final double LARGE_SALE_MIN = 250_000;

    public List<Sale> topSales(List<Sale> sales, int limit) {
        return topSales(sales, LARGE_SALE_MIN, limit);
    }

    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Лимит должен быть неотрицательным");
        }
        Comparator<Sale> order = Comparator.comparingDouble(Sale::amount).reversed();
        return sales.stream()
                .filter(sale -> sale.amount() >= min)
                .sorted(order)
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Optional<Sale> maxSale(List<Sale> sales) {
        return sales.stream().max(Comparator.comparingDouble(Sale::amount));
    }

    public Map<String, Double> totalsByManager(List<Sale> sales) {
        return sales.stream().collect(Collectors.groupingBy(
                Sale::manager, Collectors.summingDouble(Sale::amount)));
    }

    public double averageByRegion(List<Sale> sales, String region) {
        return sales.stream()
                .filter(sale -> sale.region().equals(region))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    public long countAboveAverage(List<Sale> sales) {
        double average = sales.stream().mapToDouble(Sale::amount).average().orElse(0.0);
        return sales.stream().filter(sale -> sale.amount() > average).count();
    }
}
