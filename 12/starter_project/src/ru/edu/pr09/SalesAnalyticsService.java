package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SalesAnalyticsService {
    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Лимит должен быть неотрицательным");
        }
        Comparator<Sale> order = Comparator.comparingDouble(Sale::amount).reversed()
                .thenComparing(Sale::region);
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

    public List<Sale> sortByRegionThenAmount(List<Sale> sales) {
        Comparator<Sale> order = Comparator.comparing(Sale::region)
                .thenComparing(Comparator.comparingDouble(Sale::amount).reversed());
        return sales.stream()
                .sorted(order)
                .collect(Collectors.toList());
    }
}
