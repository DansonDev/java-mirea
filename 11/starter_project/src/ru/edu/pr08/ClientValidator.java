package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClientValidator {
    private static final List<String> ALLOWED_DOMAINS =
            List.of("gmail.com", "mail.ru", "yandex.ru");

    public List<String> validate(ClientDraft draft) {
        List<String> errors = new ArrayList<>();
        String inn = draft.inn();
        if (inn.length() != 10 && inn.length() != 12) {
            errors.add("ИНН должен содержать 10 или 12 цифр");
        } else if (!inn.matches("[0-9]+")) {
            errors.add("ИНН должен содержать только цифры");
        }
        if (draft.name().isBlank()) {
            errors.add("имя обязательно");
        }

        String email = draft.email();
        String domain = addEmailDomain(email);
        if (domain.isEmpty()) {
            errors.add(emailError(email));
        } else if (!ALLOWED_DOMAINS.contains(domain.toLowerCase(Locale.ROOT))) {
            errors.add("домен email не в белом списке");
        }
        return errors;
    }

    public String addEmailDomain(String email) {
        if (email == null) {
            return "";
        }
        int at = email.indexOf('@');
        if (at <= 0 || at == email.length() - 1 || at != email.lastIndexOf('@')) {
            return "";
        }
        for (int i = 0; i < email.length(); i++) {
            if (Character.isWhitespace(email.charAt(i))) {
                return "";
            }
        }
        return email.substring(at + 1);
    }

    private String emailError(String email) {
        if (email == null || email.indexOf('@') < 0) {
            return "email должен содержать @";
        }
        if (email.indexOf('@') != email.lastIndexOf('@')) {
            return "email должен содержать один @";
        }
        if (email.startsWith("@")) {
            return "email: пустая левая часть";
        }
        if (email.endsWith("@")) {
            return "email: пустая правая часть";
        }
        return "email содержит пробел";
    }
}
