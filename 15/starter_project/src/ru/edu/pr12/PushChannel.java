package ru.edu.pr12;

public class PushChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        String token = r.recipient();
        return token != null && !token.isBlank() && token.length() == 10;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "push");
    }
}
