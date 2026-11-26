package by.it.group551002.brizinski.lesson12;

import java.util.Map;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        int height;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int count;

    public MyAvlMap() {
        root = null;
        count = 0;
    }

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node temp = x.right;

        x.right = y;
        y.left = temp;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node temp = y.left;

        y.left = x;
        x.right = temp;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    private Node balance(Node node) {
        if (node == null) {
            return null;
        }

        updateHeight(node);

        int bf = getBalance(node);

        if (bf > 1) {
            if (getBalance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        if (bf < -1) {
            if (getBalance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    private Node find(Node node, Integer key) {
        while (node != null) {
            int cmp = key.compareTo(node.key);

            if (cmp == 0) {
                return node;
            }

            if (cmp < 0) {
                node = node.left;
            } else {
                node = node.right;
            }
        }

        return null;
    }

    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            count++;
            return new Node(key, value);
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            node.left = insert(node.left, key, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, key, value);
        } else {
            node.value = value;
            return node;
        }

        return balance(node);
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private Node removeMin(Node node) {
        if (node.left == null) {
            return node.right;
        }

        node.left = removeMin(node.left);
        return balance(node);
    }

    private Node delete(Node node, Integer key) {
        if (node == null) {
            return null;
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            count--;

            Node left = node.left;
            Node right = node.right;

            if (right == null) {
                return left;
            }

            Node min = findMin(right);
            min.right = removeMin(right);
            min.left = left;

            return balance(min);
        }

        return balance(node);
    }

    private void appendTree(StringBuilder sb, Node node, boolean[] first) {
        if (node == null) {
            return;
        }

        appendTree(sb, node.left, first);

        if (!first[0]) {
            sb.append(", ");
        }

        sb.append(node.key).append("=").append(node.value);
        first[0] = false;

        appendTree(sb, node.right, first);
    }

    @Override
    public String put(Integer key, String value) {
        Node old = find(root, key);
        String previous = old == null ? null : old.value;

        root = insert(root, key, value);

        return previous;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Integer k = (Integer) key;
        Node old = find(root, k);

        if (old == null) {
            return null;
        }

        String previous = old.value;
        root = delete(root, k);

        return previous;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = find(root, (Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }

        return find(root, (Integer) key) != null;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public void clear() {
        root = null;
        count = 0;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean[] first = {true};

        appendTree(sb, root, first);

        return sb.append("}").toString();
    }

    @Override
    public boolean containsValue(Object value) {
        return false;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
    }

    @Override
    public java.util.Set<Integer> keySet() {
        return null;
    }

    @Override
    public java.util.Collection<String> values() {
        return null;
    }

    @Override
    public java.util.Set<Map.Entry<Integer, String>> entrySet() {
        return null;
    }
}
