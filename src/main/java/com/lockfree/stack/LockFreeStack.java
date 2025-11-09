package com.lockfree.stack;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A thread-safe, lock-free stack implementation using atomic operations.
 * This stack supports concurrent push and pop operations from multiple threads
 * without using locks, relying instead on Compare-And-Swap (CAS) operations.
 *
 * @param <T> the type of elements stored in this stack
 */
public class LockFreeStack<T> {
    private final AtomicReference<Node<T>> top = new AtomicReference<>(null);
    private final AtomicInteger size = new AtomicInteger(0);

    /**
     * Pushes an element onto the top of this stack.
     * This operation is thread-safe and lock-free.
     *
     * @param value the element to push onto the stack
     * @throws NullPointerException if the specified value is null
     */
    public void push(T value) {
        if (value == null) {
            throw new NullPointerException("Cannot push null value");
        }

        Node<T> newNode = new Node<>(value, null);
        Node<T> oldTop;

        // CAS loop: retry until we successfully update the top reference
        do {
            oldTop = top.get();
            newNode = new Node<>(value, oldTop);
        } while (!top.compareAndSet(oldTop, newNode));

        size.incrementAndGet();
    }

    /**
     * Removes and returns the element at the top of this stack.
     * This operation is thread-safe and lock-free.
     *
     * @return the element at the top of this stack, or null if the stack is empty
     */
    public T pop() {
        Node<T> oldTop;
        Node<T> newTop;

        // CAS loop: retry until we successfully update the top reference
        do {
            oldTop = top.get();
            if (oldTop == null) {
                return null; // Stack is empty
            }
            newTop = oldTop.next;
        } while (!top.compareAndSet(oldTop, newTop));

        size.decrementAndGet();
        return oldTop.value;
    }

    /**
     * Returns the element at the top of this stack without removing it.
     *
     * @return the element at the top of this stack, or null if the stack is empty
     */
    public T peek() {
        Node<T> currentTop = top.get();
        return currentTop == null ? null : currentTop.value;
    }

    /**
     * Returns true if this stack contains no elements.
     *
     * @return true if this stack is empty, false otherwise
     */
    public boolean isEmpty() {
        return top.get() == null;
    }

    /**
     * Returns the number of elements in this stack.
     * Note: In a highly concurrent environment, this value may be approximate
     * as it could change between the time it's calculated and returned.
     *
     * @return the number of elements in this stack
     */
    public int size() {
        return size.get();
    }

    /**
     * Removes all elements from this stack.
     */
    public void clear() {
        top.set(null);
        size.set(0);
    }
}
