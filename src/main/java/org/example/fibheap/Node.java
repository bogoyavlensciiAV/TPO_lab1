package org.example.fibheap;

class Node {
    int key;
    int degree;
    Node parent;
    Node child;
    Node left;
    Node right;

    public Node(int key) {
        this.key = key;
        this.left = this;
        this.right = this;
    }
}