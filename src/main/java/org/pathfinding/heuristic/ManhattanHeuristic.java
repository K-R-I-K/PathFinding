package org.pathfinding.heuristic;

import org.pathfinding.model.Node;

public class ManhattanHeuristic implements Heuristic {
    @Override
    public double estimate(Node a, Node b) {
        // Абсолютна різниця по X + Абсолютна різниця по Y
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }
}
