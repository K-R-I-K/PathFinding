package org.pathfinding.model;

import java.util.*;

public class Node {
    private final String id;
    private final int x, y;
    private boolean walkable = true;
    private Map<Node, Double> neighbors = new HashMap<>();

    // runtime fields
    public double g = Double.POSITIVE_INFINITY;
    public double rhs = Double.POSITIVE_INFINITY; // for D* Lite
    public Node parent = null;

    public boolean isVisited = false; // Чи був вузол витягнутий з PriorityQueue (Closed Set)
    public boolean isInOpenSet = false; // Чи знаходиться вузол зараз у PriorityQueue (Open Set)

    public Node(String id, int x, int y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public String getId() { return id; }
    public int getX() { return x; }
    public int getY() { return y; }

    public boolean isWalkable() { return walkable; }
    public void setWalkable(boolean walkable) { this.walkable = walkable; }

    public Map<Node, Double> getNeighbors() { return neighbors; }

    public void addNeighbor(Node to, double weight) {
        neighbors.put(to, weight);
    }

    public void removeNeighbor(Node to) {
        neighbors.remove(to);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Node node = (Node) o;
        // Вузли ідентичні, якщо їхні ID та координати співпадають
        return x == node.x && y == node.y && Objects.equals(id, node.id);
    }

    @Override
    public int hashCode() {
        // Хеш-код генерується з унікальних полів
        return Objects.hash(id, x, y);
    }

    @Override
    public String toString() {
        return id + "(" + x + "," + y + ")";
    }
}
