package ru.edu.pr07;

public class DronePolicy implements DeliveryPolicy {
    @Override
    public boolean supports(DeliveryRequest req) {
        return req.type() == DeliveryType.DRONE && req.weightKg() <= 5 && req.distanceKm() <= 20;
    }

    @Override
    public double calculateCost(DeliveryRequest req) {
        return req.distanceKm() * 200.0;
    }
}
