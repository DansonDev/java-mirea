package ru.edu.pr04;

public class Task4 {
    public static void main(String[] args) {
        System.out.println("Задание 4. R3: цена должна быть строго больше нуля.");
        System.out.println("Проверка: Product.java, строки 15-17.");
        double[] prices = {0, -100, 1000};
        for (double price : prices) {
            try {
                Product product = new Product("P1", "Mouse", price);
                System.out.println("price = " + price + " -> товар создан, цена: " + product.getPrice());
            } catch (IllegalArgumentException e) {
                System.out.println("price = " + price + " -> IllegalArgumentException: " + e.getMessage());
            }
        }
    }
}
