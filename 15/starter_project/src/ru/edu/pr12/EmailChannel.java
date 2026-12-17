package ru.edu.pr12;

import java.util.Set;

public class EmailChannel implements NotificationChannel {
    private static final Set<String> DOMAINS = Set.of("example.com", "test.ru", "edu.org");

    public String addEmailDomain(String email) {
        if (email == null || email.isBlank()) {
            return "";
        }
        int at = email.indexOf('@');
        if (at <= 0 || at != email.lastIndexOf('@') || at == email.length() - 1) {
            return "";
        }
        for (int i = 0; i < email.length(); i++) {
            if (Character.isWhitespace(email.charAt(i))) {
                return "";
            }
        }
        return email.substring(at + 1);
    }

    @Override
    public boolean supports(NotificationRequest r) {
        return DOMAINS.contains(addEmailDomain(r.recipient()));
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "email");
    }
}
