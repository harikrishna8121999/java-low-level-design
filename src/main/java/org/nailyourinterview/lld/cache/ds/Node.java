package org.nailyourinterview.lld.cache.ds;

// One key in the doubly linked list
public class Node<K> {
    private final K key;
    Node<K> prev;
    Node<K> next;

    public Node(K key) {
        this.key = key;
    }

    public K getKey() {
        return key;
    }
}
