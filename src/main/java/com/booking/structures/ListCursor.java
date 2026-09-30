package com.booking.structures;

/** Walks through a list without using a Java collection or an array. */
public class ListCursor<T> {
    private Node<T> current;

    ListCursor(Node<T> firstNode) {
        current = firstNode;
    }

    public boolean hasNext() {
        return current != null;
    }

    public T next() {
        if (!hasNext()) {
            throw new IllegalStateException("There are no more elements.");
        }
        T value = current.value;
        current = current.next;
        return value;
    }
}
