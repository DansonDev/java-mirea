package ru.edu.pr08;

public class ClientCsvParser {
    public ClientDraft parse(String line, int lineNumber) {
        if (line.isBlank() || line.startsWith("#")) {
            return null;
        }
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("ожидается 4 поля");
        }
        for (String field : fields) {
            if (!field.equals(field.strip())) {
                throw new IllegalArgumentException("пробелы по краям поля");
            }
        }
        return new ClientDraft(fields[0], fields[1], fields[2], fields[3]);
    }
}
