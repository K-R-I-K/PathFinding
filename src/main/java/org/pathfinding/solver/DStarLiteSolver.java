package org.pathfinding.solver;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;
import org.pathfinding.heuristic.Heuristic;

import java.util.*;

/**
 * Simplified D* Lite demonstrator:
 * - supports incremental updates by updating only nodes in the vicinity of changed edges
 * - uses priority queue keyed by min(g, rhs)+heuristic to drive replanning
 *
 * Note: This is an educational implementation suitable for thesis demo, not a production-grade robotic planner.
 */
public class DStarLiteSolver implements ISolver {
    private final Heuristic heuristic;
    private Node sStart, sGoal;
    private final double INF = Double.POSITIVE_INFINITY;

    public DStarLiteSolver(Heuristic heuristic) {
        this.heuristic = heuristic;
    }

    @Override
    public List<Node> findPath(GameGraph graph, Node start, Node goal) {
        // Initialize (LPA*-like)
        graph.clearRuntimeData();
        this.sStart = start;
        this.sGoal = goal;

        // set rhs(goal)=0 and push
        goal.rhs = 0;
        PriorityQueue<NodeKey> open = new PriorityQueue<>(Comparator.comparing(NodeKey::getKey));
        open.add(new NodeKey(goal, calculateKey(goal)));

        while (!open.isEmpty()) {
            NodeKey nk = open.poll();
            Node u = nk.node;
            if (u == start && u.g == u.rhs) break;
            if (u.g > u.rhs) {
                u.g = u.rhs;
                // relax predecessors
                for (Node pred : getPredecessors(graph, u)) {
                    updateVertex(pred, graph, open);
                }
            } else {
                u.g = INF;
                updateVertex(u, graph, open);
                for (Node pred : getPredecessors(graph, u)) updateVertex(pred, graph, open);
            }
        }

        // reconstruct path
        return reconstructPath(start, goal);
    }

    // When an edge weight changes (or obstacle appears), call this method to update graph locally
    public void notifyEdgeChanged(GameGraph graph, Node u, Node v, double newWeight) {
        // update weight in adjacency list
        if (u.getNeighbors().containsKey(v)) {
            u.getNeighbors().put(v, newWeight);
        }
        // local affected region: neighbours within 3 hops (configurable)
        Set<Node> affected = bfsRegion(graph, u, 3);
        // mark rhs of affected nodes as INF to force recalculation (simplified)
        for (Node n : affected) n.rhs = Double.POSITIVE_INFINITY;
        // replan: call findPath with same start/goal (or implement incremental update more efficiently)
    }

    private void updateVertex(Node u, GameGraph graph, PriorityQueue<NodeKey> open) {
        if (u != sGoal) {
            double minRhs = INF;
            Node argmin = null;
            for (var e : u.getNeighbors().entrySet()) {
                Node s = e.getKey();
                double w = e.getValue();
                double cost_u_to_s = s.isWalkable() ? w : INF;

                double candidate = s.g + cost_u_to_s;

                if (candidate < minRhs) { minRhs = candidate; argmin = s; }
            }
            u.rhs = minRhs;
            u.parent = argmin;
        }
        // update open list
        // remove existing entry of u: naive approach - rebuild PQ when needed (simplified)
        open.removeIf(k -> k.node == u);
        if (u.g != u.rhs) {
            open.add(new NodeKey(u, calculateKey(u)));
        }
    }

    private double calculateKey(Node u) {
        // simplified key: min(g, rhs) + heuristic to start
        double val = Math.min(u.g, u.rhs);
        return val + heuristic.estimate(u, sStart);
    }

    private Set<Node> getPredecessors(GameGraph graph, Node u) {
        Set<Node> preds = new HashSet<>();
        for (Node n : graph.getNodes()) {
            if (n.getNeighbors().containsKey(u)) preds.add(n);
        }
        return preds;
    }

    private Set<Node> bfsRegion(GameGraph graph, Node start, int depth) {
        Set<Node> visited = new HashSet<>();
        Queue<NodeDepth> q = new LinkedList<>();
        q.add(new NodeDepth(start, 0));
        visited.add(start);
        while (!q.isEmpty()) {
            NodeDepth nd = q.poll();
            if (nd.depth >= depth) continue;
            for (var e : nd.node.getNeighbors().entrySet()) {
                Node nb = e.getKey();
                if (visited.add(nb)) q.add(new NodeDepth(nb, nd.depth + 1));
            }
        }
        return visited;
    }

    private List<Node> reconstructPath(Node start, Node goal) {
        // follow parent pointers from start to goal (since rhs propagated)
        List<Node> path = new ArrayList<>();
        Node cur = start;
        // choose successors by picking neighbor with min (g + weight)
        while (cur != null && cur != goal) {
            path.add(cur);
            Node next = null;
            double best = Double.POSITIVE_INFINITY;
            for (var e : cur.getNeighbors().entrySet()) {
                Node nb = e.getKey();
                double w = e.getValue();
                double cost_cur_to_nb = nb.isWalkable() ? w : INF;
                double val = nb.g + cost_cur_to_nb;

                if (val < best) { best = val; next = nb; }
            }
            if (next == null) break;
            cur = next;
            if (path.size() > 10000) break; // safety
        }
        if (cur == goal) path.add(goal);
        return path;
    }

    private static class NodeKey {
        final Node node;
        final double key;
        NodeKey(Node n, double key) { this.node = n; this.key = key; }
        double getKey() { return key; }
    }

    private static class NodeDepth {
        Node node; int depth;
        NodeDepth(Node node, int depth) { this.node = node; this.depth = depth; }
    }
}