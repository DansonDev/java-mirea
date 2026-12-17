package ru.edu.pr12;

public class EmailChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        String email = r.recipient();
        return email != null && !email.isBlank() && email.contains("@");
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "email");
    }
}
