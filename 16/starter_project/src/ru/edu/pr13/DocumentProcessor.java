package ru.edu.pr13;

public class DocumentProcessor {
    private final boolean checkType;

    public DocumentProcessor() {
        this(true);
    }

    DocumentProcessor(boolean checkType) {
        this.checkType = checkType;
    }

    public ProcessingResult process(Document d) {
        if (d == null || d.id() == null || d.id().isBlank() || d.id().matches(".*\\s.*")) {
            throw new IllegalArgumentException("Нужен id без пробелов");
        }
        if (d.sizeKb() < 0) {
            throw new IllegalArgumentException("Отрицательный размер");
        }
        if (checkType && !"PDF".equals(d.type()) && !"DOCX".equals(d.type()) && !"TXT".equals(d.type())) {
            throw new IllegalArgumentException("Ожидается PDF, DOCX или TXT");
        }
        long checksum = (long) d.id().hashCode() * 31 + d.sizeKb();
        return new ProcessingResult(d.id(), checksum);
    }
}
