package com.example.multithread.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CounterService {

    private int counter = 0;
    private final AtomicInteger atomicCounter = new AtomicInteger(0);

    private int threadCount = 10;
    private int incrementsPerThread = 1000;

    public void setThreadCount(int threadCount) {
        this.threadCount = threadCount;
    }

    public void setIncrementsPerThread(int incrementsPerThread) {
        this.incrementsPerThread = incrementsPerThread;
    }

    public void resetAll() {
        counter = 0;
        atomicCounter.set(0);
    }

    public CounterResult runTest() throws InterruptedException {
        resetAll();

        int expectedTotal = threadCount * incrementsPerThread;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter++;
                    atomicCounter.incrementAndGet();
                }
                latch.countDown();
            });
        }

        latch.await();
        executor.shutdown();

        return new CounterResult(expectedTotal, counter, atomicCounter.get());
    }

    public record CounterResult(int expected, int value, int atomicValue) {
        @Override
        public String toString() {
            return String.format("""
                    Expected value:          %d
                    Unsafe (int++) value:    %d (lost %d updates)
                    AtomicInteger value:     %d
                    """, expected, value, expected - value, atomicValue);
        }
    }
}
