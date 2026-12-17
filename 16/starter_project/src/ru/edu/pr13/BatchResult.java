package ru.edu.pr13;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BatchResult {
    private final AtomicInteger success = new AtomicInteger();
    private final AtomicInteger retries = new AtomicInteger();
    private final ConcurrentMap<String, Long> checksums = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, String> errors = new ConcurrentHashMap<>();

    public void registerSuccess() {
        success.incrementAndGet();
    }

    public void registerSuccess(ProcessingResult result) {
        checksums.put(result.documentId(), result.checksum());
        registerSuccess();
    }

    public void registerError(String id, String msg) {
        errors.put(id, msg);
    }

    public int successCount() {
        return success.get();
    }

    public ConcurrentMap<String, String> errors() {
        return errors;
    }

    public ConcurrentMap<String, Long> checksums() {
        return checksums;
    }

    public void registerRetry() {
        retries.incrementAndGet();
    }

    public int addRetryCount(BatchResult r) {
        return r.retries.get();
    }
}
