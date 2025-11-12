package org.pathfinding.ui;

import org.pathfinding.model.Node;

import java.util.Map;

public class VisualState {
    public final Map<Node, StepType> updatedNodes;
    public final double pathLength;
    public final Node processingNode;
    public final Map<Node, Double> fScores; // <-- НОВЕ ПОЛЕ

    public VisualState(Map<Node, StepType> updatedNodes, double pathLength, Node processingNode, Map<Node, Double> fScores) {
        this.updatedNodes = updatedNodes;
        this.pathLength = pathLength;
        this.processingNode = processingNode;
        this.fScores = fScores; // <-- ІНІЦІАЛІЗАЦІЯ
    }
}