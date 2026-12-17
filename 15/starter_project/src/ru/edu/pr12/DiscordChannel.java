package ru.edu.pr12;

public class DiscordChannel implements NotificationChannel {
    private static final String PREFIX = "https://discord.com/api/webhooks/";

    @Override
    public boolean supports(NotificationRequest r) {
        String url = r.recipient();
        return url != null && url.startsWith(PREFIX);
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "discord");
    }
}
