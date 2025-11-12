package org.pathfinding.solver;

import org.pathfinding.heuristic.Heuristic;
import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;
import org.pathfinding.ui.StepType;
import org.pathfinding.ui.VisualState;

import java.util.*;

public class JPSSolver implements ISolver {
    private final Heuristic heuristic;
    private final List<VisualState> visualizationLog = new ArrayList<>();
    private final double INF = Double.POSITIVE_INFINITY;

    // Внутрішній клас NodeRecord, скопійований з AStarSolver
    private static class NodeRecord {
        Node node;
        double f;
        NodeRecord(Node node, double f) {
            this.node = node;
            this.f = f;
        }
    }

    public JPSSolver(Heuristic heuristic) {
        this.heuristic = heuristic;
    }

    @Override
    public List<Node> findPath(GameGraph graph, Node start, Node goal) {
        this.visualizationLog.clear();
        return runJPS(graph, start, goal, false);
    }

    public List<VisualState> getVisualizationLog() {
        return this.visualizationLog;
    }

    // --- JPS CORE LOGIC ---
    private List<Node> runJPS(GameGraph graph, Node start, Node goal, boolean isAbstract) {
        for (Node n : graph.getNodes()) { n.g = INF; n.parent = null; }
        start.g = 0.0;

        PriorityQueue<NodeRecord> open = new PriorityQueue<>(
                Comparator.comparingDouble(nr -> nr.f)
        );
        open.add(new NodeRecord(start, heuristic.estimate(start, goal)));

        while (!open.isEmpty()) {
            NodeRecord curRec = open.poll();
            Node current = curRec.node;

            Map<Node, StepType> currentUpdates = new HashMap<>();
            Map<Node, Double> currentFScores = new HashMap<>();
            currentUpdates.put(current, StepType.VISITED);

            if (curRec.f > current.g + heuristic.estimate(current, goal)) continue;
            if (current == goal) return reconstructPath(goal);

            // ВИКЛИК JPS: Генеруємо тільки точки стрибка
            Map<Node, Double> jumpPoints = getJPSSuccessors(current, graph, goal);

            for (var entry : jumpPoints.entrySet()) {
                Node jumpPoint = entry.getKey();
                double weight = entry.getValue();

                double tentativeG = current.g + weight;

                if (tentativeG < jumpPoint.g) {
                    jumpPoint.parent = current;
                    jumpPoint.g = tentativeG;
                    double f = tentativeG + heuristic.estimate(jumpPoint, goal);
                    currentUpdates.put(jumpPoint, StepType.OPEN);
                    open.add(new NodeRecord(jumpPoint, f));
                    currentFScores.put(jumpPoint, f);
                }
            }
            if (!isAbstract) {
                this.visualizationLog.add(new VisualState(currentUpdates, current.g, current, currentFScores));
            }
        }
        return List.of();
    }

    // --- JPS ДОПОМІЖНІ МЕТОДИ (скопійовані з AStarSolver і адаптовані) ---

    private Map<Node, Double> getJPSSuccessors(Node current, GameGraph graph, Node goal) {
        // ... (логіка, як у попередній відповіді) ...
        Map<Node, Double> successors = new HashMap<>();
        int[][] directions = { {1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1} };

        for (int[] dir : directions) {
            Node jumpPoint = jump(current, dir[0], dir[1], graph, goal);
            if (jumpPoint != null) {
                double dx = Math.abs(current.getX() - jumpPoint.getX());
                double dy = Math.abs(current.getY() - jumpPoint.getY());
                double cost = Math.hypot(dx, dy);
                successors.put(jumpPoint, cost);
            }
        }
        return successors;
    }

    private Node jump(Node node, int dx, int dy, GameGraph graph, Node goal) {
        // ... (логіка jump) ...
        if (node == null) return null;

        int x = node.getX() + dx;
        int y = node.getY() + dy;

        Node nextNode = getNodeAt(x, y, graph);
        if (nextNode == null || !nextNode.isWalkable()) return null;

        if (nextNode == goal) return nextNode;

        if (hasForcedNeighbor(nextNode, dx, dy, graph)) return nextNode;

        if (dx != 0 && dy != 0) {
            if (jump(nextNode, dx, 0, graph, goal) != null || jump(nextNode, 0, dy, graph, goal) != null) {
                return nextNode;
            }
        }

        return jump(nextNode, dx, dy, graph, goal);
    }

    private boolean hasForcedNeighbor(Node node, int dx, int dy, GameGraph graph) {
        // ... (логіка hasForcedNeighbor) ...
        int x = node.getX(), y = node.getY();

        if (dx == 0 || dy == 0) { // Вертикальні/Горизонтальні
            int perpendicularDx = (dx == 0) ? 1 : 0;
            int perpendicularDy = (dy == 0) ? 1 : 0;

            for (int i = -1; i <= 1; i += 2) {
                Node blocker = getNodeAt(x + i * perpendicularDx, y + i * perpendicularDy, graph);
                Node forced = getNodeAt(x + dx + i * perpendicularDx, y + dy + i * perpendicularDy, graph);

                if (blocker != null && !blocker.isWalkable() && forced != null && forced.isWalkable()) {
                    return true;
                }
            }
        } else { // Діагональні
            if (getNodeAt(x + dx, y, graph) != null && getNodeAt(x + dx, y, graph).isWalkable() &&
                    getNodeAt(x + dx, y - dy, graph) != null && !getNodeAt(x + dx, y - dy, graph).isWalkable()) return true;

            if (getNodeAt(x, y + dy, graph) != null && getNodeAt(x, y + dy, graph).isWalkable() &&
                    getNodeAt(x - dx, y + dy, graph) != null && !getNodeAt(x - dx, y + dy, graph).isWalkable()) return true;
        }
        return false;
    }

    private Node getNodeAt(int x, int y, GameGraph graph) {
        for (Node n : graph.getNodes()) {
            if (n.getX() == x && n.getY() == y) return n;
        }
        return null;
    }

    private List<Node> reconstructPath(Node goal) {
        List<Node> path = new ArrayList<>();
        Node cur = goal;

        while (cur != null) {
            path.add(cur);
            if (cur.parent == null) break;
            if (cur.parent == cur) break;

            cur = cur.parent;
        }

        Collections.reverse(path);
        return path;
    }
}