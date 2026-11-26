
package by.it.group551002.brizinski.lesson12;

import java.util.Map;
import java.util.Set;
import java.util.Collection;
import java.util.Comparator;
import java.util.SortedMap;
import java.util.NavigableMap;
import java.util.NavigableSet;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int count;

    public MySplayMap() {
        root = null;
        count = 0;
    }

    // Левый поворот
    private void rotateLeft(Node node) {
        Node right = node.right;

        if (right == null) return;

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

        if (left == null) return;

        node.left = left.right;

        if (left.right != null) {
            left.right.parent = node;
        }

        left.parent = node.parent;

        if (node.parent == null) {
            root = left;
        } else if (node == node.parent.left) {
            node.parent.left = left;
        } else {
            node.parent.right = left;
        }

        left.right = node;
        node.parent = left;
    }

    // Перемещение узла в корень
    private void splay(Node node) {
        while (node.parent != null) {
            Node parent = node.parent;
            Node grandparent = parent.parent;

            // Zig
            if (grandparent == null) {
                if (node == parent.left) {
                    rotateRight(parent);
                } else {
                    rotateLeft(parent);
                }
            }

            // Zig-Zig
            else if (node == parent.left &&
                    parent == grandparent.left) {
                rotateRight(grandparent);
                rotateRight(parent);
            } else if (node == parent.right &&
                    parent == grandparent.right) {
                rotateLeft(grandparent);
                rotateLeft(parent);
            }

            // Zig-Zag
            else if (node == parent.right &&
                    parent == grandparent.left) {
                rotateLeft(parent);
                rotateRight(grandparent);
            } else {
                rotateRight(parent);
                rotateLeft(grandparent);
            }
        }
    }

    // Поиск узла
    private Node findNode(Integer key) {
        Node current = root;
        Node last = null;

        while (current != null) {
            last = current;

            int comparison = key.compareTo(current.key);

            if (comparison == 0) {
                splay(current);
                return current;
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        if (last != null) {
            splay(last);
        }

        return null;
    }

    // Добавление элемента
    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        if (root == null) {
            root = new Node(key, value);
            count++;
            return null;
        }

        Node current = root;
        Node parent = null;

        while (current != null) {
            parent = current;

            int comparison = key.compareTo(current.key);

            if (comparison == 0) {
                String oldValue = current.value;
                current.value = value;
                splay(current);
                return oldValue;
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        Node node = new Node(key, value);
        node.parent = parent;

        if (key.compareTo(parent.key) < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }

        count++;
        splay(node);

        return null;
    }

    // Удаление элемента
    public String remove(Integer key) {
        if (key == null) {
            return null;
        }

        Node node = findNode(key);

        if (node == null) {
            return null;
        }

        String oldValue = node.value;

        Node left = node.left;
        Node right = node.right;

        if (left != null) {
            left.parent = null;
        }

        if (right != null) {
            right.parent = null;
        }

        node.left = null;
        node.right = null;

        if (left == null) {
            root = right;
        } else {
            root = left;

            Node max = left;

            while (max.right != null) {
                max = max.right;
            }

            splay(max);

            root.right = right;

            if (right != null) {
                right.parent = root;
            }
        }

        count--;
        return oldValue;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        return remove((Integer) key);
    }

    // Получение значения
    public String get(Integer key) {
        if (key == null) {
            return null;
        }

        Node node = findNode(key);
        return node == null ? null : node.value;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        return get((Integer) key);
    }

    // Проверка наличия ключа
    public boolean containsKey(Integer key) {
        return key != null && findNode(key) != null;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer &&
                containsKey((Integer) key);
    }

    // Проверка наличия значения
    public boolean containsValue(String value) {
        return containsValueNode(root, value);
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueNode(root, value);
    }

    private boolean containsValueNode(Node node, Object value) {
        if (node == null) {
            return false;
        }

        boolean equal = value == null
                ? node.value == null
                : value.equals(node.value);

        return equal
                || containsValueNode(node.left, value)
                || containsValueNode(node.right, value);
    }

    // Количество элементов
    @Override
    public int size() {
        return count;
    }

    // Проверка на пустоту
    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    // Очистка дерева
    @Override
    public void clear() {
        root = null;
        count = 0;
    }

    // Минимальный узел
    private Node minimum(Node node) {
        if (node == null) return null;

        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    // Максимальный узел
    private Node maximum(Node node) {
        if (node == null) return null;

        while (node.right != null) {
            node = node.right;
        }

        return node;
    }

    // Первый ключ
    @Override
    public Integer firstKey() {
        Node node = minimum(root);

        if (node == null) {
            throw new IllegalStateException("Map is empty");
        }

        splay(node);
        return node.key;
    }

    // Последний ключ
    @Override
    public Integer lastKey() {
        Node node = maximum(root);

        if (node == null) {
            throw new IllegalStateException("Map is empty");
        }

        splay(node);
        return node.key;
    }

    // Поиск ближайшего ключа
    // -2: lower, -1: floor, 1: ceiling, 2: higher
    private Node findBound(Integer key, int mode) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node current = root;
        Node candidate = null;

        while (current != null) {
            int comparison = current.key.compareTo(key);

            if (mode == -2) {
                if (comparison < 0) {
                    candidate = current;
                    current = current.right;
                } else {
                    current = current.left;
                }
            } else if (mode == -1) {
                if (comparison <= 0) {
                    candidate = current;
                    current = current.right;
                } else {
                    current = current.left;
                }
            } else if (mode == 1) {
                if (comparison >= 0) {
                    candidate = current;
                    current = current.left;
                } else {
                    current = current.right;
                }
            } else {
                if (comparison > 0) {
                    candidate = current;
                    current = current.left;
                } else {
                    current = current.right;
                }
            }
        }

        if (candidate != null) {
            splay(candidate);
        }

        return candidate;
    }

    // Ключ строго меньше заданного
    @Override
    public Integer lowerKey(Integer key) {
        Node node = findBound(key, -2);
        return node == null ? null : node.key;
    }

    // Ключ меньше или равен заданному
    @Override
    public Integer floorKey(Integer key) {
        Node node = findBound(key, -1);
        return node == null ? null : node.key;
    }

    // Ключ больше или равен заданному
    @Override
    public Integer ceilingKey(Integer key) {
        Node node = findBound(key, 1);
        return node == null ? null : node.key;
    }

    // Ключ строго больше заданного
    @Override
    public Integer higherKey(Integer key) {
        Node node = findBound(key, 2);
        return node == null ? null : node.key;
    }

    // Формирование строки в порядке возрастания
    private String appendTree(Node node) {
        if (node == null) {
            return "";
        }

        String result = appendTree(node.left);

        if (!result.isEmpty()) {
            result += ", ";
        }

        result += node.key + "=" + node.value;

        String right = appendTree(node.right);

        if (!right.isEmpty()) {
            result += ", " + right;
        }

        return result;
    }

    @Override
    public String toString() {
        return "{" + appendTree(root) + "}";
    }

    // Копирование элементов в диапазоне
    private void copyRange(
            Node node,
            MySplayMap result,
            Integer from,
            Integer to,
            boolean includeFrom,
            boolean includeTo
    ) {
        if (node == null) {
            return;
        }

        copyRange(node.left, result, from, to,
                includeFrom, includeTo);

        boolean aboveFrom = from == null ||
                (includeFrom
                        ? node.key.compareTo(from) >= 0
                        : node.key.compareTo(from) > 0);

        boolean belowTo = to == null ||
                (includeTo
                        ? node.key.compareTo(to) <= 0
                        : node.key.compareTo(to) < 0);

        if (aboveFrom && belowTo) {
            result.put(node.key, node.value);
        }

        copyRange(node.right, result, from, to,
                includeFrom, includeTo);
    }

    // Ключи меньше toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    // Ключи больше или равны fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    // Ключи от fromKey включительно до toKey не включительно
    @Override
    public SortedMap<Integer, String> subMap(
            Integer fromKey, Integer toKey
    ) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(
            Integer toKey, boolean inclusive
    ) {
        MySplayMap result = new MySplayMap();
        copyRange(root, result, null, toKey, true, inclusive);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(
            Integer fromKey, boolean inclusive
    ) {
        MySplayMap result = new MySplayMap();
        copyRange(root, result, fromKey, null, inclusive, true);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> subMap(
            Integer fromKey, boolean fromInclusive,
            Integer toKey, boolean toInclusive
    ) {
        if (fromKey.compareTo(toKey) > 0) {
            throw new IllegalArgumentException();
        }

        MySplayMap result = new MySplayMap();

        copyRange(root, result, fromKey, toKey,
                fromInclusive, toInclusive);

        return result;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    // Дополнительные методы NavigableMap

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        Integer k = lowerKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        Integer k = floorKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        Integer k = ceilingKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        Integer k = higherKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        Node node = minimum(root);
        return node == null ? null :
                new SimpleEntry(node.key, node.value);
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        Node node = maximum(root);
        return node == null ? null :
                new SimpleEntry(node.key, node.value);
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        Map.Entry<Integer, String> entry = firstEntry();

        if (entry != null) {
            remove(entry.getKey());
        }

        return entry;
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        Map.Entry<Integer, String> entry = lastEntry();

        if (entry != null) {
            remove(entry.getKey());
        }

        return entry;
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        return null;
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        return null;
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        return null;
    }

    // Дополнительные методы Map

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

    // Собственная реализация Map.Entry
    private static class SimpleEntry
            implements Map.Entry<Integer, String> {

        private final Integer key;
        private String value;

        SimpleEntry(Integer key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Integer getKey() {
            return key;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String setValue(String newValue) {
            String oldValue = value;
            value = newValue;
            return oldValue;
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof Map.Entry)) {
                return false;
            }

            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) obj;

            boolean keysEqual = key == null
                    ? entry.getKey() == null
                    : key.equals(entry.getKey());

            boolean valuesEqual = value == null
                    ? entry.getValue() == null
                    : value.equals(entry.getValue());

            return keysEqual && valuesEqual;
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode())
                    ^ (value == null ? 0 : value.hashCode());
        }
    }
}
