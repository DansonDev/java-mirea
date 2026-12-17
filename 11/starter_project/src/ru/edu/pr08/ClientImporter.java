package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;

public class ClientImporter {
    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();
    private final ClientRepository repository;

    public ClientImporter(ClientRepository repository) {
        this.repository = repository;
    }

    public static Map<ClientSource, Integer> addSourceCount(ImportResult r) {
        Map<ClientSource, Integer> counts = new EnumMap<>(ClientSource.class);
        for (Client client : r.clients()) {
            ClientSource source = client.source();
            counts.put(source, counts.getOrDefault(source, 0) + 1);
        }
        return counts;
    }

    public ImportResult importFile(Path path) throws IOException {
        ImportResult result = new ImportResult();
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            reader.readLine();
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    ClientDraft draft = parser.parse(line, lineNumber);
                    if (draft == null) {
                        continue;
                    }
                    List<String> errors = validator.validate(draft);
                    if (!errors.isEmpty()) {
                        throw new IllegalArgumentException(String.join(", ", errors));
                    }
                    if (repository.findByInn(draft.inn()) != null) {
                        throw new IllegalArgumentException("дубликат ИНН " + draft.inn());
                    }
                    Client client = new Client(draft.inn(), draft.name(), draft.email(),
                            ClientSource.valueOf(draft.source()));
                    repository.save(client);
                    result.addAccepted(client);
                } catch (IllegalArgumentException e) {
                    result.addError(new ImportError(lineNumber, e.getMessage()));
                }
            }
        }
        return result;
    }
}
