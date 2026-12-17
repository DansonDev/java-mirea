package ru.edu.pr12;

public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory f) {
        factory = f;
    }

    public NotificationResult notify(NotificationRequest r) {
        if (r == null || r.type() == null) {
            return new NotificationResult(false, "invalid type");
        }
        if (r.recipient() == null || r.recipient().isBlank()) {
            return new NotificationResult(false, "invalid recipient");
        }
        if (r.message() == null || r.message().isBlank()) {
            return new NotificationResult(false, "invalid message");
        }
        NotificationChannel c = factory.get(r.type());
        if (!c.supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return c.send(r);
    }
}
