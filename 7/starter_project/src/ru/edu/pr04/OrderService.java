package ru.edu.pr04;

import java.util.StringJoiner;

public class OrderService {
    public Order createOrder(Employee e) {
        return new Order(e);
    }

    public String addCommentSummary(Order order) {
        StringJoiner comments = new StringJoiner("; ");
        for (OrderItem item : order.getItems()) {
            if (!item.getComment().isBlank()) {
                comments.add(item.getComment());
            }
        }
        return comments.toString();
    }
}
