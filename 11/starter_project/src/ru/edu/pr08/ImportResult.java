package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ImportResult {
    private final List<Client> clients = new ArrayList<>();
    private final List<ImportError> errors = new ArrayList<>();

    public void addAccepted(Client client) {
        clients.add(client);
    }

    public List<Client> clients() {
        return List.copyOf(clients);
    }

    public void addError(ImportError error) {
        errors.add(error);
    }

    public int accepted() {
        return clients.size();
    }

    public int rejected() {
        return errors.size();
    }

    public List<ImportError> errors() {
        return List.copyOf(errors);
    }
}
