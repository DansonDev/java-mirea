package ru.edu.pr07;

public record DeliveryRequest(DeliveryType type, double distanceKm,
                              double weightKg, double orderAmount) {
    public DeliveryRequest {
        if (type == null) {
            throw new IllegalArgumentException("missing delivery type");
        }
        if (!Double.isFinite(distanceKm) || distanceKm < 0) {
            throw new IllegalArgumentException("distance must be finite and >= 0");
        }
        if (!Double.isFinite(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException("weight must be finite and > 0");
        }
        if (!Double.isFinite(orderAmount) || orderAmount < 0) {
            throw new IllegalArgumentException("order amount must be finite and >= 0");
        }
    }
}
