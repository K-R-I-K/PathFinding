package org.pathfinding.infra;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;
import org.pathfinding.solver.ISolver;

import java.util.List;

public class AlgorithmRunner {
    private final StatsCollector stats = new StatsCollector();

    public List<Node> run(ISolver solver, GameGraph graph, Node start, Node goal) {
        stats.start();
        List<Node> path = solver.findPath(graph, start, goal);
        stats.end();
        stats.setPathLength(computePathLength(path));
        // visited nodes count: estimate as number of nodes with finite g
        int visited = 0;
        for (Node n : graph.getNodes()) if (n.g < Double.POSITIVE_INFINITY) visited++;
        stats.addVisitedNodes(visited);
        System.out.println("Solver: " + solver.getClass().getSimpleName() + " -> " + stats.report());
        return path;
    }

    private double computePathLength(List<Node> path) {
        if (path == null || path.size() < 2) return 0;
        double len = 0;
        for (int i = 1; i < path.size(); i++) {
            Node a = path.get(i - 1), b = path.get(i);
            len += Math.hypot(a.getX() - b.getX(), a.getY() - b.getY());
        }
        return len;
    }
}
