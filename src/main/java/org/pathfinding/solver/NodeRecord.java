package org.pathfinding.solver;

import org.pathfinding.model.Node;

public class NodeRecord {
    Node node;
    double f;
    public NodeRecord(Node node, double f) {
        this.node = node;
        this.f = f;
    }
}