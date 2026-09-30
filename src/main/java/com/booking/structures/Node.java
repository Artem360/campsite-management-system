package com.booking.structures;

/** One link in our list. Only classes in this package can access it. */
class Node<T> {
    final T value;
    Node<T> next;

    Node(T value) {
        this.value = value;
    }
}
