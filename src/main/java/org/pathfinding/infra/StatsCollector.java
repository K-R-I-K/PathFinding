package org.pathfinding.infra;

public class StatsCollector {
    private long startTime;
    private long endTime;
    private int visitedNodes;
    private double pathLength;

    public void start() {
        visitedNodes = 0;
        pathLength = 0;
        startTime = System.nanoTime();
    }

    public void end() {
        endTime = System.nanoTime();
    }

    public void addVisitedNodes(int n) { visitedNodes += n; }
    public void setPathLength(double len) { pathLength = len; }

    public long getElapsedMillis() { return (endTime - startTime) / 1_000_000; }
    public int getVisitedNodes() { return visitedNodes; }
    public double getPathLength() { return pathLength; }

    public String report() {
        return String.format("Time: %d ms, Visited: %d, PathLen: %.3f", getElapsedMillis(), visitedNodes, pathLength);
    }
}

