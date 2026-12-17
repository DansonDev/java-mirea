package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ClientValidator {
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
        if (email == null || email.indexOf('@') <= 0 || email.endsWith("@")
                || email.indexOf('@') != email.lastIndexOf('@')
                || email.chars().anyMatch(Character::isWhitespace)) {
            errors.add(emailError(email));
        }
        if (draft.source() == null || draft.source().isBlank()) {
            errors.add("источник обязателен");
        } else {
            try {
                ClientSource.valueOf(draft.source());
            } catch (IllegalArgumentException e) {
                errors.add("неизвестный источник");
            }
        }
        return errors;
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
