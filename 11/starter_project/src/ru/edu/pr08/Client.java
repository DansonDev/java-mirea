package ru.edu.pr08;

public record Client(String inn, String name, String email, ClientSource source) {
    public Client {
        if (source == null) throw new IllegalArgumentException("источник обязателен");
    }
}
