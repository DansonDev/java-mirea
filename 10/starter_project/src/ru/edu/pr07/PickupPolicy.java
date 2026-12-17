package ru.edu.pr07;

public class PickupPolicy implements DeliveryPolicy {
    @Override
    public boolean supports(DeliveryRequest req) {
        return true;
    }

    @Override
    public double calculateCost(DeliveryRequest req) {
        return 0.0;
    }
}
