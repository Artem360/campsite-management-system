package com.booking.structures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomLinkedListTest {
    @Test
    void newListIsEmpty() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void addKeepsInsertionOrder() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        list.add("Lake View");
        list.add("Forest View");
        assertEquals(2, list.size());
        assertEquals("Lake View", list.get(0));
        assertEquals("Forest View", list.get(1));
    }

    @Test
    void removeFirstElementKeepsRemainingElements() {
        CustomLinkedList<String> list = createThreeItemList();
        assertTrue(list.remove("First"));
        assertEquals(2, list.size());
        assertEquals("Second", list.get(0));
        assertEquals("Third", list.get(1));
    }

    @Test
    void removeMiddleElementKeepsRemainingElements() {
        CustomLinkedList<String> list = createThreeItemList();
        assertTrue(list.remove("Second"));
        assertEquals(2, list.size());
        assertEquals("First", list.get(0));
        assertEquals("Third", list.get(1));
    }

    @Test
    void removingLastElementAllowsAnotherAppend() {
        CustomLinkedList<String> list = createThreeItemList();
        assertTrue(list.remove("Third"));
        list.add("Fourth");
        assertEquals(3, list.size());
        assertEquals("Fourth", list.get(2));
    }

    @Test
    void removingOnlyElementAllowsListReuse() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        list.add("Only");
        assertTrue(list.remove("Only"));
        assertTrue(list.isEmpty());
        list.add("New");
        assertEquals(1, list.size());
        assertEquals("New", list.get(0));
    }

    @Test
    void missingElementDoesNotChangeList() {
        CustomLinkedList<String> list = createThreeItemList();
        assertFalse(list.remove("Missing"));
        assertEquals(3, list.size());
        assertEquals("Third", list.get(2));
    }

    @Test
    void removeFromEmptyListReturnsFalse() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        assertFalse(list.remove("Missing"));
        assertEquals(0, list.size());
    }

    @Test
    void removeDeletesOnlyFirstMatchingValue() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        list.add("Same");
        list.add("Different");
        list.add("Same");
        assertTrue(list.remove("Same"));
        assertEquals(2, list.size());
        assertEquals("Different", list.get(0));
        assertEquals("Same", list.get(1));
    }

    @Test
    void containsUsesValueEquality() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        list.add("Lake View");
        assertTrue(list.contains(new String("Lake View")));
        assertFalse(list.contains("Forest View"));
    }

    @Test
    void getRejectsInvalidIndexes() {
        CustomLinkedList<String> list = createThreeItemList();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(3));
        assertThrows(IndexOutOfBoundsException.class,
                () -> new CustomLinkedList<String>().get(0));
    }

    @Test
    void clearAllowsListReuse() {
        CustomLinkedList<String> list = createThreeItemList();
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertFalse(list.contains("First"));
        list.add("New");
        assertEquals("New", list.get(0));
        assertEquals(1, list.size());
    }

    @Test
    void nullValuesAreRejectedWithoutChangingList() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        assertThrows(IllegalArgumentException.class, () -> list.add(null));
        assertFalse(list.contains(null));
        assertFalse(list.remove(null));
        assertTrue(list.isEmpty());
    }

    @Test
    void cursorVisitsEveryElementInOrder() {
        CustomLinkedList<String> list = createThreeItemList();
        ListCursor<String> cursor = list.cursor();
        assertTrue(cursor.hasNext());
        assertEquals("First", cursor.next());
        assertEquals("Second", cursor.next());
        assertEquals("Third", cursor.next());
        assertFalse(cursor.hasNext());
        assertThrows(IllegalStateException.class, () -> cursor.next());
    }

    @Test
    void emptyCursorHasNoNextElement() {
        ListCursor<String> cursor = new CustomLinkedList<String>().cursor();
        assertFalse(cursor.hasNext());
        assertThrows(IllegalStateException.class, () -> cursor.next());
    }

    @Test
    void cursorsHaveIndependentPositions() {
        CustomLinkedList<String> list = createThreeItemList();
        ListCursor<String> firstCursor = list.cursor();
        ListCursor<String> secondCursor = list.cursor();
        assertEquals("First", firstCursor.next());
        assertEquals("Second", firstCursor.next());
        assertEquals("First", secondCursor.next());
    }

    private CustomLinkedList<String> createThreeItemList() {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        list.add("First");
        list.add("Second");
        list.add("Third");
        return list;
    }
}
