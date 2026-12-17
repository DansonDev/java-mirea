package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        String phone = r.recipient();
        if (phone == null || !phone.startsWith("+") || phone.length() < 11) {
            return false;
        }
        for (int i = 1; i < phone.length(); i++) {
            char digit = phone.charAt(i);
            if (digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "sms");
    }
}
