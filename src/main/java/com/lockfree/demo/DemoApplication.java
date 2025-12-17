package com.lockfree.demo;

import com.lockfree.stack.LockFreeStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demo application showcasing the Lock-Free Stack in action.
 * Demonstrates concurrent push and pop operations from multiple threads
 * with Invoice objects.
 */
public class DemoApplication {
    private static final Logger logger = LoggerFactory.getLogger(DemoApplication.class);
    private static final AppConfiguration config = AppConfiguration.getInstance();
    private static final Random random = new Random();

    public static void main(String[] args) {
        logger.info("=".repeat(70));
        logger.info("Lock-Free Stack Demo - Invoice Processing System");
        logger.info("=".repeat(70));
        
        // Log configuration
        config.logConfiguration();
        logger.info("=".repeat(70));

        // Demo 1: Basic operations
        demonstrateBasicOperations();
        
        // Demo 2: Concurrent operations
        demonstrateConcurrentOperations();
        
        // Demo 3: Performance test
        demonstratePerformance();

        logger.info("=".repeat(70));
        logger.info("Demo completed successfully!");
        logger.info("=".repeat(70));
    }

    /**
     * Demonstrates basic stack operations with a few invoices.
     */
    private static void demonstrateBasicOperations() {
        logger.info("Demo 1: Basic Operations");
        logger.info("-".repeat(70));

        LockFreeStack<Invoice> stack = new LockFreeStack<>();

        // Push some invoices
        Invoice inv1 = new Invoice("INV001", "Acme Corp", 1500.00, LocalDate.now());
        Invoice inv2 = new Invoice("INV002", "TechStart LLC", 2300.50, LocalDate.now());
        Invoice inv3 = new Invoice("INV003", "Global Industries", 3750.75, LocalDate.now());

        logger.info("Pushing invoices onto the stack...");
        stack.push(inv1);
        logger.debug("  Pushed: {}", inv1);
        stack.push(inv2);
        logger.debug("  Pushed: {}", inv2);
        stack.push(inv3);
        logger.debug("  Pushed: {}", inv3);

        logger.info("Stack size: {}", stack.size());
        logger.info("Top invoice (peek): {}", stack.peek());

        logger.info("Popping invoices from the stack (LIFO order)...");
        while (!stack.isEmpty()) {
            Invoice invoice = stack.pop();
            logger.debug("  Popped: {}", invoice);
        }

        logger.info("Stack is now empty: {}", stack.isEmpty());
    }

    /**
     * Demonstrates concurrent push and pop operations from multiple threads.
     */
    private static void demonstrateConcurrentOperations() {
        logger.info("Demo 2: Concurrent Operations");
        logger.info("-".repeat(70));

        LockFreeStack<Invoice> stack = new LockFreeStack<>();
        
        final int producerThreads = config.getProducerThreads();
        final int consumerThreads = config.getConsumerThreads();
        final int invoicesPerProducer = config.getInvoicesPerProducer();
        
        ExecutorService executor = Executors.newFixedThreadPool(producerThreads + consumerThreads);
        CountDownLatch producerLatch = new CountDownLatch(producerThreads);
        CountDownLatch consumerLatch = new CountDownLatch(consumerThreads);
        AtomicInteger invoiceCounter = new AtomicInteger(1);
        AtomicInteger processedCount = new AtomicInteger(0);

        logger.info("Starting {} producer threads and {} consumer threads...", 
                    producerThreads, consumerThreads);

        // Start producer threads
        for (int i = 0; i < producerThreads; i++) {
            final int producerId = i + 1;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < invoicesPerProducer; j++) {
                        int invoiceNum = invoiceCounter.getAndIncrement();
                        Invoice invoice = generateRandomInvoice(invoiceNum);
                        stack.push(invoice);
                        logger.debug("[Producer-{}] Generated and pushed: {}", 
                                    producerId, invoice.getId());
                        Thread.sleep(random.nextInt(config.getProducerMaxDelay())); // Simulate work
                    }
                    logger.info("Producer-{} completed: {} invoices generated", 
                               producerId, invoicesPerProducer);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warn("Producer-{} was interrupted", producerId);
                } finally {
                    producerLatch.countDown();
                }
            });
        }

        // Wait a bit before starting consumers
        try {
            TimeUnit.SECONDS.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Start consumer threads
        for (int i = 0; i < consumerThreads; i++) {
            final int consumerId = i + 1;
            executor.submit(() -> {
                try {
                    // Wait for producers to finish
                    producerLatch.await();
                    logger.debug("Consumer-{} started processing", consumerId);
                    
                    // Process invoices
                    Invoice invoice;
                    int processed = 0;
                    while ((invoice = stack.pop()) != null) {
                        processedCount.incrementAndGet();
                        processed++;
                        logger.debug("[Consumer-{}] Processing: {} - Amount: ${}", 
                                    consumerId, invoice.getId(), 
                                    String.format("%.2f", invoice.getAmount()));
                        Thread.sleep(random.nextInt(config.getConsumerMaxDelay())); // Simulate processing
                    }
                    logger.info("Consumer-{} completed: {} invoices processed", 
                               consumerId, processed);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warn("Consumer-{} was interrupted", consumerId);
                } finally {
                    consumerLatch.countDown();
                }
            });
        }

        try {
            consumerLatch.await(config.getConsumerTimeoutSeconds(), TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Main thread interrupted while waiting for consumers", e);
        }

        executor.shutdown();

        int totalGenerated = producerThreads * invoicesPerProducer;
        logger.info("-".repeat(70));
        logger.info("Results:");
        logger.info("  Total invoices generated: {}", totalGenerated);
        logger.info("  Total invoices processed: {}", processedCount.get());
        logger.info("  Remaining in stack: {}", stack.size());
        
        boolean dataSafe = totalGenerated == processedCount.get() + stack.size();
        if (dataSafe) {
            logger.info("  Data integrity: PASSED");
        } else {
            logger.error("  Data integrity: FAILED");
        }
    }

    /**
     * Demonstrates performance with a stress test.
     */
    private static void demonstratePerformance() {
        logger.info("Demo 3: Performance Test");
        logger.info("-".repeat(70));

        LockFreeStack<Integer> stack = new LockFreeStack<>();
        int threadCount = config.getPerformanceThreadCount();
        int operationsPerThread = config.getPerformanceOperationsPerThread();
        int totalOperations = threadCount * operationsPerThread;

        logger.info("Running stress test with:");
        logger.info("  Threads: {}", threadCount);
        logger.info("  Operations per thread: {}", operationsPerThread);
        logger.info("  Total operations: {}", totalOperations);
        logger.info("Executing...");

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        long startTime = System.nanoTime();

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    stack.push(threadId * operationsPerThread + j);
                    if (j % 2 == 0) {
                        stack.pop(); // Pop every other push
                    }
                }
                latch.countDown();
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Main thread interrupted during performance test", e);
        }

        long endTime = System.nanoTime();
        executor.shutdown();

        double durationSeconds = (endTime - startTime) / 1_000_000_000.0;
        double operationsPerSecond = totalOperations / durationSeconds;

        logger.info("Results:");
        logger.info("  Duration: {} seconds", String.format("%.3f", durationSeconds));
        logger.info("  Operations/second: {}", String.format("%.0f", operationsPerSecond));
        logger.info("  Final stack size: {}", stack.size());
        logger.info("  Status: Completed successfully");
    }

    /**
     * Generates a random invoice for testing.
     */
    private static Invoice generateRandomInvoice(int invoiceNum) {
        String[] customers = {
            "Acme Corp", "TechStart LLC", "Global Industries", "Innovation Labs",
            "Digital Solutions", "Enterprise Systems", "Cloud Services Inc",
            "Data Analytics Co", "Smart Tech Group", "Future Software"
        };

        String id = String.format("INV%05d", invoiceNum);
        String customer = customers[random.nextInt(customers.length)];
        
        // Use configured min/max amounts
        double minAmount = config.getInvoiceMinAmount();
        double maxAmount = config.getInvoiceMaxAmount();
        double amount = minAmount + random.nextDouble() * (maxAmount - minAmount);
        
        // Use configured max age
        LocalDate date = LocalDate.now().minusDays(random.nextInt(config.getInvoiceMaxAgeDays()));

        return new Invoice(id, customer, amount, date);
    }
}
