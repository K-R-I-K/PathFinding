package org.pathfinding.heuristic;

import org.pathfinding.model.Node;

public interface Heuristic {
    double estimate(Node a, Node b);
}
