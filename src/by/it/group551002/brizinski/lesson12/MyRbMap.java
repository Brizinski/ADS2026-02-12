
package by.it.group551002.brizinski.lesson12;

import java.util.SortedMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;
import java.util.Comparator;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean color;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
            this.color = RED;
        }
    }

    private Node root;
    private int count;

    public MyRbMap() {
        root = null;
        count = 0;
    }

    private boolean isRed(Node node) {
        return node != null && node.color == RED;
    }

    private boolean isBlack(Node node) {
        return node == null || node.color == BLACK;
    }

    // Левый поворот
    private void rotateLeft(Node node) {
        Node right = node.right;
        node.right = right.left;

        if (right.left != null) {
            right.left.parent = node;
        }

        right.parent = node.parent;

        if (node.parent == null) {
            root = right;
        } else if (node == node.parent.left) {
            node.parent.left = right;
        } else {
            node.parent.right = right;
        }

        right.left = node;
        node.parent = right;
    }

    // Правый поворот
    private void rotateRight(Node node) {
        Node left = node.left;
        node.left = left.right;

        if (left.right != null) {
            left.right.parent = node;
        }

        left.parent = node.parent;

        if (node.parent == null) {
            root = left;
        } else if (node == node.parent.right) {
            node.parent.right = left;
        } else {
            node.parent.left = left;
        }

        left.right = node;
        node.parent = left;
    }

    // Поиск узла по ключу
    private Node find(Integer key) {
        Node current = root;

        while (current != null) {
            int comparison = key.compareTo(current.key);

            if (comparison == 0) {
                return current;
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return null;
    }

    // Вставка
    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node parent = null;
        Node current = root;

        while (current != null) {
            parent = current;
            int comparison = key.compareTo(current.key);

            if (comparison == 0) {
                String oldValue = current.value;
                current.value = value;
                return oldValue;
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        Node node = new Node(key, value, parent);

        if (parent == null) {
            root = node;
        } else if (key.compareTo(parent.key) < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }

        count++;
        fixInsert(node);

        return null;
    }

    // Балансировка после вставки
    private void fixInsert(Node node) {
        while (node != root && isRed(node.parent)) {

            Node parent = node.parent;
            Node grandparent = parent.parent;

            if (parent == grandparent.left) {
                Node uncle = grandparent.right;

                if (isRed(uncle)) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grandparent.color = RED;
                    node = grandparent;
                } else {
                    if (node == parent.right) {
                        node = parent;
                        rotateLeft(node);
                    }

                    node.parent.color = BLACK;
                    node.parent.parent.color = RED;
                    rotateRight(node.parent.parent);
                }
            } else {
                Node uncle = grandparent.left;

                if (isRed(uncle)) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grandparent.color = RED;
                    node = grandparent;
                } else {
                    if (node == parent.left) {
                        node = parent;
                        rotateRight(node);
                    }

                    node.parent.color = BLACK;
                    node.parent.parent.color = RED;
                    rotateLeft(node.parent.parent);
                }
            }
        }

        root.color = BLACK;
    }

    // Минимальный узел поддерева
    private Node minimum(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    // Замена одного узла другим
    private void transplant(Node oldNode, Node newNode) {
        if (oldNode.parent == null) {
            root = newNode;
        } else if (oldNode == oldNode.parent.left) {
            oldNode.parent.left = newNode;
        } else {
            oldNode.parent.right = newNode;
        }

        if (newNode != null) {
            newNode.parent = oldNode.parent;
        }
    }

    // Удаление
    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = find((Integer) key);

        if (node == null) {
            return null;
        }

        String oldValue = node.value;
        Node moved = node;
        boolean originalColor = moved.color;
        Node child;
        Node childParent;

        if (node.left == null) {
            child = node.right;
            childParent = node.parent;
            transplant(node, node.right);

            if (child != null) {
                childParent = child.parent;
            }
        } else if (node.right == null) {
            child = node.left;
            childParent = node.parent;
            transplant(node, node.left);

            if (child != null) {
                childParent = child.parent;
            }
        } else {
            moved = minimum(node.right);
            originalColor = moved.color;
            child = moved.right;

            if (moved.parent == node) {
                childParent = moved;

                if (child != null) {
                    child.parent = moved;
                }
            } else {
                childParent = moved.parent;
                transplant(moved, moved.right);

                moved.right = node.right;
                moved.right.parent = moved;
            }

            transplant(node, moved);

            moved.left = node.left;
            moved.left.parent = moved;
            moved.color = node.color;
        }

        count--;

        if (originalColor == BLACK) {
            fixDelete(child, childParent);
        }

        return oldValue;
    }

    // Балансировка после удаления
    private void fixDelete(Node node, Node parent) {
        while (node != root && isBlack(node)) {

            if (parent == null) {
                break;
            }

            if (node == parent.left) {
                Node sibling = parent.right;

                if (isRed(sibling)) {
                    sibling.color = BLACK;
                    parent.color = RED;
                    rotateLeft(parent);
                    sibling = parent.right;
                }

                if (sibling == null) {
                    node = parent;
                    parent = node.parent;
                    continue;
                }

                if (isBlack(sibling.left) && isBlack(sibling.right)) {
                    sibling.color = RED;
                    node = parent;
                    parent = node.parent;
                } else {
                    if (isBlack(sibling.right)) {
                        if (sibling.left != null) {
                            sibling.left.color = BLACK;
                        }

                        sibling.color = RED;
                        rotateRight(sibling);
                        sibling = parent.right;
                    }

                    sibling.color = parent.color;
                    parent.color = BLACK;

                    if (sibling.right != null) {
                        sibling.right.color = BLACK;
                    }

                    rotateLeft(parent);
                    node = root;
                    parent = null;
                }
            } else {
                Node sibling = parent.left;

                if (isRed(sibling)) {
                    sibling.color = BLACK;
                    parent.color = RED;
                    rotateRight(parent);
                    sibling = parent.left;
                }

                if (sibling == null) {
                    node = parent;
                    parent = node.parent;
                    continue;
                }

                if (isBlack(sibling.left) && isBlack(sibling.right)) {
                    sibling.color = RED;
                    node = parent;
                    parent = node.parent;
                } else {
                    if (isBlack(sibling.left)) {
                        if (sibling.right != null) {
                            sibling.right.color = BLACK;
                        }

                        sibling.color = RED;
                        rotateLeft(sibling);
                        sibling = parent.left;
                    }

                    sibling.color = parent.color;
                    parent.color = BLACK;

                    if (sibling.left != null) {
                        sibling.left.color = BLACK;
                    }

                    rotateRight(parent);
                    node = root;
                    parent = null;
                }
            }
        }

        if (node != null) {
            node.color = BLACK;
        }
    }

    // Получение значения
    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = find((Integer) key);
        return node == null ? null : node.value;
    }

    // Проверка наличия ключа
    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer && find((Integer) key) != null;
    }

    // Проверка наличия значения
    @Override
    public boolean containsValue(Object value) {
        return containsValueInTree(root, value);
    }

    private boolean containsValueInTree(Node node, Object value) {
        if (node == null) {
            return false;
        }

        boolean equal = value == null
                ? node.value == null
                : value.equals(node.value);

        return equal
                || containsValueInTree(node.left, value)
                || containsValueInTree(node.right, value);
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public void clear() {
        root = null;
        count = 0;
    }

    // Вывод дерева в отсортированном порядке
    private void appendTree(Node node, StringBuilder result) {
        if (node == null) {
            return;
        }

        appendTree(node.left, result);

        if (result.length() > 1) {
            result.append(", ");
        }

        result.append(node.key).append("=").append(node.value);

        appendTree(node.right, result);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("{");
        appendTree(root, result);
        result.append("}");
        return result.toString();
    }

    // Первый ключ
    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new IllegalStateException("Map is empty");
        }

        return minimum(root).key;
    }

    // Последний ключ
    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new IllegalStateException("Map is empty");
        }

        Node current = root;

        while (current.right != null) {
            current = current.right;
        }

        return current.key;
    }

    // Копирование элементов в заданном диапазоне
    private void copyRange(
            Node node,
            MyRbMap result,
            Integer from,
            Integer to,
            boolean includeFrom,
            boolean includeTo
    ) {
        if (node == null) {
            return;
        }

        copyRange(node.left, result, from, to, includeFrom, includeTo);

        boolean aboveFrom = from == null
                || (includeFrom
                ? node.key.compareTo(from) >= 0
                : node.key.compareTo(from) > 0);

        boolean belowTo = to == null
                || (includeTo
                ? node.key.compareTo(to) <= 0
                : node.key.compareTo(to) < 0);

        if (aboveFrom && belowTo) {
            result.put(node.key, node.value);
        }

        copyRange(node.right, result, from, to, includeFrom, includeTo);
    }

    // Все ключи меньше toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        copyRange(root, result, null, toKey, true, false);
        return result;
    }

    // Все ключи больше или равны fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        copyRange(root, result, fromKey, null, true, true);
        return result;
    }

    // Диапазон от fromKey включительно до toKey не включительно
    @Override
    public SortedMap<Integer, String> subMap(
            Integer fromKey,
            Integer toKey
    ) {
        if (fromKey.compareTo(toKey) > 0) {
            throw new IllegalArgumentException();
        }

        MyRbMap result = new MyRbMap();
        copyRange(root, result, fromKey, toKey, true, false);
        return result;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    // Дополнительные методы интерфейса Map
    @Override
    public void putAll(Map<? extends Integer, ? extends String> map) {
        for (Map.Entry<? extends Integer, ? extends String> entry
                : map.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public Set<Integer> keySet() {
        return null;
    }

    @Override
    public Collection<String> values() {
        return null;
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        return null;
    }
}
