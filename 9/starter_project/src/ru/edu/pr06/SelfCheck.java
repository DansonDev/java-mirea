package ru.edu.pr06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class SelfCheck {
    public static void main(String[] args) {
        if (args.length == 0) {
            runUnits(1, 25);
            runData("data/sample.csv");
        } else if (args[0].equals("--interactive")) {
            runInteractive();
        } else if (args[0].equals("--data")) {
            String path = args.length > 1 ? args[1] : "data/sample.csv";
            runData(path);
        } else if (args[0].equals("--variant")) {
            runUnits(19, 22);
        } else {
            System.out.println("Режимы запуска: --interactive, --data [файл], --variant");
        }
    }

    private static void runUnits(int first, int last) {
        String[] names = {
            "создание StockItem", "отрицательный начальный остаток",
            "увеличение остатка", "приход нуля",
            "уменьшение остатка", "уменьшение сверх остатка",
            "добавление позиции", "дубликат кода", "добавление null",
            "приход с записью движения", "приход по неизвестному коду",
            "выдача с записью движения", "выдача сверх остатка",
            "выдача по неизвестному коду", "две позиции COMPUTER",
            "поиск отсутствующей категории", "копия списка", "сводка по категориям",
            "19А: поиск поставщика", "19А: поставщик не найден",
            "19Б: считаем позиции, включая нулевой остаток", "19Б: пустой склад",
            "точная выдача до нуля", "верхняя граница int", "equals и hashCode в Set"
        };
        int passed = 0;
        for (int number = first; number <= last; number++) {
            if (runUnit(number)) {
                System.out.println("PASS " + number + " " + names[number - 1]);
                passed++;
            } else {
                System.out.println("FAIL " + number + " " + names[number - 1]);
            }
        }
        System.out.println("Unit: " + passed + "/" + (last - first + 1) + " PASS");
        if (passed != last - first + 1) System.exit(1);
    }

    private static boolean runUnit(int number) {
        StockItem notebook = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12, "Orion");
        Warehouse wh = new Warehouse();
        if (number != 7 && number != 9) {
            wh.addItem(notebook);
        }
        String expectedError = "";
        try {
            switch (number) {
                case 1: // StockItem: корректные данные
                    return notebook.getQuantity() == 12;
                case 2: // StockItem: остаток ниже нуля
                    expectedError = "quantity must be >= 0";
                    new StockItem("X", "Y", Category.COMPUTER, -1);
                    break;
                case 3: // increase: приход пяти единиц
                    notebook.increase(5);
                    return notebook.getQuantity() == 17;
                case 4: // increase: нулевое количество
                    expectedError = "q must be > 0";
                    notebook.increase(0);
                    break;
                case 5: // decrease: выдача пяти единиц
                    notebook.decrease(5);
                    return notebook.getQuantity() == 7;
                case 6: // decrease: запрошено 13 при остатке 12
                    expectedError = "quantity cannot become negative";
                    notebook.decrease(13);
                    break;
                case 7: // addItem: склад был пуст
                    wh.addItem(notebook);
                    return wh.itemsCount() == 1;
                case 8: // addItem: повтор кода
                    expectedError = "code already exists";
                    wh.addItem(new StockItem("NB-01", "Notebook Pro", Category.COMPUTER, 3));
                    break;
                case 9: // addItem: отсутствует позиция
                    expectedError = "item is null";
                    wh.addItem(null);
                    break;
                case 10: // receive: обновление остатка и истории
                    wh.receive("NB-01", 5);
                    return notebook.getQuantity() == 17 && wh.movementsCount() == 1;
                case 11: // receive: неизвестный код
                    expectedError = "code not found";
                    wh.receive("XX-99", 5);
                    break;
                case 12: // issue: обновление остатка и истории
                    wh.issue("NB-01", 3);
                    return notebook.getQuantity() == 9 && wh.movementsCount() == 1;
                case 13: // issue: недостаточно единиц
                    expectedError = "quantity cannot become negative";
                    wh.issue("NB-01", 100);
                    break;
                case 14: // issue: неизвестный код
                    expectedError = "code not found";
                    wh.issue("XX-99", 3);
                    break;
                case 15: // findByCategory: две позиции одной категории
                    wh.addItem(new StockItem("PC-01", "PC", Category.COMPUTER, 4));
                    return wh.findByCategory(Category.COMPUTER).size() == 2;
                case 16: // findByCategory: категория отсутствует
                    return wh.findByCategory(Category.DISPLAY).isEmpty();
                case 17: // findByCategory: очистка выданного списка
                    List<StockItem> found = wh.findByCategory(Category.COMPUTER);
                    found.clear();
                    return wh.itemsCount() == 1 && wh.findByCategory(Category.COMPUTER).size() == 1;
                case 18: // totalsByCategory: три категории, для PERIPHERAL две позиции
                    wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7));
                    wh.addItem(new StockItem("KB-01", "Keyboard", Category.PERIPHERAL, 13));
                    wh.addItem(new StockItem("MS-01", "Mouse", Category.PERIPHERAL, 7));
                    Map<Category, Integer> totals = wh.totalsByCategory();
                    return totals.size() == 3 && Integer.valueOf(12).equals(totals.get(Category.COMPUTER))
                            && Integer.valueOf(7).equals(totals.get(Category.DISPLAY))
                            && Integer.valueOf(20).equals(totals.get(Category.PERIPHERAL));
                case 19:
                    return wh.findBySupplier("Orion").equals(List.of(notebook));
                case 20:
                    return wh.findBySupplier("Other").isEmpty();
                case 21:
                    wh.addItem(new StockItem("KB", "Keyboard", Category.PERIPHERAL, 0, "Orion"));
                    wh.addItem(new StockItem("MN", "Monitor", Category.DISPLAY, 7, "Vega"));
                    return wh.addSupplierSummary(wh).equals(Map.of("Orion", 2, "Vega", 1));
                case 22:
                    return wh.addSupplierSummary(new Warehouse()).isEmpty();
                case 23: // decrease: точная выдача до нуля
                    notebook.decrease(12);
                    return notebook.getQuantity() == 0;
                case 24: // increase: достижение и превышение верхней границы int
                    notebook.increase(Integer.MAX_VALUE - 12);
                    if (notebook.getQuantity() != Integer.MAX_VALUE) {
                        return false;
                    }
                    expectedError = "quantity exceeds int range";
                    notebook.increase(1);
                    break;
                case 25: // StockItem: одинаковый код при разных полях
                    StockItem sameCode = new StockItem("NB-01", "Other", Category.DISPLAY, 1);
                    Set<StockItem> set = new HashSet<>();
                    set.add(notebook);
                    set.add(sameCode);
                    return notebook.equals(sameCode) && notebook.hashCode() == sameCode.hashCode()
                            && set.size() == 1;
                default:
                    return false;
            }
        } catch (RuntimeException e) {
            return e instanceof IllegalArgumentException && expectedError.equals(e.getMessage()) && wh.movementsCount() == 0;
        }
        return false;
    }

    private static void runData(String path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(path));
        } catch (IOException e) {
            System.out.println("FAIL data: " + e.getMessage());
            System.exit(1);
            return;
        }

        Warehouse wh = new Warehouse();
        int passed = 0;
        int rows = 0;
        boolean hasSupplier = !lines.isEmpty() && lines.get(0).contains(";supplier");
        int columns = hasSupplier ? 5 : 4;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            rows++;
            String[] parts = line.split(";", -1);
            String expected = parts.length == columns + 1 ? parts[columns] : "";
            if (parts.length == columns) {
                expected = "OK:qty=<число>";
            }
            String actual = addCsvItem(wh, parts, columns);
            if (expected.equals(actual) || (parts.length == columns && actual.startsWith("OK:qty="))) {
                System.out.println("PASS data/" + (i + 1) + " " + actual);
                passed++;
            } else {
                System.out.println("FAIL data/" + (i + 1) + ": expected " + expected + ", actual " + actual);
            }
        }
        System.out.println("Data: " + passed + "/" + rows + " PASS");
        System.out.println("suppliers=" + wh.addSupplierSummary(wh));
        System.out.println("positions=" + wh.itemsCount() + " totals=" + wh.totalsByCategory());
        if (passed != rows) System.exit(1);
    }

    private static String addCsvItem(Warehouse wh, String[] parts, int columns) {
        if (parts.length < columns || parts.length > columns + 1) {
            return "SKIP:invalid number of fields";
        }
        for (String part : parts) {
            if (!part.equals(part.strip())) {
                return "SKIP:surrounding spaces";
            }
        }

        Category category;
        try {
            category = Category.valueOf(parts[2]);
        } catch (IllegalArgumentException e) {
            return "SKIP:category not found";
        }

        int quantity;
        try {
            quantity = Integer.parseInt(parts[3]);
        } catch (NumberFormatException e) {
            return "SKIP:quantity not a number";
        }

        try {
            StockItem item = new StockItem(parts[0], parts[1], category, quantity,
                    columns == 5 ? parts[4] : "Не указан");
            wh.addItem(item);
            return "OK:qty=" + item.getQuantity();
        } catch (IllegalArgumentException e) {
            if (quantity < 0 && e.getMessage().equals("quantity must be >= 0")) {
                return "SKIP:quantity < 0";
            }
            return "SKIP:" + e.getMessage();
        }
    }

    private static void runInteractive() {
        Warehouse wh = new Warehouse();
        System.out.println("add <code> <name> <category> <qty> [supplier], receive <code> <qty>, issue <code> <qty>");
        System.out.println("find <category>, totals, supplier <name>, suppliers, exit");
        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().strip();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equals("exit")) {
                    return;
                }
                try {
                    runCommand(wh, line.split("\\s+"));
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        }
    }

    private static void runCommand(Warehouse wh, String[] parts) {
        switch (parts[0]) {
            case "add":
                if (parts.length != 6) requireArguments(parts, 5, "add <code> <name> <category> <qty> [supplier]");
                StockItem item = new StockItem(parts[1], parts[2], Category.valueOf(parts[3]),
                        Integer.parseInt(parts[4]), parts.length == 6 ? parts[5] : "Не указан");
                wh.addItem(item);
                System.out.println("OK " + item.getCode() + " qty=" + item.getQuantity());
                break;
            case "receive":
                requireArguments(parts, 3, "receive <code> <qty>");
                wh.receive(parts[1], Integer.parseInt(parts[2]));
                System.out.println("OK RECEIVE " + parts[1] + " movements=" + wh.movementsCount());
                break;
            case "issue":
                requireArguments(parts, 3, "issue <code> <qty>");
                wh.issue(parts[1], Integer.parseInt(parts[2]));
                System.out.println("OK ISSUE " + parts[1] + " movements=" + wh.movementsCount());
                break;
            case "find":
                requireArguments(parts, 2, "find <category>");
                List<StockItem> found = wh.findByCategory(Category.valueOf(parts[1]));
                for (StockItem position : found) {
                    System.out.println(position.getCode() + " " + position.getName()
                            + " qty=" + position.getQuantity());
                }
                System.out.println("positions=" + found.size());
                break;
            case "totals":
                requireArguments(parts, 1, "totals");
                System.out.println(wh.totalsByCategory());
                break;
            case "supplier":
                requireArguments(parts, 2, "supplier <name>");
                List<StockItem> supplied = wh.findBySupplier(parts[1]);
                for (StockItem position : supplied) {
                    System.out.println(position.getCode() + " " + position.getName());
                }
                System.out.println("positions=" + supplied.size());
                break;
            case "suppliers":
                requireArguments(parts, 1, "suppliers");
                System.out.println(wh.addSupplierSummary(wh));
                break;
            default:
                System.out.println("Неизвестная команда");
        }
    }

    private static void requireArguments(String[] parts, int count, String command) {
        if (parts.length != count) {
            throw new IllegalArgumentException(command);
        }
    }
}
