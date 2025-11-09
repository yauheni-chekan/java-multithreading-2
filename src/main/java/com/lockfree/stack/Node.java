package com.lockfree.stack;

/**
 * A node in the lock-free stack.
 * Each node contains a value and a reference to the next node.
 * Package-private to prevent external instantiation.
 *
 * @param <T> the type of value stored in this node
 */
class Node<T> {
    final T value;
    final Node<T> next;

    /**
     * Creates a new node with the given value and next reference.
     *
     * @param value the value to store in this node
     * @param next  the next node in the stack, or null if this is the bottom
     */
    Node(T value, Node<T> next) {
        this.value = value;
        this.next = next;
    }
}
