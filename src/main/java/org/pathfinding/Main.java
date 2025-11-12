package org.pathfinding;

import org.pathfinding.heuristic.AdaptiveHeuristic;
import org.pathfinding.heuristic.EuclideanHeuristic;
import org.pathfinding.heuristic.ManhattanHeuristic;
import org.pathfinding.infra.AlgorithmRunner;
import org.pathfinding.infra.MapGenerator;
import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;
import org.pathfinding.solver.AStarSolver;
import org.pathfinding.solver.DijkstraSolver;
import org.pathfinding.solver.JPSSolver;
import org.pathfinding.ui.MainVisualizerApp;
import org.pathfinding.ui.VisualizerWindow;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        int clusterSize = 0;
        MapGenerator gen = new MapGenerator();
        GameGraph g = gen.generateGrid(25, 25, 0.15);

        Node start = g.getNode("N_0_0");
        Node goal = g.getNode("N_24_24");

        AlgorithmRunner runner = new AlgorithmRunner();

        System.out.println("Running Dijkstra...");
        List<Node> pathDij = runner.run(new DijkstraSolver(), g, start, goal);

        /*System.out.println("Running Bellman-Ford...");
        List<Node> pathBF = runner.run(new BellmanFordSolver(), g, start, goal);*/

        System.out.println("Running A*");
        var aStar = new AStarSolver(new AdaptiveHeuristic(new ManhattanHeuristic(), 0), false, clusterSize);
        List<Node> pathA = runner.run(aStar, g, start, goal);

        System.out.println("Running A* W");
        var aStarW = new AStarSolver(new AdaptiveHeuristic(new ManhattanHeuristic(), 0.5), false, clusterSize);
        List<Node> pathAW = runner.run(aStarW, g, start, goal);

        System.out.println("Running A* JPS");
        JPSSolver jpsSolver = new JPSSolver(new EuclideanHeuristic());
        List<Node> pathAJPS = runner.run(jpsSolver, g, start, goal);

        /*System.out.println("Running A* (adaptive heuristic)...");
        var aStarAdapt = new AStarSolver(new ManhattanHeuristic(), true, clusterSize);
        List<Node> pathAAdapt = runner.run(aStarAdapt, g, start, goal);*/

        /*System.out.println("Running D* Lite (simplified)...");
        var dstar = new DStarLiteSolver(new EuclideanHeuristic());
        List<Node> pathDStar = runner.run(dstar, g, start, goal);*/

        /*for (int i = 0; i < 40; i++) {
            for (int j = 0; j < 25; j++) {
                System.out.print(g.getNode("N_"  + i + "_" + j));
            }
            System.out.print("\n");
        }*/

        MainVisualizerApp.registerVisualization(
                "1. Classic A*",
                g, start, goal, aStar.getVisualizationLog(), pathA, clusterSize
        );
        MainVisualizerApp.registerVisualization(
                "1. A* W",
                g, start, goal, aStarW.getVisualizationLog(), pathAW, clusterSize
        );
        MainVisualizerApp.registerVisualization(
                "1. A* JPS",
                g, start, goal, jpsSolver.getVisualizationLog(), pathAJPS, clusterSize
        );

        MainVisualizerApp.launchVisualizations();
        //VisualizerApp.show(g, pathDij);
        //VisualizerApp.show(g, pathBF);
        //VisualizerApp.show(g, start, goal, aStar.visualizationLog, pathA, clusterSize);
        //VisualizerApp.show(g, start, goal, aStarAdapt.visualizationLog, pathAAdapt, clusterSize);
        //VisualizerApp.show(g, pathDStar);
    }
}
