# Custom linked list

## Why it exists

The brief requires data structures built from first principles. This list stores
values in linked nodes rather than a standard Java collection or an array.
`T` is a generic type: one list can hold strings, another holds guests.

## Storage and read-only access

- `Node<T>` holds a value and a reference to the next node. It is package-private,
  so application code cannot directly change the links.
- `CustomLinkedList<T>` holds `head`, `tail` and `size` and manages the nodes.
- `ListCursor<T>` remembers the next node to visit during a sequential search.
- `ListView<T>` exposes live read-only access to a domain list, without mutation methods.

For an empty list, both head and tail are null and size is zero. For a non-empty
list, head identifies the first node, tail identifies the last node, and the
last node's next reference is null.

## Operations and cost

| Method | Behaviour | Time |
| --- | --- | --- |
| `add(value)` | Append a non-null value | O(1) |
| `get(index)` | Walk from the head to the zero-based index | O(n) |
| `contains(value)` | Compare stored values using `equals` | O(n) |
| `remove(value)` | Remove only the first equal value | O(n) |
| `size()` | Return the stored element count | O(1) |
| `isEmpty()` | Check whether the count is zero | O(1) |
| `clear()` | Drop the head and tail references and reset size | O(1) |
| `cursor()` | Create a new independent traversal position | O(1) |

One complete cursor traversal is O(n). Repeatedly calling `get(i)` in a loop
would be O(n squared), so use a cursor for booking searches and reports.
The list stores O(n) nodes. Dropping references in `clear()` lets Java garbage
collection reclaim nodes later; it does not promise immediate memory release.

## Removal explained

Keep `current` and `previous` references while searching. When the value matches:

1. If it is the first node, move head to the next node.
2. Otherwise, link the previous node directly to the next node.
3. If it is the last node, move tail to the previous node.
4. Decrease size and return true.

This also handles a one-node list: head and tail both become null.
No match returns false and changes nothing. Duplicate values are allowed.
Null insertion throws `IllegalArgumentException`; null search/removal returns
false for the intended domain value types. Invalid indexes throw
`IndexOutOfBoundsException`.

## Sequential use

```java
CustomLinkedList<String> names = new CustomLinkedList<>();
names.add("Lake View");
names.add("Forest View");

ListCursor<String> cursor = names.cursor();
while (cursor.hasNext()) {
    String name = cursor.next();
    System.out.println(name);
}
```

Calling `next()` after the last value throws `IllegalStateException`.
Do not add, remove or clear elements while a cursor is being used. This simple
implementation is not thread-safe and does not detect concurrent modification.
Complete traversal first, then apply changes using a separate operation.

Domain identifier lookup compares each visited object's identifier in
CampsiteSystem. Uniqueness is a business rule, not a linked-list rule.
Domain getters return ListView rather than exposing the mutable backing list.

## Test coverage

The 16 JUnit methods cover empty state, insertion order, first/middle/last
removal, single-element reuse, missing values, empty removal, duplicates,
value equality, invalid indexes, clearing and reuse, null handling, cursor
order/exhaustion, empty cursor and independent cursors. All 16 tests passed in GitHub Actions on Java 17 on 2026-09-30, with zero
failures, errors or skipped tests (workflow run `36697948636`).
