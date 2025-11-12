package org.pathfinding.solver;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;

import java.util.*;

public class DijkstraSolver implements ISolver {
    @Override
    public List<Node> findPath(GameGraph graph, Node start, Node goal) {
        graph.clearRuntimeData();
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(n -> n.g));
        start.g = 0;
        pq.add(start);

        while (!pq.isEmpty()) {
            Node u = pq.poll();
            if (u == goal) break;
            for (Map.Entry<Node, Double> e : u.getNeighbors().entrySet()) {
                Node v = e.getKey();
                double w = e.getValue();
                if (!v.isWalkable()) continue;
                double alt = u.g + w;
                if (alt < v.g) {
                    v.g = alt;
                    v.parent = u;
                    pq.remove(v);
                    pq.add(v);
                }
            }
        }
        return reconstructPath(goal);
    }

    private List<Node> reconstructPath(Node goal) {
        List<Node> path = new ArrayList<>();
        for (Node cur = goal; cur != null && cur.parent != cur; cur = cur.parent) {
            path.add(cur);
        }
        Collections.reverse(path);
        return path;
    }
}
