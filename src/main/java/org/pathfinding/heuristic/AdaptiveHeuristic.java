package org.pathfinding.heuristic;

import org.pathfinding.model.Node;

public class AdaptiveHeuristic implements Heuristic {
    private final Heuristic base;
    // density factor parameter (0..1), higher -> reduces heuristic in dense areas
    private final double densityFactor;

    public AdaptiveHeuristic(Heuristic base, double densityFactor) {
        this.base = base;
        this.densityFactor = Math.max(0.0, Math.min(1.0, densityFactor));
    }

    @Override
    public double estimate(Node a, Node b) {
        double h = base.estimate(a, b);
        return h * (1.0 + densityFactor);
    }
}
