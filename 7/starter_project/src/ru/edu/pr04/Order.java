package ru.edu.pr04;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class Order {
    // Вариант 5: лимит суммы заказа 30 тысяч рублей.
    public static final double MAX_TOTAL = 30_000;
    private final Employee employee;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "employee is null");
    }

    public void addProduct(Product product, int quantity) {
        checkDraft();
        OrderItem newItem = new OrderItem(product, quantity);
        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                // При повторе сохраняется цена уже добавленного товара.
                checkTotalLimit(item.getProduct().getPrice() * quantity);
                item.increase(quantity);
                return;
            }
        }
        checkTotalLimit(newItem.getLineTotal());
        items.add(newItem);
    }

    public void removeProduct(String productId) {
        checkDraft();
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("productId is null or blank");
        }
        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getProduct().getId().equals(productId)) {
                iterator.remove();
                return;
            }
        }
    }

    public double total() {
        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getLineTotal();
        }
        return sum;
    }

    public void confirm() {
        checkDraft();
        if (items.isEmpty()) {
            throw new IllegalStateException("order is empty");
        }
        status = OrderStatus.CONFIRMED;
    }

    public List<OrderItem> getItems() {
        // Копируем и позиции: через геттер нельзя изменить количество в заказе.
        List<OrderItem> copy = new ArrayList<>();
        for (OrderItem item : items) {
            copy.add(new OrderItem(item.getProduct(), item.getQuantity()));
        }
        return List.copyOf(copy);
    }

    public Employee getEmployee() { return employee; }
    public OrderStatus getStatus() { return status; }

    private void checkDraft() {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("order is confirmed");
        }
    }

    private void checkTotalLimit(double addedSum) {
        if (total() + addedSum > MAX_TOTAL) {
            throw new IllegalArgumentException("order total must be <= " + MAX_TOTAL);
        }
    }
}
