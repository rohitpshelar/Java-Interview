package com.rs;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class FixedThreadPoolExample {
    private static final AtomicLong WORK_COUNTER = new AtomicLong();

    public static void main(String[] args) {
        int durationSeconds = args.length == 0 ? 30 : Integer.parseInt(args[0]);
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero");
        }

        int threadCount = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        long endTime = System.nanoTime() + TimeUnit.SECONDS.toNanos(durationSeconds);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                while (System.nanoTime() < endTime) {
                    // Deliberately consume CPU until the requested duration expires.
                    WORK_COUNTER.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(durationSeconds + 5L, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("CPU stress test finished on " + threadCount + " threads");
    }
}