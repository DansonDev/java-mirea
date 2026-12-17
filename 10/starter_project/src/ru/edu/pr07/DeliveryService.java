package ru.edu.pr07;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        this.factory = factory;
    }

    public double calculate(DeliveryRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("missing delivery request");
        }
        DeliveryPolicy policy = factory.get(req.type());
        if (!policy.supports(req)) {
            throw new IllegalArgumentException("weight or distance exceeds limit");
        }
        return policy.calculateCost(req);
    }

    public boolean addStandardAvailable(DeliveryRequest req) {
        return req != null && factory.get(DeliveryType.STANDARD).supports(req);
    }
}
