package org.pathfinding.solver;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;

import java.util.ArrayList;
import java.util.List;

public class BellmanFordSolver implements ISolver {
    @Override
    public List<Node> findPath(GameGraph graph, Node start, Node goal) {
        graph.clearRuntimeData();
        List<Edge> edges = new ArrayList<>();
        for (Node u : graph.getNodes()) {
            for (var e : u.getNeighbors().entrySet()) {
                edges.add(new Edge(u, e.getKey(), e.getValue()));
            }
        }
        start.g = 0;
        int V = graph.getNodes().size();
        for (int i = 0; i < V - 1; i++) {
            boolean updated = false;
            for (Edge e : edges) {
                if (!e.getFrom().isWalkable() || !e.getTo().isWalkable()) continue;
                if (e.getFrom().g + e.getWeight() < e.getTo().g) {
                    e.getTo().g = e.getFrom().g + e.getWeight();
                    e.getTo().parent = e.getFrom();
                    updated = true;
                }
            }
            if (!updated) break;
        }
        // Note: negative cycle detection omitted for brevity
        return reconstructPath(goal);
    }

    private List<Node> reconstructPath(Node goal) {
        List<Node> path = new ArrayList<>();
        for (Node cur = goal; cur != null && cur.parent != cur; cur = cur.parent) {
            path.add(cur);
        }
        java.util.Collections.reverse(path);
        return path;
    }

    // Simple inner Edge wrapper for Bellman-Ford
    private static class Edge {
        private final Node from, to;
        private final double weight;
        Edge(Node f, Node t, double w) { from = f; to = t; weight = w; }
        public Node getFrom() { return from; }
        public Node getTo() { return to; }
        public double getWeight() { return weight; }
    }
}
