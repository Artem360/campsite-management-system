package com.booking.structures;

/** A live read-only view: relationships can only change through domain operations. */
public final class ListView<T> {
    private final CustomLinkedList<T> list;

    public ListView(CustomLinkedList<T> list) {
        if (list == null) {
            throw new IllegalArgumentException("List is required.");
        }
        this.list = list;
    }

    public int size() { return list.size(); }
    public boolean isEmpty() { return list.isEmpty(); }
    public T get(int index) { return list.get(index); }
    public boolean contains(T value) { return list.contains(value); }
    public ListCursor<T> cursor() { return list.cursor(); }
}
