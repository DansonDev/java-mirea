package ru.edu.pr10;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private static final LocalDateTime NOW = DAY.atTime(9, 0);
    private static int passed;

    public static void main(String[] args) {
        String mode = args.length == 0 ? "--check" : args[0];
        switch (mode) {
            case "--interactive" -> interactive();
            case "--csv" -> {
                if (!readCsv(args.length > 1 ? args[1] : "data/sample.csv", false)) {
                    System.exit(1);
                }
            }
            case "--base" -> {
                if (!readCsv("data/base.csv", true)) {
                    System.exit(1);
                }
            }
            case "--variant", "--check" -> {
                if (mode.equals("--check")) {
                    baseChecks();
                    extraChecks();
                }
                variantChecks();
                System.out.println("Итого PASS: " + passed);
            }
            default -> System.out.println("--check | --variant | --base | --csv [файл] | --interactive");
        }
    }

    private static void check(String name, boolean ok) {
        if (!ok) {
            throw new AssertionError("FAIL " + name);
        }
        passed++;
        System.out.println("PASS " + name);
    }

    private static void rejected(String name, String rule, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            check(name + " IllegalArgumentException " + e.getMessage(), e.getMessage().startsWith(rule + ":"));
            return;
        }
        throw new AssertionError("FAIL " + name + " ожидался отказ " + rule);
    }

    private static void baseChecks() {
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo, 0);
        LocalDateTime ten = DAY.atTime(10, 0);
        LocalDateTime eleven = DAY.atTime(11, 0);
        LocalDateTime noon = DAY.atTime(12, 0);
        LocalDateTime from = DAY.atTime(10, 30);
        LocalDateTime to = DAY.atTime(11, 30);
        Booking b = new Booking("B-01", "R1", ten, eleven);
        check("01 duration = " + b.duration().toMinutes() + " мин", b.duration().toMinutes() == 60);
        check("02 " + b.id() + " " + b.roomId() + " " + b.start() + " " + b.end(),
                b.id().equals("B-01") && b.roomId().equals("R1") && b.start().equals(ten) && b.end().equals(eleven));
        check("03 13:00–14:30 overlaps = false", !service.overlaps(b, DAY.atTime(13, 0), DAY.atTime(14, 30)));
        check("04 10:30–11:30 overlaps = true", service.overlaps(b, from, to));
        check("05 11:00–12:00 overlaps = false", !service.overlaps(b, eleven, noon));
        check("06 вложение = true", service.overlaps(b, ten.plusMinutes(5), ten.plusMinutes(45)));
        check("07 пустая R1 свободна = true", service.isAvailable("R1", ten, eleven));
        repo.save(b);
        check("08 10:30–11:30 свободна = false", !service.isAvailable("R1", from, to));
        int before = repo.findByRoom("R1").size();
        boolean free = service.isAvailable("R1", noon, DAY.atTime(13, 0));
        int after = repo.findByRoom("R1").size();
        check("09 12:00–13:00 свободна = " + free + ", записей " + before + " -> " + after, free && before == after);

        repo = new BookingRepository();
        BookingService base = new BookingService(repo, 0);
        Booking first = base.book("B-01", "R1", ten, eleven, NOW);
        List<Booking> saved = repo.findByRoom("R1");
        check("10 book " + first.id() + ", записей 0 -> " + saved.size(), saved.size() == 1 && saved.get(0) == first);
        LocalDateTime t = DAY.atTime(13, 0);
        LocalDateTime four = DAY.atTime(14, 0);
        rejected("11 14:00–14:00", "R1", () -> base.book("X", "R1", four, four, NOW));
        rejected("12 14 мин", "R2", () -> base.book("X", "R1", t, t.plusMinutes(14), NOW));
        rejected("13 9 ч", "R2", () -> base.book("X", "R1", t, t.plusHours(9), NOW));
        LocalDateTime three = DAY.atTime(15, 0);
        check("14 15 мин OK", base.book("C", "R1", three, three.plusMinutes(15), NOW) != null);
        Booking night = base.book("D", "R1", DAY.atTime(16, 0), DAY.plusDays(1).atStartOfDay(), NOW);
        check("15 16:00–00:00 = " + night.duration().toMinutes() + " мин", night.duration().toMinutes() == 480);
        LocalDateTime past = LocalDateTime.parse("2020-01-01T10:00");
        rejected("16 2020 год", "R5", () -> base.book("X", "R1", past, past.plusHours(1), ten));
        Booking next = base.book("B-02", "R1", eleven, noon, NOW);
        int size = repo.findByRoom("R1").size();
        rejected("17 10:30–11:30", "R3", () -> base.book("X", "R1", from, to, NOW));
        check("18 касание OK, после отказа размер прежний", next != null && repo.findByRoom("R1").size() == size);
    }

    private static void extraChecks() {
        BookingService base = new BookingService(new BookingRepository(), 0);
        LocalDateTime t = DAY.atTime(13, 0);
        rejected("14:00–13:00", "R1", () -> base.book("X", "R1", t.plusHours(1), t, NOW));
        rejected("13:00–22:01", "R2", () -> base.book("X", "R1", t, t.plusMinutes(541), NOW));
        Booking half = base.book("E", "R2", NOW, NOW.plusMinutes(30), NOW);
        check("R2 09:00–09:30 = 30 мин, start = now", half.duration().toMinutes() == 30);
        LocalDateTime start = DAY.atTime(10, 0);
        LocalDateTime shifted = start.plusMinutes(15);
        check("start = " + start.toLocalTime() + ", новое время = " + shifted.toLocalTime(),
                start.equals(DAY.atTime(10, 0)) && shifted.equals(DAY.atTime(10, 15)));
    }

    private static void variantChecks() {
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        LocalDateTime eleven = DAY.atTime(11, 0);
        LocalDateTime noon = DAY.atTime(12, 0);
        LocalDateTime one = DAY.atTime(13, 0);
        service.book("A", "R1", eleven, noon, NOW);
        rejected("А1 касание в 12:00", "R3", () -> service.book("X", "R1", noon, one, NOW));
        rejected("А2 12:15–13:00", "R3", () -> service.book("X", "R1", noon.plusMinutes(15), one, NOW));
        check("А3 12:20–13:00 OK", service.book("B", "R1", noon.plusMinutes(20), one, NOW) != null);
        rejected("А4 до встречи 19 мин", "R3", () -> service.book("X", "R1", NOW, eleven.minusMinutes(19), NOW));
        check("А5 до встречи 20 мин OK", service.book("C", "R1", NOW, eleven.minusMinutes(20), NOW) != null);
        check("А6 доступность и размер", !service.isAvailable("R1", one.plusMinutes(19), one.plusHours(1))
                && service.isAvailable("R1", one.plusMinutes(20), one.plusHours(1))
                && repo.findByRoom("R1").size() == 3);

        check("Б1 пустая комната = 0.0", service.addUtilization("R2", DAY) == 0.0);
        service.book("D", "R2", eleven, noon, NOW);
        service.book("E", "R1", DAY.atTime(23, 0), DAY.plusDays(1).atTime(1, 0), NOW);
        double load = service.addUtilization("R1", DAY);
        check("Б2 320 мин / 1440 = " + load, load == 320.0 / 1440);
        check("Б3 следующий день = 0.0", service.addUtilization("R1", DAY.plusDays(1)) == 0.0);
        for (int i = 0; i < 4; i++) {
            repo.save(new Booking("Z" + i, "R3", NOW, NOW.plusHours(8)));
        }
        check("Б4 32 часа, предел 1.0", service.addUtilization("R3", DAY) == 1.0);
    }

    private static void interactive() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Введите путь к CSV-файлу или exit для выхода");
            if (!scanner.hasNextLine()) {
                return;
            }
            String path = scanner.nextLine().trim();
            if (path.equals("exit")) {
                return;
            }
            readCsv(path, false);
        }
    }

    private static boolean readCsv(String path, boolean base) {
        try {
            List<String> lines = Files.readAllLines(Path.of(path));
            if (lines.isEmpty()) {
                throw new IllegalArgumentException("Пустой файл");
            }
            String header = lines.get(0).replace("\uFEFF", "").trim();
            boolean expected = header.equals("room;start;end;expected");
            if (!expected && !header.equals("room;start;end")) {
                throw new IllegalArgumentException("Неверный заголовок CSV");
            }
            BookingRepository repo = new BookingRepository();
            BookingService service = base ? new BookingService(repo, 0) : new BookingService(repo);
            int ok = 0;
            int fail = 0;
            int errors = 0;
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).split("#", 2)[0].trim();
                if (lines.get(i).trim().startsWith("#")) {
                    continue;
                }
                String[] fields = line.split(";", -1);
                String input = expected && fields.length == 4 ? line.substring(0, line.lastIndexOf(";")) : line;
                System.out.print("Строка " + (i + 1) + " " + input + "  ");
                if (fields.length != (expected ? 4 : 3) || fields[0].isBlank()
                        || fields[1].isBlank() || fields[2].isBlank()
                        || expected && !List.of("OK", "FAIL").contains(fields[3].trim())) {
                    System.out.println("FAIL формат CSV");
                    fail++;
                    errors++;
                    continue;
                }
                String result;
                try {
                    LocalDateTime start = LocalDateTime.parse(fields[1].trim());
                    LocalDateTime end = LocalDateTime.parse(fields[2].trim());
                    Booking b = service.book("B-%02d".formatted(i), fields[0].trim(), start, end, NOW);
                    System.out.println("OK " + b.id() + " " + b.duration().toMinutes() + " мин");
                    result = "OK";
                    ok++;
                } catch (DateTimeParseException e) {
                    System.out.println("FAIL неверная дата или время");
                    result = "FAIL";
                    fail++;
                } catch (IllegalArgumentException e) {
                    System.out.println("FAIL " + e.getMessage());
                    result = "FAIL";
                    fail++;
                }
                if (expected && !result.equals(fields[3].trim())) {
                    System.out.println("Не совпало с expected в строке " + (i + 1));
                    errors++;
                }
            }
            System.out.println("OK: " + ok + ", FAIL: " + fail + ", ошибок формата или сверки: " + errors);
            return errors == 0;
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Ошибка чтения CSV: " + e.getMessage());
            return false;
        }
    }
}
