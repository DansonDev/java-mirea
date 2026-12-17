package ru.edu.pr04;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {
    private static int passed;
    private static int count;

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--interactive")) {
            interactive();
            return;
        }
        variantChecks();
        if (args.length > 0 && args[0].equals("--variant")) {
            if (passed != count) System.exit(1);
            return;
        }
        unitChecks();
        System.out.println("Unit: " + passed + "/" + count + " PASS");
        dataChecks(args.length > 0 ? args[0] : "data/sample.csv");
        System.out.println("SelfCheck: " + passed + "/" + count + " PASS");
        if (passed != count) System.exit(1);
    }

    private static Order newOrder() {
        return new OrderService().createOrder(new Employee("E01", "Борис Нехорошев"));
    }

    private static void variantChecks() {
        Product mouse = new Product("M", "Mouse", 1000);
        OrderService service = new OrderService();
        Order order = newOrder();
        check(new OrderItem(mouse, 1, "x".repeat(200)).getComment().length() == 200,
                "19А: 200 символов разрешены");
        try {
            order.addProduct(mouse, 1, "x".repeat(201));
            check(false, "19А: превышена длина");
        } catch (IllegalArgumentException e) {
            check(order.getItems().isEmpty(), "19А: 201 символ отклонён");
        }
        order.addProduct(mouse, 1, null);
        check(service.addCommentSummary(order).isEmpty(), "19Б: без комментариев");
        order.addProduct(new Product("K", "Keyboard", 2000), 1, "Офис");
        order.addProduct(new Product("L", "Lamp", 100), 1);
        order.addProduct(new Product("P", "Printer", 32000), 1, "Склад");
        check(service.addCommentSummary(order).equals("Офис; Склад"), "19Б: Офис; Склад");
    }

    private static void unitChecks() {
        Product mouse = new Product("P1", "Mouse", 1000);
        Product keyboard = new Product("P2", "Keyboard", 2000);
        check(mouse.getId().equals("P1") && mouse.getName().equals("Mouse")
                && mouse.getPrice() == 1000, "Product: корректные параметры");
        badProduct(null, "Mouse", 1000);
        badProduct("", "Mouse", 1000);
        badProduct("P1", null, 1000);
        badProduct("P1", "Mouse", 0);
        badProduct("P1", "Mouse", -100);

        OrderItem item = new OrderItem(mouse, 2);
        check(item.getQuantity() == 2 && item.getLineTotal() == 2000, "OrderItem: количество и сумма");
        badQuantity(mouse, 0);
        badQuantity(mouse, 101);
        check(new OrderItem(mouse, 1).getQuantity() == 1, "quantity: нижняя граница 1");
        check(new OrderItem(mouse, 100).getQuantity() == 100, "quantity: верхняя граница 100");
        item.increase(3);
        check(item.getQuantity() == 5, "increase: 2 + 3 = 5");

        Order order = newOrder();
        order.addProduct(mouse, 2);
        order.addProduct(keyboard, 3);
        check(order.getItems().size() == 2, "addProduct: разные товары");
        Order merged = newOrder();
        merged.addProduct(mouse, 2);
        merged.addProduct(mouse, 1);
        check(merged.getItems().size() == 1 && merged.getItems().get(0).getQuantity() == 3,
                "addProduct: повтор объединён");
        check(order.total() == 8000, "total: сумма двух позиций");
        order.confirm();
        check(order.getStatus() == OrderStatus.CONFIRMED, "confirm: смена статуса");
        rejectedConfirm(newOrder());
        rejectedAdd(order, mouse, 1);

        badProduct("P1", " ", 1000);
        badProduct("P1", "Mouse", Double.NaN);
        badProduct("P1", "Mouse", Double.POSITIVE_INFINITY);
        badQuantity(null, 1);
        badIncrease(item, 0);
        badIncrease(item, Integer.MAX_VALUE);
        rejectedConfirm(order);
        try {
            order.removeProduct("P1");
            check(false, "removeProduct: подтверждённый заказ");
        } catch (IllegalStateException e) {
            check(order.getItems().size() == 2, "removeProduct: подтверждённый заказ защищён");
        }
        try {
            order.getItems().clear();
            check(false, "getItems: изменение списка");
        } catch (UnsupportedOperationException e) {
            check(true, "getItems: список неизменяемый");
        }
        List<OrderItem> copy = order.getItems();
        copy.get(0).increase(1);
        check(order.total() == 8000 && order.getItems().get(0).getQuantity() == 2,
                "getItems: количество защищено копией позиции");
        merged.removeProduct("P1");
        check(merged.getItems().isEmpty() && merged.total() == 0, "removeProduct: итог пересчитан");
        merged.removeProduct("missing");
        check(merged.total() == 0, "removeProduct: отсутствующий id");

        Order duplicate = newOrder();
        duplicate.addProduct(new Product("D1", "Cable", 1), 100);
        rejectedAdd(duplicate, new Product("D1", "Cable", 1), 1);
        Order prices = newOrder();
        prices.addProduct(mouse, 1);
        prices.addProduct(new Product("P1", "Mouse", 30000), 1);
        check(prices.total() == 2000 && prices.getItems().size() == 1,
                "Повтор id сохраняет первоначальную цену");
    }

    private static void badProduct(String id, String name, double price) {
        try {
            new Product(id, name, price);
            check(false, "Product: неверные параметры");
        } catch (IllegalArgumentException e) {
            check(true, "Product: " + e.getMessage());
        }
    }

    private static void badQuantity(Product product, int quantity) {
        try {
            new OrderItem(product, quantity);
            check(false, "OrderItem: неверные параметры");
        } catch (IllegalArgumentException e) {
            check(true, "OrderItem: " + e.getMessage());
        }
    }

    private static void badIncrease(OrderItem item, int delta) {
        int oldQuantity = item.getQuantity();
        try {
            item.increase(delta);
            check(false, "increase: неверное приращение");
        } catch (IllegalArgumentException e) {
            check(item.getQuantity() == oldQuantity, "increase: ошибка без изменения количества");
        }
    }

    private static void rejectedAdd(Order order, Product product, int quantity) {
        double oldTotal = order.total();
        int oldSize = order.getItems().size();
        try {
            order.addProduct(product, quantity);
            check(false, "addProduct: ожидалась ошибка");
        } catch (IllegalArgumentException | IllegalStateException e) {
            check(order.total() == oldTotal && order.getItems().size() == oldSize,
                    "addProduct: " + e.getMessage() + ", заказ сохранён");
        }
    }

    private static void rejectedConfirm(Order order) {
        OrderStatus oldStatus = order.getStatus();
        try {
            order.confirm();
            check(false, "confirm: ожидалась ошибка");
        } catch (IllegalStateException e) {
            check(order.getStatus() == oldStatus, "confirm: " + e.getMessage());
        }
    }

    private static String addLine(Order order, String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 4 && fields.length != 5) {
            throw new IllegalArgumentException("expected 4 or 5 fields");
        }
        for (String field : fields) {
            if (!field.equals(field.strip())) {
                throw new IllegalArgumentException("surrounding spaces are not allowed");
            }
        }
        Product product = new Product(fields[0], fields[1], Double.parseDouble(fields[2]));
        int quantity = Integer.parseInt(fields[3]);
        boolean merged = false;
        for (OrderItem item : order.getItems()) {
            if (item.getProduct().getId().equals(product.getId())) merged = true;
        }
        order.addProduct(product, quantity, fields.length == 5 ? fields[4] : "");
        for (OrderItem item : order.getItems()) {
            if (item.getProduct().getId().equals(product.getId())) {
                return "OK:" + (merged ? "merged," : "") + "qty=" + item.getQuantity();
            }
        }
        throw new IllegalStateException("product was not added");
    }

    private static void dataChecks(String filename) throws IOException {
        Order order = newOrder();
        int lineNumber = 0;
        for (String line : Files.readAllLines(Path.of(filename))) {
            lineNumber++;
            if (line.isBlank() || line.startsWith("#") || line.startsWith("productId;")) continue;
            String[] fields = line.split(";", -1);
            if (fields[0].equals("TOTAL") && fields.length == 3) {
                check(order.getItems().size() == Integer.parseInt(fields[1])
                        && Math.abs(order.total() - Double.parseDouble(fields[2])) < 0.0001,
                        "CSV: итоговое количество позиций и сумма");
                continue;
            }
            if (fields.length < 4 || fields.length > 6) {
                check(false, "CSV строка " + lineNumber + ": неверное число полей");
                continue;
            }
            String input = fields[0] + ";" + fields[1] + ";" + fields[2] + ";" + fields[3];
            if (fields.length == 6) input += ";" + fields[4];
            String actual;
            try {
                actual = addLine(order, input);
            } catch (IllegalArgumentException | IllegalStateException e) {
                actual = "SKIP:" + e.getMessage();
            }
            if (fields.length >= 5) {
                check(actual.equals(fields[fields.length - 1]), "CSV строка " + lineNumber + ": " + actual);
            } else {
                System.out.println("CSV строка " + lineNumber + ": " + actual);
            }
        }
        System.out.println("CSV: позиций = " + order.getItems().size() + ", сумма = " + order.total());
    }

    private static void interactive() {
        Order order = newOrder();
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите productId;name;price;quantity[;comment]");
        System.out.println("Команды: remove ID, confirm, show, exit.");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank() || line.equals("exit")) break;
            try {
                if (line.equals("confirm")) order.confirm();
                else if (line.startsWith("remove ")) order.removeProduct(line.substring(7));
                else if (!line.equals("show")) System.out.println(addLine(order, line));
                printOrder(order);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void printOrder(Order order) {
        System.out.println("Сотрудник: " + order.getEmployee().fullName() + ", статус: " + order.getStatus());
        for (OrderItem item : order.getItems()) {
            System.out.println(item.getProduct().getId() + " " + item.getProduct().getName()
                    + ": " + item.getQuantity() + " шт., " + item.getLineTotal() + " руб.");
        }
        System.out.println("Комментарии: " + new OrderService().addCommentSummary(order));
        System.out.println("Позиций: " + order.getItems().size() + ", итого: " + order.total() + " руб.");
    }

    private static void check(boolean ok, String name) {
        count++;
        if (ok) passed++;
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }
}
