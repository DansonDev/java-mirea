package ru.edu.pr05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

public class SelfCheck {
    private static final LocalDate START = LocalDate.of(2026, 10, 10);
    private static final LocalDate END = LocalDate.of(2026, 10, 12);
    private static final String VALID_REASON = "1234567890";

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--interactive")) {
            runInteractive();
            return;
        }
        if (args.length > 0 && args[0].equals("--variant")) {
            System.exit(runVariantChecks() ? 0 : 1);
        }
        if (args.length > 0 && args[0].equals("--data")) {
            String path = args.length > 1 ? args[1] : "data/sample.csv";
            System.exit(runDataChecks(path) ? 0 : 1);
        }

        boolean unitPassed = runUnitChecks();
        boolean variantPassed = runVariantChecks();
        boolean dataPassed = runDataChecks("data/sample.csv");
        if (!unitPassed || !variantPassed || !dataPassed) {
            System.exit(1);
        }
    }

    private static boolean runUnitChecks() {
        boolean passed = check("01 Конструктор: корректные данные", "T-01", START, END,
                "STATUS", "OK:status=DRAFT");
        passed &= check("02 Конструктор: id = null", null, START, END,
                "STATUS", "SKIP:id is null or blank");
        passed &= check("03 Конструктор: пустой id", "", START, END,
                "STATUS", "SKIP:id is null or blank");
        passed &= check("04 Конструктор: start = null", "T-04", null, END,
                "STATUS", "SKIP:start must be <= end");
        passed &= check("05 Конструктор: start позже end", "T-05", END, START,
                "STATUS", "SKIP:start must be <= end");
        passed &= check("06 submit из DRAFT", "SUBMIT 2026-10-09", "OK:status=SUBMITTED");
        passed &= check("07 Повторный submit", "SUBMIT 2026-10-09,SUBMIT 2026-10-09", "ERROR:IllegalStateException");
        passed &= check("08 approve из SUBMITTED", "SUBMIT 2026-10-09,APPROVE", "OK:status=APPROVED");
        passed &= check("09 approve из DRAFT", "APPROVE", "ERROR:IllegalStateException");
        passed &= check("10 reject: причина из 10 символов",
                "SUBMIT 2026-10-09,REJECT " + VALID_REASON, "OK:status=REJECTED");
        passed &= check("11 reject: причина из 3 символов",
                "SUBMIT 2026-10-09,REJECT Нет", "ERROR:IllegalArgumentException");
        passed &= check("12 reject из DRAFT", "REJECT " + VALID_REASON, "ERROR:IllegalStateException");
        passed &= check("13 cancel из DRAFT", "CANCEL", "OK:status=CANCELLED");
        passed &= check("14 cancel из COMPLETED", "SUBMIT 2026-10-09,APPROVE,COMPLETE " + END + ",CANCEL",
                "ERROR:IllegalStateException");
        passed &= check("15 complete в дату окончания", "SUBMIT 2026-10-09,APPROVE,COMPLETE " + END,
                "OK:status=COMPLETED");
        passed &= check("16 complete из SUBMITTED", "SUBMIT 2026-10-09,COMPLETE " + END,
                "ERROR:IllegalStateException");
        passed &= check("17 complete за день до окончания",
                "SUBMIT 2026-10-09,APPROVE,COMPLETE " + END.minusDays(1), "ERROR:IllegalStateException");
        passed &= check("18 getRejectionReason после reject",
                "SUBMIT 2026-10-09,REJECT Документы не приложены,REASON", "OK:reason=Документы не приложены");
        return passed;
    }

    private static boolean runVariantChecks() {
        boolean passed = check("19А Суббота", "SUBMIT 2026-10-10", "ERROR:IllegalStateException");
        passed &= check("19А Воскресенье", "SUBMIT 2026-10-11", "ERROR:IllegalStateException");
        passed &= check("19А Пятница", "V-03", START, START, "SUBMIT 2026-10-09", "OK:status=SUBMITTED");
        passed &= check("19Б Понедельник", "WEEKDAY 2026-10-12", "OK:weekday=true");
        passed &= check("19Б Воскресенье", "WEEKDAY 2026-10-11", "OK:weekday=false");
        return passed;
    }

    private static boolean check(String name, String actions, String expected) {
        return check(name, "TEST", START, END, actions, expected);
    }

    private static boolean check(String name, String id, LocalDate start, LocalDate end,
                                 String actions, String expected) {
        BusinessTrip trip;
        try {
            trip = new BusinessTrip(id, start, end);
        } catch (IllegalArgumentException e) {
            return report(name, expected, "SKIP:" + e.getMessage());
        }

        String result = "OK:status=" + trip.getStatus();
        try {
            for (String action : actions.split(",", -1)) {
                result = apply(trip, action);
            }
        } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException e) {
            result = "ERROR:" + e.getClass().getSimpleName();
        }
        return report(name, expected, result);
    }

    private static boolean report(String name, String expected, String actual) {
        boolean passed = expected == null || expected.equals(actual)
                || (expected.equals("ERROR:ISE") && actual.equals("ERROR:IllegalStateException"))
                || (expected.equals("ERROR:IAE") && actual.equals("ERROR:IllegalArgumentException"))
                || (expected.equals("SKIP") && actual.startsWith("SKIP:"));
        if (expected == null) {
            System.out.println(name + ": " + actual);
        } else if (passed) {
            System.out.println("PASS " + name + ": " + actual);
        } else {
            System.out.println("FAIL " + name + ": ожидалось " + expected + ", получено " + actual);
        }
        return passed;
    }

    private static boolean runDataChecks(String path) throws IOException {
        boolean passed = true;
        System.out.println("Data-driven: " + path);
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")
                        || line.equals("id;start;end;action") || line.equals("id;start;end;action;expected")) {
                    continue;
                }
                passed &= checkDataRow("data/" + ++number, line);
            }
        }
        return passed;
    }

    private static boolean checkDataRow(String name, String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 4 && fields.length != 5) {
            System.out.println("FAIL " + name + ": ожидалось 4 или 5 полей");
            return false;
        }
        for (String field : fields) {
            if (!field.equals(field.strip())) {
                System.out.println("FAIL " + name + ": пробелы по краям поля");
                return false;
            }
        }
        String expected = fields.length == 5 ? fields[4] : null;
        try {
            return check(name, fields[0], parseDate(fields[1]), parseDate(fields[2]), fields[3], expected);
        } catch (DateTimeParseException e) {
            return report(name, expected, "ERROR:DateTimeParseException");
        }
    }

    private static LocalDate parseDate(String value) {
        if (value.isEmpty()) {
            return null;
        }
        return LocalDate.parse(value);
    }

    private static String apply(BusinessTrip trip, String command) {
        String[] parts = command.split("\\s+", 2);
        String argument = parts.length == 2 ? parts[1] : null;
        switch (parts[0].toUpperCase(Locale.ROOT)) {
            case "SUBMIT":
                if (argument == null) trip.submit();
                else trip.submit(LocalDate.parse(argument));
                break;
            case "APPROVE":
                trip.approve();
                break;
            case "REJECT":
                trip.reject(argument);
                break;
            case "CANCEL":
                trip.cancel();
                break;
            case "COMPLETE":
                trip.complete(argument == null ? LocalDate.now() : LocalDate.parse(argument));
                break;
            case "STATUS":
                break;
            case "REASON":
                return "OK:reason=" + trip.getRejectionReason();
            case "WEEKDAY":
                return "OK:weekday=" + BusinessTrip.addIsWeekday(parseDate(argument == null ? "" : argument));
            default:
                throw new IllegalArgumentException("Неизвестная команда: " + parts[0]);
        }
        return "OK:status=" + trip.getStatus();
    }

    private static void runInteractive() {
        BusinessTripService service = new BusinessTripService();
        BusinessTrip currentTrip = null;
        System.out.println("create ID YYYY-MM-DD YYYY-MM-DD | submit [YYYY-MM-DD] | approve | reject ПРИЧИНА");
        System.out.println("cancel | complete [YYYY-MM-DD] | status | reason | weekday YYYY-MM-DD | find СТАТУС | exit");
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name())) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().strip();
                if (line.isEmpty() || line.equalsIgnoreCase("exit")) {
                    return;
                }
                String[] parts = line.split("\\s+");
                try {
                    if (parts[0].equalsIgnoreCase("create")) {
                        currentTrip = createTrip(service, parts);
                        System.out.println(currentTrip.getStatus());
                    } else if (parts[0].equalsIgnoreCase("find")) {
                        printTrips(service, parts);
                    } else if (currentTrip == null) {
                        System.out.println("Сначала создайте заявку командой create");
                    } else {
                        System.out.println(apply(currentTrip, line).substring(3));
                        if (parts[0].equalsIgnoreCase("reject")) {
                            System.out.println("reason=" + currentTrip.getRejectionReason());
                        }
                    }
                } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException e) {
                    System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
                }
            }
        }
    }

    private static BusinessTrip createTrip(BusinessTripService service, String[] parts) {
        if (parts.length != 4) {
            throw new IllegalArgumentException("Формат: create ID YYYY-MM-DD YYYY-MM-DD");
        }
        String id = parts[1].equals("\"\"") ? "" : parts[1];
        return service.create(id, LocalDate.parse(parts[2]), LocalDate.parse(parts[3]));
    }

    private static void printTrips(BusinessTripService service, String[] parts) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Формат: find СТАТУС");
        }
        TripStatus status = TripStatus.valueOf(parts[1].toUpperCase(Locale.ROOT));
        for (BusinessTrip trip : service.findByStatus(status)) {
            System.out.println(trip.getId() + " " + trip.getStatus());
        }
    }
}
