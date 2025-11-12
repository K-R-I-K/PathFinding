package org.pathfinding.solver;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;

import java.util.List;

public interface ISolver {
    List<Node> findPath(GameGraph graph, Node start, Node goal);
}

