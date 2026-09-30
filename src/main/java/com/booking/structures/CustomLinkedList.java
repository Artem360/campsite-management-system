package com.booking.structures;

/** A simple singly linked list. Null values are not allowed. */
public class CustomLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void add(T value) {
        if (value == null) {
            throw new IllegalArgumentException("List values must not be null.");
        }

        Node<T> newNode = new Node<>(value);
        if (head == null) {
            head = newNode;
        } else {
            tail.next = newNode;
        }
        tail = newNode;
        size++;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Invalid list index: " + index);
        }

        Node<T> current = head;
        for (int position = 0; position < index; position++) {
            current = current.next;
        }
        return current.value;
    }

    public boolean contains(T value) {
        Node<T> current = head;
        while (current != null) {
            if (current.value.equals(value)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /** Removes the first equal value and returns whether an element was removed. */
    public boolean remove(T value) {
        Node<T> current = head;
        Node<T> previous = null;

        while (current != null) {
            if (current.value.equals(value)) {
                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }

                // Removing the last node must also update the append position.
                if (current == tail) {
                    tail = previous;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    /** Do not add, remove or clear list elements while using a cursor. */
    public ListCursor<T> cursor() {
        return new ListCursor<>(head);
    }
}
