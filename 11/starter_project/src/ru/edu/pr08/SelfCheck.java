package ru.edu.pr08;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SelfCheck {
    private static final String HEADER = "inn;name;email\n";
    private static final String INN_LENGTH_ERROR = "ИНН должен содержать 10 или 12 цифр";
    private static final String FIRST = "1234567890;Иван;ivan@gmail.com";
    private static final String SECOND = "9876543210;Анна;anna@mail.ru";
    private static final String THIRD = "5555555555;Пётр;petr@yandex.ru";

    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                boolean unitsOk = runUnits(1, 28);
                boolean dataOk = runData();
                if (!unitsOk || !dataOk) {
                    System.exit(1);
                }
            } else if (args.length == 1 && args[0].equals("--interactive")) {
                runInteractive();
            } else if (args.length == 1 && args[0].equals("--data")) {
                if (!runData()) {
                    System.exit(1);
                }
            } else if (args.length == 1 && args[0].equals("--variant")) {
                if (!runUnits(19, 22)) {
                    System.exit(1);
                }
            } else if (args.length == 2 && args[0].equals("--file")) {
                showResult(new ClientImporter(new ClientRepository()).importFile(Path.of(args[1])));
            } else {
                System.out.println("Доступные параметры: --interactive, --data, --variant, --file путь");
                System.exit(1);
            }
        } catch (IOException e) {
            System.err.println("Ошибка файла (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            System.exit(1);
        }
    }

    private static boolean runUnits(int first, int last) throws IOException {
        int passed = 0;
        for (int number = first; number <= last; number++) {
            boolean ok = runUnit(number);
            System.out.println((ok ? "PASS " : "FAIL ") + number);
            if (ok) {
                passed++;
            }
        }
        System.out.println("Unit: " + passed + "/" + (last - first + 1) + " PASS");
        return passed == last - first + 1;
    }

    private static boolean runUnit(int number) throws IOException {
        ClientCsvParser parser = new ClientCsvParser();
        ClientValidator validator = new ClientValidator();
        ClientRepository repository = new ClientRepository();
        switch (number) {
            case 1:
                ClientDraft draft = parser.parse(FIRST, 1);
                return draft.equals(new ClientDraft("1234567890", "Иван", "ivan@gmail.com"));
            case 2:
                return parseError("1234567890;Иван").equals("ожидается 3 поля");
            case 3:
                return parser.parse("", 1) == null;
            case 4:
                return validation("1234567890", "ivan@gmail.com").isEmpty();
            case 5:
                return validation("123456789012", "ivan@gmail.com").isEmpty();
            case 6:
                return validation("12345678901", "ivan@gmail.com")
                        .equals(List.of(INN_LENGTH_ERROR));
            case 7:
                return validation("12345abc90", "ivan@gmail.com")
                        .equals(List.of("ИНН должен содержать только цифры"));
            case 8:
                return validation("1234567890", "ivan@mail.ru").isEmpty();
            case 9:
                return validation("1234567890", "ivanmail.ru").equals(List.of("email должен содержать @"));
            case 10:
                return validation("1234567890", "@mail.ru").equals(List.of("email: пустая левая часть"));
            case 11:
                ImportResult valid = importRows(repository, FIRST + "\n" + SECOND + "\n" + THIRD);
                showResult(valid);
                return valid.accepted() == 3 && valid.rejected() == 0;
            case 12:
                ImportResult mixed = importRows(repository, "12345;Ошибка;bad@mail.ru\n"
                        + "7700000000;Ошибка;badmail\n" + THIRD);
                showResult(mixed);
                return mixed.accepted() == 1 && mixed.errors().equals(List.of(
                        new ImportError(2, INN_LENGTH_ERROR),
                        new ImportError(3, "email должен содержать @")))
                        && repository.findByInn("5555555555") != null;
            case 13:
                return checkMissingFile();
            case 14:
                ImportResult header = importRows(repository, FIRST + "\n" + SECOND);
                return header.accepted() == 2 && header.rejected() == 0;
            case 15:
                ImportResult duplicate = importRows(repository, FIRST + "\n1234567890;Повтор;new@yandex.ru");
                showResult(duplicate);
                return duplicate.accepted() == 1 && duplicate.errors().equals(
                        List.of(new ImportError(3, "дубликат ИНН 1234567890")))
                        && new Client("1234567890", "Иван", "ivan@gmail.com")
                                .equals(repository.findByInn("1234567890"));
            case 16:
                ImportResult blank = importRows(repository, "\n# Комментарий\n  \n" + FIRST);
                return blank.accepted() == 1 && blank.rejected() == 0;
            case 17:
                ImportResult counts = new ImportResult();
                for (int i = 0; i < 5; i++) {
                    counts.addAccepted();
                }
                counts.addError(new ImportError(7, "ошибка"));
                counts.addError(new ImportError(8, "ошибка"));
                return counts.accepted() == 5 && counts.rejected() == 2;
            case 18:
                ImportResult errors = new ImportResult();
                errors.addError(new ImportError(3, "ожидается 3 поля"));
                return errors.errors().get(0).toString().equals("строка 3: ожидается 3 поля");
            case 19:
                return validation("1234567890", "ivan@gmail.com").isEmpty()
                        && validation("1234567890", "ivan@mail.ru").isEmpty()
                        && validation("1234567890", "ivan@yandex.ru").isEmpty()
                        && validation("1234567890", "ivan@GMAIL.COM").isEmpty();
            case 20:
                return validation("1234567890", "ivan@example.com")
                        .equals(List.of("домен email не в белом списке"))
                        && validation("1234567890", "ivan@fakegmail.com")
                                .equals(List.of("домен email не в белом списке"));
            case 21:
                String domain = validator.addEmailDomain("ivan@gmail.com");
                System.out.println("ivan@gmail.com -> " + domain);
                return domain.equals("gmail.com");
            case 22:
                return validator.addEmailDomain("ivan@@mail.ru").isEmpty()
                        && validator.addEmailDomain("ivan@").isEmpty()
                        && validator.addEmailDomain("ivanmail.ru").isEmpty()
                        && validator.addEmailDomain("@mail.ru").isEmpty()
                        && validator.addEmailDomain(null).isEmpty();
            case 23:
                Client client = new Client("1234567890", "Иван", "ivan@gmail.com");
                System.out.println(client.inn() + "; " + client.name() + "; " + client.email());
                return client.inn().equals("1234567890") && client.name().equals("Иван")
                        && client.email().equals("ivan@gmail.com");
            case 24:
                return parseError(FIRST + ";лишнее").equals("ожидается 3 поля");
            case 25:
                return validation("12345", "ivan@gmail.com")
                        .equals(List.of(INN_LENGTH_ERROR));
            case 26:
                return validation("1234567890", "ivan@").equals(List.of("email: пустая правая часть"))
                        && validation("1234567890", "").equals(List.of("email должен содержать @"));
            case 27:
                return validation("1234567890", "ivan@gmail.com", "").equals(List.of("имя обязательно"))
                        && parseError("1234567890; Иван;ivan@gmail.com").equals("пробелы по краям поля");
            case 28:
                ImportResult thirdLine = importRows(repository, FIRST + "\n12345;Ошибка;bad@mail.ru\n" + THIRD);
                showResult(thirdLine);
                return thirdLine.accepted() == 2
                        && thirdLine.errors().equals(List.of(new ImportError(3, INN_LENGTH_ERROR)))
                        && repository.findByInn("5555555555") != null;
            default:
                return false;
        }
    }

    private static List<String> validation(String inn, String email) {
        return validation(inn, email, "Иван");
    }

    private static List<String> validation(String inn, String email, String name) {
        return new ClientValidator().validate(new ClientDraft(inn, name, email));
    }

    private static String parseError(String line) {
        try {
            new ClientCsvParser().parse(line, 1);
            return "";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static ImportResult importRows(ClientRepository repository, String rows) throws IOException {
        Path file = Files.createTempFile("pr11-", ".csv");
        try {
            Files.writeString(file, HEADER + rows);
            return new ClientImporter(repository).importFile(file);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static boolean checkMissingFile() throws IOException {
        Path directory = Files.createTempDirectory("pr11-");
        try {
            new ClientImporter(new ClientRepository()).importFile(directory.resolve("missing.csv"));
            return false;
        } catch (IOException e) {
            System.out.println("IOException: " + e.getClass().getSimpleName());
            return true;
        } finally {
            Files.deleteIfExists(directory);
        }
    }

    private static boolean runData() throws IOException {
        Path path = Path.of("data/sample.csv");
        List<String> lines = Files.readAllLines(path);
        ClientRepository repository = new ClientRepository();
        ImportResult result = new ClientImporter(repository).importFile(path);
        Map<Integer, String> actualErrors = new HashMap<>();
        for (ImportError error : result.errors()) {
            actualErrors.put(error.lineNumber(), error.message());
        }
        Map<Integer, String> expectedErrors = Map.ofEntries(
                Map.entry(5, INN_LENGTH_ERROR),
                Map.entry(6, INN_LENGTH_ERROR),
                Map.entry(7, "ИНН должен содержать только цифры"),
                Map.entry(8, "email должен содержать @"),
                Map.entry(9, "email: пустая левая часть"),
                Map.entry(10, "дубликат ИНН 7701234567"),
                Map.entry(11, "ожидается 3 поля"),
                Map.entry(14, "домен email не в белом списке"),
                Map.entry(15, "домен email не в белом списке"),
                Map.entry(16, "email должен содержать один @"));
        int checked = 0;
        int passed = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            int lineNumber = i + 1;
            String expectedError = expectedErrors.get(lineNumber);
            String actualError = actualErrors.get(lineNumber);
            boolean ok;
            if (expectedError == null && actualError == null) {
                String[] fields = line.split(";", -1);
                ok = fields.length == 3 && new Client(fields[0], fields[1], fields[2])
                        .equals(repository.findByInn(fields[0]));
            } else {
                ok = expectedError != null && expectedError.equals(actualError);
            }
            System.out.println((ok ? "PASS " : "FAIL ") + "data/" + lineNumber
                    + (actualError == null ? " принято" : " отклонено: " + actualError));
            checked++;
            if (ok) {
                passed++;
            }
        }
        showResult(result);
        System.out.println("Data: " + passed + "/" + checked + " PASS");
        return passed == checked && checked == 14 && result.rejected() == expectedErrors.size()
                && result.accepted() == checked - expectedErrors.size();
    }

    private static void runInteractive() {
        ClientCsvParser parser = new ClientCsvParser();
        ClientValidator validator = new ClientValidator();
        System.out.println("Введите ИНН;имя;email или exit");
        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.equals("exit")) {
                    break;
                }
                try {
                    ClientDraft draft = parser.parse(line, 1);
                    if (draft == null) {
                        continue;
                    }
                    List<String> errors = validator.validate(draft);
                    if (errors.isEmpty()) {
                        System.out.println("OK " + new Client(draft.inn(), draft.name(), draft.email()));
                    } else {
                        System.out.println("Ошибка: " + String.join(", ", errors));
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        }
    }

    private static void showResult(ImportResult result) {
        System.out.println("accepted=" + result.accepted() + ", rejected=" + result.rejected());
        for (ImportError error : result.errors()) {
            System.out.println(error);
        }
    }
}
