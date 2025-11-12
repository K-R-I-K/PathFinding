package org.pathfinding.heuristic;

import org.pathfinding.model.Node;

public class EuclideanHeuristic implements Heuristic {
    @Override
    public double estimate(Node a, Node b) {
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        return Math.hypot(dx, dy);
        //return dx + dy;
    }
}
