package ru.edu.pr13;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class SelfCheck {
    private static final Document D1 = new Document("D1", 120, "PDF");
    private static final Document D2 = new Document("D2", 400, "DOCX");
    private static final Document D3 = new Document("D3", 50, "TXT");
    private static final Document D4 = new Document("D4", 800, "PDF");
    private static final Document BAD = new Document("D2", -1, "DOCX");
    private static final Document UNKNOWN = new Document("D5", 30, "UNKNOWN");
    private static final DocumentProcessor PROCESSOR = new DocumentProcessor();
    private static final BatchProcessor BATCH = new BatchProcessor(PROCESSOR);

    private static int passed;

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            for (int i = 1; i <= 18; i++) {
                test(i);
            }
            variant();
            System.out.println("Итого " + passed + " PASS, 0 FAIL");
            compareTime();
        } else if (args[0].equals("--variant")) {
            variant();
        } else if (args[0].equals("--csv")) {
            String path = args.length > 1 ? args[1] : "data/sample.csv";
            try {
                readCsv(Path.of(path));
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("Ошибка CSV: " + e.getMessage());
                System.exit(1);
            }
        } else if (args[0].equals("--interactive")) {
            interactive();
        } else if (args[0].equals("--demo")) {
            demo(Integer.parseInt(args[1]));
        }
    }

    private static void check(boolean ok, String name) {
        if (!ok) {
            throw new AssertionError("FAIL " + name);
        }
        passed++;
        System.out.println("PASS " + name);
    }

    private static void test(int number) throws Exception {
        BatchResult r = new BatchResult();
        switch (number) {
            case 1 -> check(D1.id().equals("D1") && D1.sizeKb() == 120 && D1.type().equals("PDF"),
                    "01 Document D1, 120, PDF");
            case 2 -> check(PROCESSOR.process(D1).equals(new ProcessingResult("D1", 66987)),
                    "02 checksum D1 = 66987");
            case 3 -> invalid(BAD);
            case 4 -> {
                r.registerSuccess();
                r.registerSuccess();
                r.registerSuccess();
                check(r.successCount() == 3, "04 Три успеха");
            }
            case 5 -> {
                r.registerError("D2", "Размер");
                r.registerError("D4", "Тип");
                check(r.errors().equals(Map.of("D2", "Размер", "D4", "Тип")), "05 Ошибок " + r.errors().size() + " " + r.errors());
            }
            case 6 -> {
                Thread[] threads = new Thread[4];
                ThreadFactory factory = Executors.defaultThreadFactory();
                for (int i = 0; i < threads.length; i++) {
                    threads[i] = factory.newThread(r::registerSuccess);
                    threads[i].start();
                }
                for (Thread thread : threads) {
                    thread.join();
                }
                check(r.successCount() == 4, "06 Четыре потока, итог 4");
            }
            case 7, 8 -> {
                int requested = number == 7 ? 0 : 20;
                int expected = number == 7 ? 1 : 8;
                BatchProcessor table = new BatchProcessor(PROCESSOR, true);
                r = table.processAll(List.of(D1), requested);
                ThreadPoolExecutor pool = (ThreadPoolExecutor) table.lastExecutor();
                check(r.successCount() == 1 && pool.getCorePoolSize() == expected,
                        "0" + number + " §5.5 Пул " + requested + " -> " + expected);
            }
            case 9 -> {
                r = BATCH.processAll(List.of(), 2);
                check(r.successCount() == 0 && r.errors().isEmpty(), "09 Пустая партия, 0 ошибок");
            }
            case 10 -> check(BATCH.processAll(List.of(D1), 1).successCount() == 1, "10 Один документ");
            case 11 -> {
                r = BATCH.processAll(List.of(D1, D2, D3, D4), 2);
                check(r.successCount() == 4 && r.checksums().size() == 4, "11 Четыре документа, пул 2");
            }
            case 12 -> {
                r = BATCH.processAll(List.of(D1, BAD, D3, D4), 2);
                check(r.successCount() == 3 && r.errors().keySet().equals(Set.of("D2")),
                        "12 Три успеха, ошибка D2");
            }
            case 13 -> {
                BATCH.processAll(List.of(D1), 2);
                check(BATCH.lastExecutor().isShutdown() && BATCH.lastExecutor().isTerminated(),
                        "13 Пул закрыт и завершён");
            }
            case 14 -> {
                r = BATCH.processAll(List.of(new Document(null, 10, "PDF")), 1);
                check(r.errors().size() == 1 && r.successCount() == 0, "14 Ошибка при id = null");
            }
            case 15 -> check(BATCH.processAll(hundred(), 8).successCount() == 100, "15 Сто успехов, пул 8");
            case 16 -> check(BATCH.processAll(List.of(D1), 4).successCount() == 1, "16 PDF принят");
            case 17 -> {
                DocumentProcessor table = new DocumentProcessor(false);
                check(table.process(UNKNOWN).documentId().equals("D5"), "17 §5.5 Тип не ограничен");
            }
            case 18 -> {
                BatchResult first = BATCH.processAll(List.of(D1, BAD), 2);
                ExecutorService previous = BATCH.lastExecutor();
                BatchResult second = BATCH.processAll(List.of(D3, D4), 2);
                check(first != second && first.successCount() == 1 && first.errors().size() == 1
                        && second.successCount() == 2 && second.errors().isEmpty()
                        && previous != BATCH.lastExecutor(), "18 Две независимые партии");
            }
        }
    }

    private static void invalid(Document doc) {
        try {
            PROCESSOR.process(doc);
            throw new AssertionError("FAIL Принят " + doc);
        } catch (IllegalArgumentException e) {
            check(!e.getMessage().isBlank(), "03 id=[" + doc.id() + "] " + e.getMessage());
        }
    }

    private static void variant() {
        BatchResult clean = BATCH.processAll(List.of(D1), 2);
        check(clean.successCount() == 1 && clean.errors().isEmpty() && clean.addRetryCount(clean) == 0,
                "A1 Успех сразу, повторов 0");

        AtomicInteger calls = new AtomicInteger();
        DocumentProcessor unstable = new DocumentProcessor() {
            @Override
            public ProcessingResult process(Document doc) {
                if (calls.incrementAndGet() == 1) {
                    throw new IllegalStateException("Временный сбой");
                }
                return super.process(doc);
            }
        };
        BatchResult recovered = new BatchProcessor(unstable).processAll(List.of(D1), 2);
        check(calls.get() == 2 && recovered.successCount() == 1 && recovered.errors().isEmpty()
                && recovered.addRetryCount(recovered) == 1, "A2 Успех со второй попытки");

        BatchResult failed = BATCH.processAll(List.of(BAD, D3), 2);
        check(failed.successCount() == 1 && failed.errors().size() == 1
                && failed.errors().get("D2").contains("Отрицательный"), "A3 Ошибка D2, успех D3");
        check(failed.addRetryCount(clean) == 0, "Б1 Без ошибок, повторов 0");
        check(clean.addRetryCount(failed) == 1, "Б2 Одна ошибка, повторов 1");
        BatchResult two = BATCH.processAll(List.of(BAD, UNKNOWN), 2);
        check(two.addRetryCount(two) == 2 && two.errors().size() == 2, "Б3 Две ошибки, повторов 2");
    }

    private static List<Document> hundred() {
        List<Document> docs = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            docs.add(new Document("D" + i, i, "TXT"));
        }
        return docs;
    }

    private static void compareTime() {
        List<Document> docs = hundred();
        DocumentProcessor slow = new DocumentProcessor() {
            @Override
            public ProcessingResult process(Document doc) {
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(e);
                }
                return super.process(doc);
            }
        };
        BatchResult sequential = new BatchResult();
        long start = System.nanoTime();
        for (Document doc : docs) {
            sequential.registerSuccess(slow.process(doc));
        }
        long middle = System.nanoTime();
        BatchResult parallel = new BatchProcessor(slow).processAll(docs, 4);
        long end = System.nanoTime();
        if (!sequential.checksums().equals(parallel.checksums())) {
            throw new AssertionError("Суммы не совпали");
        }
        System.out.printf("100 документов, пауза 5 мс. Цикл %d мс, пул 4 %d мс%n",
                (middle - start) / 1000000, (end - middle) / 1000000);
    }

    private static void demo(int number) throws Exception {
        switch (number) {
            case 1 -> System.out.println(D1.id() + " " + D1.sizeKb() + " " + D1.type());
            case 2 -> System.out.println(PROCESSOR.process(D1));
            case 3 -> {
                invalid(new Document("", 20, "TXT"));
                invalid(BAD);
                invalid(UNKNOWN);
            }
            case 4, 5 -> tasks();
            case 6 -> limit();
            case 7, 20 -> {
                BatchResult r = new BatchResult();
                r.registerSuccess(PROCESSOR.process(D1));
                r.registerSuccess(PROCESSOR.process(D2));
                r.registerSuccess(PROCESSOR.process(D3));
                if (number == 20) {
                    r.registerRetry();
                    r.registerError("D4", "Размер");
                    r.registerRetry();
                    r.registerError("D5", "Тип");
                }
                show(r);
            }
            case 8 -> test(5);
            case 9 -> test(6);
            case 10 -> show(BATCH.processAll(List.of(), 2));
            case 11, 13 -> show(BATCH.processAll(List.of(D1, D2, D3, D4), 2));
            case 12 -> show(BATCH.processAll(List.of(D1, BAD, D3, D4), 2));
            case 14 -> {
                BatchProcessor batch = new BatchProcessor(PROCESSOR);
                for (int size : List.of(0, 9)) {
                    try {
                        batch.processAll(List.of(D1), size);
                        throw new AssertionError("Принят пул " + size);
                    } catch (IllegalArgumentException e) {
                        check(batch.lastExecutor() == null, size + " " + e);
                    }
                }
                show(batch.processAll(List.of(D1), 1));
            }
            case 15 -> show(BATCH.processAll(List.of(D1, BAD, D3, D4, new Document("D5", 30, "TXT")), 2));
            case 16 -> shutdown();
            case 17 -> interrupt();
            case 18 -> {
                show(BATCH.processAll(List.of(D1, BAD), 2));
                show(BATCH.processAll(List.of(D3, D4), 2));
            }
            case 19 -> {
                show(BATCH.processAll(List.of(D1, BAD), 2));
                variant();
            }
            default -> System.out.println("Введите номер от 1 до 20");
        }
    }

    private static void tasks() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Runnable message = () -> System.out.println("Runnable выполнен");
            Callable<ProcessingResult> task = () -> PROCESSOR.process(D1);
            pool.submit(message).get();
            Future<ProcessingResult> future = pool.submit(task);
            System.out.println(future.get());
        } finally {
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static void limit() throws Exception {
        AtomicInteger active = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<ProcessingResult>> futures = new ArrayList<>();
        try {
            for (Document doc : List.of(D1, D2, D3, D4)) {
                futures.add(pool.submit(() -> {
                    int current = active.incrementAndGet();
                    peak.accumulateAndGet(current, Math::max);
                    try {
                        Thread.sleep(30);
                        return PROCESSOR.process(doc);
                    } finally {
                        active.decrementAndGet();
                    }
                }));
            }
            for (Future<ProcessingResult> future : futures) {
                System.out.println(future.get());
            }
            check(peak.get() <= 2 && active.get() == 0, "Выполнено 4, максимум " + peak.get());
        } finally {
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static void shutdown() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        AtomicInteger done = new AtomicInteger();
        try {
            for (int i = 0; i < 4; i++) {
                pool.submit(() -> {
                    Thread.sleep(50);
                    return done.incrementAndGet();
                });
            }
            pool.shutdown();
            System.out.println("isShutdown = " + pool.isShutdown() + ", isTerminated = " + pool.isTerminated());
            try {
                pool.submit(() -> PROCESSOR.process(D1));
                throw new AssertionError("Задача принята");
            } catch (RejectedExecutionException e) {
                System.out.println("Новая задача отклонена");
            }
            boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
            check(finished && done.get() == 4, "Завершено 4, isTerminated = " + pool.isTerminated());
        } finally {
            if (!pool.isTerminated()) {
                pool.shutdownNow();
            }
        }
    }

    private static void interrupt() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        CountDownLatch started = new CountDownLatch(1);
        try {
            Future<Boolean> task = pool.submit(() -> {
                started.countDown();
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                return Thread.currentThread().isInterrupted();
            });
            started.await();
            pool.shutdownNow();
            check(task.get(5, TimeUnit.SECONDS), "Задача заметила прерывание");
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static void show(BatchResult r) {
        System.out.println("Успехов " + r.successCount() + ", ошибок " + r.errors().size()
                + ", повторов " + r.addRetryCount(r));
        System.out.println("Суммы " + new TreeMap<>(r.checksums()));
        System.out.println("Ошибки " + new TreeMap<>(r.errors()));
    }

    private static void addLine(String line, List<Document> docs, Set<String> ids) {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Ожидается id;sizeKb;type");
        }
        int size;
        try {
            size = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Размер должен быть целым числом");
        }
        if (!ids.add(parts[0])) {
            throw new IllegalArgumentException("Повтор id " + parts[0]);
        }
        docs.add(new Document(parts[0], size, parts[2]));
    }

    private static void readCsv(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty() || !lines.get(0).equals("id;sizeKb;type")) {
            throw new IllegalArgumentException("Нужен заголовок id;sizeKb;type");
        }
        List<Document> docs = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (int i = 1; i < lines.size(); i++) {
            if (!lines.get(i).startsWith("#")) {
                try {
                    addLine(lines.get(i), docs, ids);
                } catch (IllegalArgumentException e) {
                    System.out.println("Строка " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
        show(BATCH.processAll(docs, 4));
    }

    private static void interactive() throws Exception {
        Scanner input = new Scanner(System.in);
        List<Document> docs = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        System.out.println("id;sizeKb;type | run 2 | clear | demo 1..20 | time | exit");
        while (input.hasNextLine()) {
            String line = input.nextLine();
            try {
                if (line.equals("exit")) {
                    return;
                } else if (line.equals("clear")) {
                    docs.clear();
                    ids.clear();
                    System.out.println("Список очищен");
                } else if (line.startsWith("run ")) {
                    show(BATCH.processAll(docs, Integer.parseInt(line.substring(4))));
                } else if (line.startsWith("demo ")) {
                    demo(Integer.parseInt(line.substring(5)));
                } else if (line.equals("time")) {
                    compareTime();
                } else {
                    addLine(line, docs, ids);
                    System.out.println("В списке " + docs.size());
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }
}
