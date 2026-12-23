package org.nailyourinterview.lld.cache.ds;

// head <-> newest ... oldest <-> tail. Every operation is O(1).
public class DoublyLinkedList<K> {
    private final Node<K> head = new Node<>(null);   // sentinels: no null checks
    private final Node<K> tail = new Node<>(null);

    public DoublyLinkedList() {
        head.next = tail;
        tail.prev = head;
    }

    public void addFirst(Node<K> node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }

    public void remove(Node<K> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
    }

    // The oldest node, or null when the list is empty
    public Node<K> removeLast() {
        if (tail.prev == head) return null;
        Node<K> last = tail.prev;
        remove(last);
        return last;
    }
}
