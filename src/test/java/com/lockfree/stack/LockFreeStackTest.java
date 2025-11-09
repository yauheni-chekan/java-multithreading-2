package com.lockfree.stack;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the LockFreeStack implementation.
 * Tests cover basic operations, edge cases, and concurrent scenarios.
 */
class LockFreeStackTest {

    private LockFreeStack<Integer> stack;

    @BeforeEach
    void setUp() {
        stack = new LockFreeStack<>();
    }

    @Test
    @DisplayName("New stack should be empty")
    void testNewStackIsEmpty() {
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertNull(stack.peek());
        assertNull(stack.pop());
    }

    @Test
    @DisplayName("Push single element and verify")
    void testPushSingleElement() {
        stack.push(42);
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.size());
        assertEquals(42, stack.peek());
    }

    @Test
    @DisplayName("Push and pop single element")
    void testPushAndPopSingleElement() {
        stack.push(42);
        Integer value = stack.pop();
        assertEquals(42, value);
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    @DisplayName("Push multiple elements and verify LIFO order")
    void testPushMultipleElementsLIFO() {
        stack.push(1);
        stack.push(2);
        stack.push(3);

        assertEquals(3, stack.size());
        assertEquals(3, stack.pop());
        assertEquals(2, stack.pop());
        assertEquals(1, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    @DisplayName("Peek should not remove element")
    void testPeekDoesNotRemove() {
        stack.push(42);
        assertEquals(42, stack.peek());
        assertEquals(42, stack.peek());
        assertEquals(1, stack.size());
        assertFalse(stack.isEmpty());
    }

    @Test
    @DisplayName("Cannot push null value")
    void testCannotPushNull() {
        assertThrows(NullPointerException.class, () -> stack.push(null));
    }

    @Test
    @DisplayName("Pop from empty stack returns null")
    void testPopFromEmptyStack() {
        assertNull(stack.pop());
        assertNull(stack.pop());
    }

    @Test
    @DisplayName("Clear stack removes all elements")
    void testClearStack() {
        stack.push(1);
        stack.push(2);
        stack.push(3);
        
        stack.clear();
        
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertNull(stack.pop());
    }

    @Test
    @DisplayName("Concurrent push operations from multiple threads")
    void testConcurrentPush() throws InterruptedException {
        int threadCount = 10;
        int operationsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    stack.push(threadId * operationsPerThread + j);
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(threadCount * operationsPerThread, stack.size());
    }

    @Test
    @DisplayName("Concurrent pop operations from multiple threads")
    void testConcurrentPop() throws InterruptedException {
        int totalElements = 10000;
        
        // Pre-populate the stack
        for (int i = 0; i < totalElements; i++) {
            stack.push(i);
        }

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<Integer> poppedValues = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                Integer value;
                while ((value = stack.pop()) != null) {
                    poppedValues.add(value);
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(totalElements, poppedValues.size());
        assertTrue(stack.isEmpty());
    }

    @Test
    @DisplayName("Mixed concurrent push and pop operations")
    void testMixedConcurrentOperations() throws InterruptedException {
        int threadCount = 20;
        int operationsPerThread = 500;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger pushCount = new AtomicInteger(0);
        AtomicInteger popCount = new AtomicInteger(0);

        // Half threads push, half threads pop
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                if (threadId % 2 == 0) {
                    // Push thread
                    for (int j = 0; j < operationsPerThread; j++) {
                        stack.push(threadId * operationsPerThread + j);
                        pushCount.incrementAndGet();
                    }
                } else {
                    // Pop thread
                    for (int j = 0; j < operationsPerThread; j++) {
                        if (stack.pop() != null) {
                            popCount.incrementAndGet();
                        }
                    }
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        executor.shutdown();

        // Verify that remaining elements + popped elements = pushed elements
        int remainingElements = stack.size();
        assertEquals(pushCount.get(), popCount.get() + remainingElements);
    }

    @Test
    @DisplayName("Stress test with high thread count")
    void testStressWithHighThreadCount() throws InterruptedException {
        int threadCount = 50;
        int operationsPerThread = 200;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger totalPushed = new AtomicInteger(0);
        AtomicInteger totalPopped = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    if (Math.random() < 0.6) {
                        // 60% push operations
                        stack.push(threadId * operationsPerThread + j);
                        totalPushed.incrementAndGet();
                    } else {
                        // 40% pop operations
                        if (stack.pop() != null) {
                            totalPopped.incrementAndGet();
                        }
                    }
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(15, TimeUnit.SECONDS));
        executor.shutdown();

        // Verify no data loss: pushed - popped = remaining
        int expectedRemaining = totalPushed.get() - totalPopped.get();
        assertEquals(expectedRemaining, stack.size());
    }

    @Test
    @DisplayName("Verify thread safety with peek operations")
    void testConcurrentPeek() throws InterruptedException {
        stack.push(42);
        
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<Integer> peekedValues = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                for (int j = 0; j < 100; j++) {
                    Integer value = stack.peek();
                    if (value != null) {
                        peekedValues.add(value);
                    }
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        executor.shutdown();

        // All peeked values should be 42
        for (Integer value : peekedValues) {
            assertEquals(42, value);
        }
        
        // Stack should still have the element
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.size());
    }

    @Test
    @DisplayName("Test with custom objects (TestObject)")
    void testWithCustomObjects() {
        LockFreeStack<TestObject> objectStack = new LockFreeStack<>();
        
        TestObject obj1 = new TestObject("1", 100);
        TestObject obj2 = new TestObject("2", 200);
        TestObject obj3 = new TestObject("3", 300);
        
        objectStack.push(obj1);
        objectStack.push(obj2);
        objectStack.push(obj3);
        
        assertEquals(3, objectStack.size());
        assertEquals(obj3, objectStack.pop());
        assertEquals(obj2, objectStack.pop());
        assertEquals(obj1, objectStack.pop());
        assertTrue(objectStack.isEmpty());
    }

    @Test
    @DisplayName("Sequential operations should maintain consistency")
    void testSequentialConsistency() {
        for (int i = 0; i < 1000; i++) {
            stack.push(i);
        }
        
        for (int i = 999; i >= 0; i--) {
            assertEquals(i, stack.pop());
        }
        
        assertTrue(stack.isEmpty());
    }

    // Helper class for testing with custom objects
    private static class TestObject {
        private final String id;
        private final int value;

        TestObject(String id, int value) {
            this.id = id;
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TestObject that = (TestObject) o;
            return value == that.value && id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode() * 31 + value;
        }
    }
}
