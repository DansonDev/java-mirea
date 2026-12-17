package ru.edu.pr04;

public class Task3 {
    public static void main(String[] args) {
        System.out.println("Задание 3. R2: название не должно быть null или пустым.");
        System.out.println("Проверка: Product.java, строки 12-14.");
        String[] names = {null, "", "   ", "Mouse"};
        for (String name : names) {
            String value = name == null ? "null" : "\"" + name + "\"";
            try {
                Product product = new Product("P1", name, 1000);
                System.out.println("name = " + value + " -> товар создан: " + product.getName());
            } catch (IllegalArgumentException e) {
                System.out.println("name = " + value + " -> IllegalArgumentException: " + e.getMessage());
            }
        }
    }
}
