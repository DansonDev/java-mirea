package ru.edu.pr13;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BatchResult {
    private volatile boolean shutdown;
    private final AtomicInteger success = new AtomicInteger();
    private final AtomicInteger shutdownChecks = new AtomicInteger();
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

    public void registerShutdownCheck(boolean closed) {
        shutdown = closed;
        shutdownChecks.incrementAndGet();
    }

    public boolean isShutdown() {
        return shutdown;
    }

    public int addShutdownCheckCount(BatchResult r) {
        return r.shutdownChecks.get();
    }
}
