package org.example.fibheap;

import java.util.ArrayList;
import java.util.List;

public class FibonacciHeap {

    private Node min;
    private int size = 0;
    private final List<String> log = new ArrayList<>();
    private final List<Node> rootOrder = new ArrayList<>();

    public List<String> getLog() {
        return log;
    }

    public void insert(int key) {
        Node node = new Node(key);

        if (min == null) {
            min = node;
            rootOrder.add(node);
        } else {
            node.right = min;
            node.left = min.left;
            min.left.right = node;
            min.left = node;

            int minIdx = rootOrder.indexOf(min);
            rootOrder.add(minIdx, node);

            if (key < min.key) {
                min = node;
            }
        }

        size++;
        log.add("INSERT " + key);
        log.add(buildStructure());
    }

    public int removeMin() {
        if (min == null) {
            log.add("REMOVE_MIN EMPTY");
            throw new IllegalStateException("Heap is empty");
        }

        Node z = min;

        // Переносим детей в корневой список перед min
        if (z.child != null) {
            Node child = z.child;
            do {
                Node next = child.right;
                child.parent = null;

                child.right = min;
                child.left = min.left;
                min.left.right = child;
                min.left = child;

                int minIdx = rootOrder.indexOf(min);
                rootOrder.add(minIdx, child);

                child = next;
            } while (child != z.child);
        }

        // Удаляем z из корневого списка
        z.left.right = z.right;
        z.right.left = z.left;
        rootOrder.remove(z);

        if (z == z.right) {
            min = null;
        } else {
            min = z.right;
            consolidate();
        }

        size--;
        log.add("REMOVE_MIN " + z.key);
        log.add(buildStructure());

        return z.key;
    }

    private void consolidate() {
        List<Node> oldHeap = new ArrayList<>(rootOrder);
        rootOrder.clear();
        min = null;

        for (Node w : oldHeap) {
            w.left = w;
            w.right = w;

            rootOrder.add(0, w);

            boolean merged = true;
            while (merged) {
                merged = false;
                for (int i = 0; i < rootOrder.size() - 1; i++) {
                    Node a = rootOrder.get(i);
                    Node b = rootOrder.get(i + 1);
                    if (a.degree == b.degree) {
                        if (a.key <= b.key) {
                            linkNodes(b, a);
                            rootOrder.remove(i + 1);
                        } else {
                            linkNodes(a, b);
                            rootOrder.remove(i);
                        }
                        merged = true;
                        break;
                    }
                }
            }
        }

        // Находим min
        min = null;
        for (Node node : rootOrder) {
            if (min == null || node.key < min.key) {
                min = node;
            }
        }

        // Перестраиваем кольцевой список
        for (int i = 0; i < rootOrder.size(); i++) {
            Node cur = rootOrder.get(i);
            Node next = rootOrder.get((i + 1) % rootOrder.size());
            Node prev = rootOrder.get((i - 1 + rootOrder.size()) % rootOrder.size());
            cur.right = next;
            cur.left = prev;
        }
    }

    private void linkNodes(Node y, Node x) {
        y.parent = x;

        if (x.child == null) {
            x.child = y;
            y.left = y;
            y.right = y;
        } else {
            y.right = x.child;
            y.left = x.child.left;
            x.child.left.right = y;
            x.child.left = y;
        }

        x.degree++;
    }

    private void link(Node y, Node x) {
        y.left.right = y.right;
        y.right.left = y.left;
        rootOrder.remove(y);

        linkNodes(y, x);
    }

    private String buildStructure() {
        if (min == null) return "STRUCTURE: empty";

        StringBuilder header = new StringBuilder("STRUCTURE: ");
        StringBuilder trees = new StringBuilder();

        for (Node root : rootOrder) {
            header.append("B").append(root.degree);
            if (root == min) header.append("<-min");
            header.append(" ");
        }

        for (Node root : rootOrder) {
            appendTree(root, trees);
        }

        return header.toString().trim() + "\n" + trees.toString().trim();
    }

    private void appendTree(Node root, StringBuilder sb) {
        List<Node> queue = new ArrayList<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            Node node = queue.remove(0);
            sb.append(node.key).append(" ");

            if (node.child != null) {
                Node child = node.child;
                do {
                    queue.add(child);
                    child = child.right;
                } while (child != node.child);
            }
        }
        sb.append("\n");
    }
}