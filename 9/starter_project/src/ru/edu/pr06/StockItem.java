package ru.edu.pr06;

public class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private final String supplier;
    private int quantity;

    public StockItem(String code, String name, Category category, int quantity) {
        this(code, name, category, quantity, "Не указан");
    }

    public StockItem(String code, String name, Category category, int quantity, String supplier) {
        if (supplier == null || supplier.isBlank()) {
            throw new IllegalArgumentException("supplier is blank");
        }
        this.supplier = supplier;
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code is blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("category is null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be >= 0");
        }
        this.code = code;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
    }

    public void increase(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        if (q > Integer.MAX_VALUE - quantity) {
            throw new IllegalArgumentException("quantity exceeds int range");
        }
        quantity += q;
    }

    public void decrease(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        if (q > quantity) {
            throw new IllegalArgumentException("quantity cannot become negative");
        }
        quantity -= q;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public String getSupplier() {
        return supplier;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof StockItem)) {
            return false;
        }
        StockItem item = (StockItem) other;
        return code.equals(item.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
