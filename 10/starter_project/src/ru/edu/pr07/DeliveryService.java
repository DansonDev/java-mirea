package ru.edu.pr07;

import java.util.List;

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

    public static double addAverageCost(DeliveryService service, List<DeliveryRequest> requests) {
        if (requests.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (DeliveryRequest req : requests) {
            total += service.calculate(req);
        }
        return total / requests.size();
    }
}
