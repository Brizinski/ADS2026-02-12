
package by.it.group551002.brizinski.lesson13;

import java.util.*;

public class GraphC {

    static Map<Character, List<Character>> graph = new TreeMap<>();
    static Map<Character, List<Character>> reverseGraph = new TreeMap<>();

    static Set<Character> visited = new HashSet<>();
    static List<Character> order = new ArrayList<>();
    static List<List<Character>> components = new ArrayList<>();

    // Первый обход графа
    static void dfs1(char vertex) {
        visited.add(vertex);

        for (char next : graph.get(vertex)) {
            if (!visited.contains(next)) {
                dfs1(next);
            }
        }

        order.add(vertex);
    }

    // Второй обход обратного графа
    static void dfs2(char vertex, List<Character> component) {
        visited.add(vertex);
        component.add(vertex);

        for (char next : reverseGraph.get(vertex)) {
            if (!visited.contains(next)) {
                dfs2(next, component);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        // Построение прямого и обратного графов
        String[] edges = input.split(",");

        for (String edge : edges) {
            String[] vertices = edge.trim().split("\\s*->\\s*");

            char from = vertices[0].trim().charAt(0);
            char to = vertices[1].trim().charAt(0);

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            reverseGraph.putIfAbsent(from, new ArrayList<>());
            reverseGraph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);
            reverseGraph.get(to).add(from);
        }

        // Первый проход алгоритма Косарайю
        for (char vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex);
            }
        }

        // Второй проход по обратному графу
        visited.clear();

        Collections.reverse(order);

        for (char vertex : order) {
            if (!visited.contains(vertex)) {
                List<Character> component = new ArrayList<>();

                dfs2(vertex, component);

                Collections.sort(component);
                components.add(component);
            }
        }

        // Вывод компонент сильной связности
        for (List<Character> component : components) {
            for (char vertex : component) {
                System.out.print(vertex);
            }
            System.out.println();
        }
    }
}
