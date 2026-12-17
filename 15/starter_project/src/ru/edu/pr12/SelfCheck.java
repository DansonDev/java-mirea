package ru.edu.pr12;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SelfCheck {
    private static final ChannelFactory FACTORY = new ChannelFactory();
    private static final NotificationService SERVICE = new NotificationService(FACTORY);
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                runBase();
                runExtra();
                runVariant();
                summary();
                runCsv("data/sample.csv");
            } else if (args[0].equals("--variant")) {
                runVariant();
                summary();
            } else if (args[0].equals("--csv")) {
                runCsv(args.length > 1 ? args[1] : "data/sample.csv");
            } else if (args[0].equals("--interactive")) {
                runInteractive();
            } else {
                System.out.println("Режимы: --interactive, --csv [файл], --variant");
                System.exit(1);
            }
        } catch (IOException e) {
            System.out.println("FAIL CSV: " + e.getMessage());
            System.exit(1);
        }
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, Object actual, Object expected) {
        if (expected.equals(actual)) {
            passed++;
            System.out.println("PASS " + name + " -> " + actual);
        } else {
            failed++;
            System.out.println("FAIL " + name + " -> " + actual + ", ожидалось " + expected);
        }
    }

    private static void summary() {
        System.out.println("SelfCheck: PASS " + passed + ", FAIL " + failed);
    }

    private static NotificationRequest request(ChannelType type, String recipient) {
        return new NotificationRequest(type, recipient, "hello");
    }

    private static void runBase() {
        NotificationRequest mail = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hello");
        NotificationRequest phone = request(ChannelType.SMS, "+79990000000");
        NotificationRequest badPhone = request(ChannelType.SMS, "89990000000");
        NotificationRequest user = request(ChannelType.INTERNAL, "u-100");
        NotificationRequest empty = request(ChannelType.INTERNAL, "");
        NotificationChannel email = new EmailChannel();
        NotificationChannel sms = new SmsChannel();
        NotificationChannel internal = new InternalChannel();

        String fields = mail.type() + " " + mail.recipient() + " " + mail.message();
        check("01 request", fields, "EMAIL user@example.com hello");
        check("02 user@example.com", email.supports(mail), true);
        check("03 user", email.supports(request(ChannelType.EMAIL, "user")), false);
        check("04 EMAIL send", email.send(mail), new NotificationResult(true, "email"));
        check("05 +79990000000", sms.supports(phone), true);
        check("06 89990000000", sms.supports(badPhone), false);
        check("07 SMS send", sms.send(phone), new NotificationResult(true, "sms"));
        check("08 u-100", internal.supports(user), true);
        check("09 empty id", internal.supports(empty), false);
        check("10 EMAIL", FACTORY.get(ChannelType.EMAIL).getClass(), EmailChannel.class);
        check("11 SMS", FACTORY.get(ChannelType.SMS).getClass(), SmsChannel.class);
        check("12 INTERNAL", FACTORY.get(ChannelType.INTERNAL).getClass(), InternalChannel.class);
        check("13 notify EMAIL", SERVICE.notify(mail), new NotificationResult(true, "email"));
        check("14 notify SMS", SERVICE.notify(badPhone), new NotificationResult(false, "invalid recipient"));
        check("15 empty id", SERVICE.notify(empty).success(), false);
        check("16 null type", SERVICE.notify(request(null, "user")), new NotificationResult(false, "invalid type"));
        NotificationRequest blank = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "");
        check("17 empty message", SERVICE.notify(blank), new NotificationResult(false, "invalid message"));
        checkFakeFactory(mail);
    }

    private static void checkFakeFactory(NotificationRequest mail) {
        Map<ChannelType, NotificationChannel> channels = Map.of(ChannelType.EMAIL, new InternalChannel());
        ChannelFactory fake = new ChannelFactory() {
            @Override
            public NotificationChannel get(ChannelType t) {
                return channels.get(t);
            }
        };
        NotificationService service = new NotificationService(fake);
        check("18 fake EMAIL", service.notify(mail), new NotificationResult(true, "internal"));
    }

    private static void runExtra() {
        NotificationChannel sms = new SmsChannel();
        check("SMS 10", sms.supports(request(ChannelType.SMS, "+799900000")), false);
        check("SMS 11", sms.supports(request(ChannelType.SMS, "+7999000000")), true);
        check("SMS 12", sms.supports(request(ChannelType.SMS, "+79990000000")), true);
        check("SMS letter", sms.supports(request(ChannelType.SMS, "+79990x00000")), false);
        NotificationRequest user = request(ChannelType.INTERNAL, "u-100");
        NotificationChannel channel = FACTORY.get(user.type());
        check("R5 get", channel.getClass(), InternalChannel.class);
        check("R5 supports", channel.supports(user), true);
        check("R5 send", channel.send(user), new NotificationResult(true, "internal"));

        NotificationResult ok = new NotificationResult(true, "email");
        NotificationResult error = new NotificationResult(false, "invalid recipient");
        check("result 1", ok.success() + " " + ok.details(), "true email");
        check("result 2", error.success() + " " + error.details(), "false invalid recipient");
        check("R4 get", FACTORY.get(ChannelType.PUSH).getClass(), PushChannel.class);
        check("PUSH 9", SERVICE.notify(request(ChannelType.PUSH, "123456789")).success(), false);
        check("PUSH 10", SERVICE.notify(request(ChannelType.PUSH, "1234567890")), new NotificationResult(true, "push"));
        check("PUSH 11", SERVICE.notify(request(ChannelType.PUSH, "12345678901")).success(), false);
        check("CSV spaces", process("EMAIL; user@example.com ;hello").success(), false);
        check("CSV empty message", process("EMAIL;user@example.com;").details(), "invalid message");
        check("CSV type", process("FAX;user;hello").details(), "invalid type");
    }

    private int discordCount;

    public int addDiscordCount(NotificationResult r) {
        if (r.success() && "discord".equals(r.details())) {
            discordCount++;
        }
        return discordCount;
    }

    private static void runVariant() {
        NotificationChannel channel = FACTORY.get(ChannelType.DISCORD);
        NotificationRequest first = request(ChannelType.DISCORD, "https://discord.com/api/webhooks/demo");
        NotificationRequest other = request(ChannelType.DISCORD, "https://example.com/api/webhooks/demo");
        NotificationResult sent = SERVICE.notify(first);
        NotificationResult rejected = SERVICE.notify(other);
        check("A factory", channel.getClass(), DiscordChannel.class);
        check("A Discord URL", sent, new NotificationResult(true, "discord"));
        check("A other HTTPS", rejected, new NotificationResult(false, "invalid recipient"));
        check("A empty URL", channel.supports(request(ChannelType.DISCORD, "")), false);

        SelfCheck batch = new SelfCheck();
        batch.addDiscordCount(SERVICE.notify(request(ChannelType.EMAIL, "user@other.ru")));
        batch.addDiscordCount(SERVICE.notify(request(ChannelType.SMS, "+79990000000")));
        NotificationResult internal = SERVICE.notify(request(ChannelType.INTERNAL, "u-100"));
        check("B base", batch.addDiscordCount(internal), 0);
        check("B first", batch.addDiscordCount(sent), 1);
        check("B rejected", batch.addDiscordCount(rejected), 1);
        NotificationRequest second = request(ChannelType.DISCORD, "https://discord.com/api/webhooks/test");
        check("B second", batch.addDiscordCount(SERVICE.notify(second)), 2);
    }

    private static NotificationResult process(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 3) {
            return new NotificationResult(false, "invalid format");
        }
        for (String field : fields) {
            if (!field.equals(field.strip())) {
                return new NotificationResult(false, "unexpected spaces");
            }
        }
        ChannelType type;
        try {
            type = ChannelType.valueOf(fields[0]);
        } catch (IllegalArgumentException e) {
            return new NotificationResult(false, "invalid type");
        }
        return SERVICE.notify(new NotificationRequest(type, fields[1], fields[2]));
    }

    private static void runCsv(String file) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(file));
        if (lines.isEmpty() || !lines.get(0).equals("type;recipient;message")) {
            throw new IOException("Неверный заголовок");
        }
        int sent = 0;
        int rejected = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.startsWith("#")) {
                continue;
            }
            NotificationResult result = process(line);
            if (result.success()) {
                sent++;
            } else {
                rejected++;
            }
            String status = result.success() ? "PASS" : "FAIL";
            System.out.println("CSV " + status + " " + (i + 1) + " " + line + " -> " + result.details());
        }
        System.out.println("CSV: отправлено " + sent + ", отклонено " + rejected);
    }

    private static void runInteractive() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите type;recipient;message или exit");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.equals("exit")) {
                break;
            }
            System.out.println(process(line));
        }
    }
}
