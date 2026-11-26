package by.it.group551002.brizinski.lesson14;

import java.util.*;

public class SitesB {

    private static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Поиск корня с эвристикой сжатия пути
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Объединение с эвристикой по размеру поддерева
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);

            if (rootA == rootB) {
                return;
            }

            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }

            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, Integer> siteToId = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        // Чтение пар связанных сайтов до строки "end"
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\+");
            String site1 = parts[0].trim();
            String site2 = parts[1].trim();

            siteToId.putIfAbsent(site1, siteToId.size());
            siteToId.putIfAbsent(site2, siteToId.size());

            edges.add(new int[]{siteToId.get(site1), siteToId.get(site2)});
        }

        DSU dsu = new DSU(siteToId.size());

        // Объединение связанных сайтов в кластеры
        for (int[] edge : edges) {
            dsu.union(edge[0], edge[1]);
        }

        // Сбор размеров кластеров
        List<Integer> clusters = new ArrayList<>();
        for (int i = 0; i < siteToId.size(); i++) {
            if (dsu.parent[i] == i) {
                clusters.add(dsu.size[i]);
            }
        }

        clusters.sort(Collections.reverseOrder());

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < clusters.size(); i++) {
            if (i > 0) {
                result.append(" ");
            }
            result.append(clusters.get(i));
        }

        System.out.println(result);
    }
}
