package by.it.group551002.brizinski.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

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

    private static int step;

    // Рекурсивное решение задачи "Ханойские башни"
    private static void hanoi(int count, int from, int to, int aux,
                              int[] heights, int[] firstStepWithMaxH, DSU dsu) {
        if (count == 0) {
            return;
        }

        hanoi(count - 1, from, aux, to, heights, firstStepWithMaxH, dsu);

        // Перемещение одного диска и обновление высот стержней
        heights[from]--;
        heights[to]++;

        int maxH = heights[0];
        if (heights[1] > maxH) {
            maxH = heights[1];
        }
        if (heights[2] > maxH) {
            maxH = heights[2];
        }

        // Группировка шагов с одинаковой максимальной высотой в DSU
        if (firstStepWithMaxH[maxH] == -1) {
            firstStepWithMaxH[maxH] = step;
        } else {
            dsu.union(firstStepWithMaxH[maxH], step);
        }
        step++;

        hanoi(count - 1, aux, to, from, heights, firstStepWithMaxH, dsu);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        if (n <= 0) {
            return;
        }

        int totalSteps = (1 << n) - 1;
        DSU dsu = new DSU(totalSteps);

        // Индексы стержней: 0 - A, 1 - B, 2 - C
        int[] heights = new int[]{n, 0, 0};

        // Хранит номер первого шага для каждой возможной максимальной высоты
        int[] firstStepWithMaxH = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithMaxH[i] = -1;
        }

        step = 0;
        hanoi(n, 0, 1, 2, heights, firstStepWithMaxH, dsu);

        // Сбор размеров получившихся поддеревьев
        int[] clusters = new int[n];
        int clusterCount = 0;
        for (int h = 1; h <= n; h++) {
            if (firstStepWithMaxH[h] != -1) {
                clusters[clusterCount++] = dsu.size[dsu.find(firstStepWithMaxH[h])];
            }
        }

        // Сортировка размеров по возрастанию (без коллекций)
        for (int i = 1; i < clusterCount; i++) {
            int key = clusters[i];
            int j = i - 1;
            while (j >= 0 && clusters[j] > key) {
                clusters[j + 1] = clusters[j];
                j--;
            }
            clusters[j + 1] = key;
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < clusterCount; i++) {
            if (i > 0) {
                result.append(" ");
            }
            result.append(clusters[i]);
        }

        System.out.println(result);
    }
}
