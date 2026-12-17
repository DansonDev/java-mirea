package ru.edu.pr13;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class BatchProcessor {
    private static final int MAX_RETRIES = 1;
    private final DocumentProcessor processor;
    private final boolean clampPool;
    private ExecutorService lastExecutor;

    public BatchProcessor(DocumentProcessor p) {
        this(p, false);
    }

    BatchProcessor(DocumentProcessor p, boolean clampPool) {
        processor = p;
        this.clampPool = clampPool;
    }

    ExecutorService lastExecutor() {
        return lastExecutor;
    }

    public BatchResult processAll(List<Document> docs, int poolSize) {
        if (clampPool) {
            poolSize = Math.max(1, Math.min(poolSize, 8));
        }
        if (poolSize < 1 || poolSize > 8) {
            throw new IllegalArgumentException("Размер пула должен быть от 1 до 8");
        }
        BatchResult result = new BatchResult();
        List<Future<ProcessingResult>> futures = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        lastExecutor = executor;
        try {
            for (Document doc : docs) {
                Callable<ProcessingResult> task = () -> processor.process(doc);
                futures.add(executor.submit(task));
            }
            for (int i = 0; i < futures.size(); i++) {
                Document doc = docs.get(i);
                Future<ProcessingResult> future = futures.get(i);
                for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
                    try {
                        ProcessingResult value = future.get();
                        result.registerSuccess(value);
                        break;
                    } catch (ExecutionException e) {
                        if (attempt < MAX_RETRIES) {
                            future = executor.submit(() -> processor.process(doc));
                            result.registerRetry();
                        } else {
                            String id = doc == null ? null : doc.id();
                            if (id == null || id.isBlank()) {
                                id = "Документ №" + (i + 1);
                            }
                            result.registerError(id, e.getCause().toString());
                        }
                    }
                }
            }
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Обработка прервана", e);
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
