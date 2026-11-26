package by.it.group551002.brizinski.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        Map<String, List<String>> graph = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        String[] edges = input.split(",");

        // Построение графа
        for (String edge : edges) {
            String[] vertices = edge.trim().split("\\s*->\\s*");

            String from = vertices[0].trim();
            String to = vertices[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);

            inDegree.putIfAbsent(from, 0);
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
        }

        // Очередь вершин с нулевой входящей степенью
        PriorityQueue<String> queue = new PriorityQueue<>();

        for (String vertex : graph.keySet()) {
            if (inDegree.get(vertex) == 0) {
                queue.add(vertex);
            }
        }

        StringBuilder result = new StringBuilder();

        // Топологическая сортировка
        while (!queue.isEmpty()) {
            String vertex = queue.poll();

            if (result.length() > 0) {
                result.append(" ");
            }

            result.append(vertex);

            for (String neighbor : graph.get(vertex)) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);

                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        System.out.println(result);
    }
}
