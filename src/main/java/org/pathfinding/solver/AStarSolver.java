package org.pathfinding.solver;

import org.pathfinding.heuristic.Heuristic;
import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;
import org.pathfinding.ui.StepType;
import org.pathfinding.ui.VisualState;

import java.util.*;

public class AStarSolver implements ISolver {
    private final Heuristic heuristic;
    private final boolean hierarchical;
    private final int clusterSize;

    // ЗМІНА: Зробіть лог нестатичним (полем екземпляра)
    public  List<VisualState> visualizationLog = new ArrayList<>();

    // Новий метод для повернення логу (викликається runner'ом)
    public List<VisualState> getVisualizationLog() {
        return this.visualizationLog;
    }

    // Новий метод для очищення (викликається перед запуском)
    public void clearLog() {
        this.visualizationLog = new ArrayList<>();
    }

    public AStarSolver(Heuristic heuristic) {
        this(heuristic, false, 16);
    }

    public AStarSolver(Heuristic heuristic, boolean hierarchical, int clusterSize) {
        this.heuristic = heuristic;
        this.hierarchical = hierarchical;
        this.clusterSize = Math.max(4, clusterSize);
    }

    @Override
    public List<Node> findPath(GameGraph graph, Node start, Node goal) {
        this.clearLog();
        if (hierarchical) {
            return hierarchicalAStar(graph, start, goal);
        }
        // Виклик classicAStar для основного графа (isAbstract = false)
        return classicAStar(graph, start, goal, false);
    }

    private boolean needsHierarchical(GameGraph graph, Node start, Node goal) {
        return graph.getNodes().size() > 1000;
    }

    // Змінена сигнатура для логування абстрактного рівня
    private List<Node> classicAStar(GameGraph graph, Node start, Node goal, boolean isAbstract) {
        // 1. КРИТИЧНЕ ВИПРАВЛЕННЯ: Явна ініціалізація g та parent
        for (Node n : graph.getNodes()) {
            n.g = Double.POSITIVE_INFINITY;
            n.parent = null;
        }

        start.g = 0.0;

        PriorityQueue<NodeRecord> open = new PriorityQueue<>(
                Comparator.comparingDouble(nr -> nr.f)
        );
        double startF = 0.0 + heuristic.estimate(start, goal);
        //System.out.println("S " + startF);
        open.add(new NodeRecord(start, startF));

        while (!open.isEmpty()) {
            NodeRecord curRec = open.poll();
            Node current = curRec.node;

            // --- Логіка логування стану ---

            Map<Node, StepType> currentUpdates = new HashMap<>();
            Map<Node, Double> currentFScores = new HashMap<>();

            currentUpdates.put(current, StepType.VISITED);

            // --- Кінець логіки логування ---

            // Логування для діагностики абстрактного рівня
            if (isAbstract) {
                //System.out.println("ABS A*: Processing " + current.getId() + " with F=" + curRec.f);
            }

            // 2. КРИТИЧНЕ ВИПРАВЛЕННЯ: Ігнорування застарілих записів у черзі
            if (curRec.f > current.g + heuristic.estimate(current, goal)) {
                continue;
            }

            if (current == goal) {
                return reconstructPath(goal);
            }

            // Релаксація
            for (var e : current.getNeighbors().entrySet()) {
                Node neighbor = e.getKey();
                double weight = e.getValue();

                if (!neighbor.isWalkable()) continue;

                double tentativeG = current.g + weight;

                if (tentativeG < neighbor.g) {
                    neighbor.parent = current;
                    neighbor.g = tentativeG;
                    double f = tentativeG + heuristic.estimate(neighbor, goal);
                    //System.out.println("N " + heuristic.estimate(neighbor, goal));
                    currentUpdates.put(neighbor, StepType.OPEN); // Новий/Оновлений вузол у черзі
                    open.add(new NodeRecord(neighbor, f));
                    currentFScores.put(neighbor, f);
                }
            }
            visualizationLog.add(new VisualState(currentUpdates, current.g, current, currentFScores));
        }
        return List.of();
    }

    private List<Node> hierarchicalAStar(GameGraph graph, Node start, Node goal) {
        var abstractGraph = buildAbstractGraph(graph);
        Node absStart = findClusterNode(abstractGraph, start);
        Node absGoal = findClusterNode(abstractGraph, goal);

        // Діагностичне логування
        /*System.out.println("--- HPA* Info ---");
        System.out.println("Start Node: " + start.getId() + " -> Start Cluster: " + (absStart != null ? absStart.getId() : "NULL"));
        System.out.println("Goal Node: " + goal.getId() + " -> Goal Cluster: " + (absGoal != null ? absGoal.getId() : "NULL"));
        System.out.println("Abstract Nodes: " + abstractGraph.getNodes().size());
        System.out.println("-----------------");*/

        if (absStart == null || absGoal == null) return List.of();

        AStarSolver absSolver = new AStarSolver(heuristic, false, clusterSize);
        // Виклик для абстрактного графа (isAbstract = TRUE)
        List<Node> absPath = absSolver.classicAStar(abstractGraph, absStart, absGoal, true);

        this.visualizationLog = absSolver.getVisualizationLog();

        if (absPath.isEmpty()) {
            //System.err.println("!!! HPA* FAILED: Abstract path not found between " + absStart.getId() + " and " + absGoal.getId());
            return List.of();
        }

        List<Node> finalPath = new ArrayList<>();
        Node cur = start;

        // Рафінування: ітерація починається з другого елемента (наступний кластер)
        for (int i = 1; i < absPath.size(); i++) {
            Node nextClusterCenter = absPath.get(i);

            Node localGoal = findNearestInCluster(graph, nextClusterCenter, cur);

            //System.out.println("HPA* Refine: From " + cur.getId() + " To Cluster " + nextClusterCenter.getId() + " (Goal: " + localGoal.getId() + ")");
            // Локальний A* (isAbstract = FALSE)
            List<Node> local = classicAStar(graph, cur, localGoal, false);

            if (local.isEmpty()) {
                //System.err.println("!!! HPA* FAILED: Local path not found in segment " + i + "!");
                return List.of();
            }

            // 3. КОРЕКТНЕ СКЛЕЮВАННЯ ШЛЯХІВ
            if (!finalPath.isEmpty() && local.size() > 0) {
                local.remove(0); // Видаляємо дублікат cur
            }

            finalPath.addAll(local);
            cur = finalPath.get(finalPath.size() - 1);
        }

        // Кінцеве рафінування
        //System.out.println("HPA* Refine: Final segment from " + cur.getId() + " To Final Goal " + goal.getId());
        List<Node> tail = classicAStar(graph, cur, goal, false);

        if (tail.isEmpty()) {
            //System.err.println("!!! HPA* FAILED: Final tail path not found!");
            return List.of();
        }

        if (tail.size() > 0 && !finalPath.isEmpty()) {
            tail.remove(0); // Видаляємо дублікат cur
        }
        finalPath.addAll(tail);

        return smoothPath(finalPath);
    }

    private GameGraph buildAbstractGraph(GameGraph graph) {
        GameGraph abs = new GameGraph();
        Map<String, Node> centers = new HashMap<>();

        // 1. Створення абстрактних вузлів (центрів)
        // Ця частина має створювати центри для УСІХ кластерів, незалежно від прохідності.
        for (Node n : graph.getNodes()) {
            int cx = n.getX() / clusterSize;
            int cy = n.getY() / clusterSize;
            String cid = "C_" + cx + "_" + cy;

            centers.computeIfAbsent(cid, k ->
                    abs.addNode(k, cx * clusterSize + clusterSize/2, cy * clusterSize + clusterSize/2)
            );
        }

        // 2. З'єднання абстрактних вузлів
        for (Node n : graph.getNodes()) {
            // Якщо n нехідний, ми можемо його пропустити, але його центр вже існує в centers
            if (!n.isWalkable()) continue;

            int cx = n.getX() / clusterSize;
            int cy = n.getY() / clusterSize;
            String cid = "C_" + cx + "_" + cy;

            // Тут center НЕ має бути null, бо він був створений у циклі 1.
            Node center = centers.get(cid);

            // ДОДАННЯ КРИТИЧНОЇ ПЕРЕВІРКИ: Якщо центр чомусь відсутній, пропустити.
            if (center == null) continue; // Це запобігає NPE

            for (var e : n.getNeighbors().entrySet()) {
                Node m = e.getKey();

                if (!m.isWalkable()) continue;

                int mcx = m.getX() / clusterSize;
                int mcy = m.getY() / clusterSize;
                String mid = "C_" + mcx + "_" + mcy;

                if (!cid.equals(mid)) {
                    Node other = centers.get(mid);

                    // Також перевіряємо сусідній центр, якщо він може бути null (малоймовірно)
                    if (other == null) continue;

                    double abstractWeight = Math.hypot(center.getX() - other.getX(), center.getY() - other.getY());

                    if (center.getNeighbors().getOrDefault(other, Double.POSITIVE_INFINITY) > abstractWeight) {
                        center.addNeighbor(other, abstractWeight);
                    }
                }
            }
        }
        return abs;
    }

    private Node findClusterNode(GameGraph abs, Node original) {
        int cx = original.getX() / clusterSize;
        int cy = original.getY() / clusterSize;
        String cid = "C_" + cx + "_" + cy;
        return abs.getNode(cid);
    }

    private Node findNearestInCluster(GameGraph graph, Node clusterCenter, Node from) {
        int cx = clusterCenter.getX() / clusterSize;
        int cy = clusterCenter.getY() / clusterSize;
        Node best = null;
        double bestD = Double.POSITIVE_INFINITY;
        for (Node n : graph.getNodes()) {
            // Перевіряємо, чи вузол знаходиться в потрібному кластері ТА є хідним
            if (n.getX() / clusterSize == cx && n.getY() / clusterSize == cy && n.isWalkable()) {
                double d = Math.hypot(n.getX() - from.getX(), n.getY() - from.getY());
                if (d < bestD) { bestD = d; best = n; }
            }
        }
        return best != null ? best : from;
    }

    // 6. БЕЗПЕЧНИЙ МЕТОД: Коректно відновлює шлях
    private List<Node> reconstructPath(Node goal) {
        List<Node> path = new ArrayList<>();
        Node cur = goal;

        while (cur != null) {
            path.add(cur);
            // Зупинка: досягнуто стартового вузла (parent == null)
            if (cur.parent == null) break;

            // Захист від можливих циклів
            if (cur.parent == cur) break;

            cur = cur.parent;
        }

        Collections.reverse(path);
        return path;
    }

    private static class NodeRecord {
        Node node;
        double f;
        NodeRecord(Node node, double f) { this.node = node; this.f = f; }
        // Порівняння за f-score для PriorityQueue
    }

    private List<Node> smoothPath(List<Node> path) {
        if (path == null || path.size() < 3) {
            return path;
        }

        // Використовуємо індекс для ітерації та ListIterator для безпечного видалення
        LinkedList<Node> simplifiedPath = new LinkedList<>(path);

        int i = 0;
        while (i < simplifiedPath.size() - 2) {
            Node current = simplifiedPath.get(i);
            Node next = simplifiedPath.get(i + 1);
            Node nextNext = simplifiedPath.get(i + 2);

            // 1. Усунення N_A -> N_B -> N_A (найпростіший відкат)
            if (current == nextNext) {
                // Знайдено патерн N1 -> N2 -> N1.
                // Видаляємо N2 та N1, повертаємося до вузла, що передував N1.

                // Якщо N1 — це не стартовий вузол, і це не перший елемент спрощеного шляху,
                // ми видаляємо обидва елементи (N1 та N2) і повертаємося на один крок назад.

                // Простіше: Видаляємо обидва "повернення" (N2 та N1) і продовжуємо з того місця,
                // де N1 був доданий.

                // Оскільки ми працюємо зі списком, видалення за індексом змінює розмір.
                simplifiedPath.remove(i + 1); // Видаляємо N2
                simplifiedPath.remove(i);     // Видаляємо N1

                // Після видалення ми повинні перевірити новий вузол на позиції i
                // Якщо ми не на початку, повертаємося на один крок назад для перевірки
                if (i > 0) {
                    i--;
                }
                continue;
            }

            // 2. Усунення Надлишкових Кроків на Прямій (N_A -> N_B -> N_C, де N_B не потрібен)
            // Цей крок є агресивнішим і усуває м'які зигзаги.

            // Якщо N_A та N_C (current та nextNext) є СУСІДАМИ, то N_B (next) надлишковий.
            // Це усуває патерн N_A -> N_B -> N_C, де N_A і N_C мають зв'язок.
            // Наприклад: (0,0) -> (1,0) -> (1,1) (тут (1,0) потрібен)
            // Наприклад: (0,0) -> (1,0) -> (0,0) (відкат - оброблено вище)

            // Якщо N_B (next) є сусідом N_C (nextNext), але current не є сусідом nextNext,
            // це складний випадок, але він може бути усунений.

            // Для простоти: якщо вузол N_i є на одній лінії з N_{i-1} та N_{i+1}, він надлишковий.

            // Оскільки у нас немає функції Line of Sight, ми не можемо агресивно спрощувати.
            // Залишаємо лише перевірку на відкат і продовжуємо ітерацію.
            i++;
        }

        return new ArrayList<>(simplifiedPath);
    }
}