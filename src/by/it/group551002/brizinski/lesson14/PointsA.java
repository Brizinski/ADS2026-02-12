package by.it.group551002.brizinski.lesson14;

import java.util.*;

public class PointsA {

    private static class Point {
        int x, y, z;

        Point(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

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

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);

            if (rootA == rootB) {
                return;
            }

            // Эвристика по размеру поддерева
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

        int d = scanner.nextInt();
        int n = scanner.nextInt();

        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            int x = scanner.nextInt();
            int y = scanner.nextInt();
            int z = scanner.nextInt();
            points[i] = new Point(x, y, z);
        }

        DSU dsu = new DSU(n);
        long maxDistSquared = (long) d * d;

        // Объединение точек, расстояние между которыми меньше D
        if (d > 0) {
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    long dx = points[i].x - points[j].x;
                    long dy = points[i].y - points[j].y;
                    long dz = points[i].z - points[j].z;

                    if (dx * dx + dy * dy + dz * dz < maxDistSquared) {
                        dsu.union(i, j);
                    }
                }
            }
        }

        // Сбор размеров кластеров
        List<Integer> clusters = new ArrayList<>();
        for (int i = 0; i < n; i++) {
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
