package org.nailyourinterview.lld.cache.policy;

import org.nailyourinterview.lld.cache.ds.DoublyLinkedList;
import org.nailyourinterview.lld.cache.ds.Node;

import java.util.HashMap;
import java.util.Map;

// HashMap finds the node in O(1). The list keeps the use order in O(1).
public class LRUEvictionPolicy<K> implements EvictionPolicy<K> {
    private final DoublyLinkedList<K> list = new DoublyLinkedList<>();   // head = newest
    private final Map<K, Node<K>> nodes = new HashMap<>();

    @Override
    public void onPut(K key) {
        moveToFront(key);
    }

    @Override
    public void onGet(K key) {
        moveToFront(key);
    }

    @Override
    public void onRemove(K key) {
        Node<K> node = nodes.remove(key);
        if (node != null) list.remove(node);
    }

    @Override
    public K evict() {
        Node<K> last = list.removeLast();
        if (last == null) return null;
        nodes.remove(last.getKey());
        return last.getKey();
    }

    private void moveToFront(K key) {
        Node<K> node = nodes.get(key);
        if (node == null) {
            node = new Node<>(key);
            nodes.put(key, node);
        } else {
            list.remove(node);
        }
        list.addFirst(node);
    }
}
