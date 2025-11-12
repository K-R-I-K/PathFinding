package org.pathfinding.infra;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;

import java.util.Random;

/**
 * Simple grid generator and random obstacle placement.
 * Can be extended to polygonal or other generators.
 */
public class MapGenerator {
    private final Random rnd = new Random();

    public GameGraph generateGrid(int width, int height, double obstacleProbability) {
        GameGraph g = new GameGraph();
        Node[][] grid = new Node[width][height];
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                grid[x][y] = g.addNode("N_" + x + "_" + y, x, y);

        // connect 4-neighbors
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Node n = grid[x][y];
                if (x + 1 < width) g.addUndirectedEdge(n, grid[x+1][y], 1.0);
                if (y + 1 < height) g.addUndirectedEdge(n, grid[x][y+1], 1.0);
            }
        }

        // obstacles
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (rnd.nextDouble() < obstacleProbability) {
                    if(x == 0 && y == 0) continue;
                    if(x == width - 1 && y == height - 1) continue;
                    grid[x][y].setWalkable(false);
                }
            }
        }

        /*grid[1][0].setWalkable(false);
        grid[2][1].setWalkable(false);*/

        return g;
    }

    public GameGraph generateMazeLike(int width, int height) {
        // placeholder: simple sparse obstacles for demo
        return generateGrid(width, height, 0.18);
    }

    public void addDynamicObstacle(GameGraph g, int x, int y) {
        Node n = g.getNode("N_" + x + "_" + y);
        if (n != null) n.setWalkable(false);
    }
}
