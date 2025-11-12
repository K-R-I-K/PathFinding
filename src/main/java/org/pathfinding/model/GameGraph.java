package org.pathfinding.model;

import java.util.*;

public class GameGraph {
    private final Map<String, Node> nodes = new HashMap<>();

    private String id;

    public GameGraph(String id) {
        this.id = id;
    }

    public GameGraph() {
        this.id = "DefaultGraph";
    }

    public String getId() {
        return id;
    }

    public Node addNode(String id, int x, int y) {
        Node n = new Node(id, x, y);
        nodes.put(id, n);
        return n;
    }

    public Node getNode(String id) { return nodes.get(id); }
    public Collection<Node> getNodes() { return nodes.values(); }

    public void addUndirectedEdge(Node a, Node b, double weight) {
        a.addNeighbor(b, weight);
        b.addNeighbor(a, weight);
    }

    public void addDirectedEdge(Node a, Node b, double weight) {
        a.addNeighbor(b, weight);
    }

    public void removeNode(Node n) {
        nodes.remove(n.getId());
        for (Node other : nodes.values()) other.removeNeighbor(n);
    }

    public void clearRuntimeData() {
        for (Node n : nodes.values()) {
            n.g = Double.POSITIVE_INFINITY;
            n.rhs = Double.POSITIVE_INFINITY;
            n.parent = null;
        }
    }
}
