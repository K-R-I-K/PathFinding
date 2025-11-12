package org.pathfinding.ui;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.*;

public class VisualizerWindow {
    private final GameGraph graph;
    private final List<Node> finalPath;
    private final List<VisualState> visualizationLog;
    private final Node startNode, goalNode;
    private final String title;
    private final int clusterSize;
    private final int cellSize = 35;

    // --- Поля для анімації ---
    private int currentFrame = 0;
    private final long FRAME_DELAY_NS = 20_000_000;
    private long lastUpdate = 0;

    private final double windowX;
    private final double windowY;

    private Map<Node, StepType> nodeStatusMap;
    private Map<Node, Double> nodeFScores;

    // --- КОНСТРУКТОР ---
    public VisualizerWindow(String title, GameGraph g, Node start, Node goal, List<VisualState> log, List<Node> finalPath, int clusterSize, int x, int y) {
        this.title = title;
        this.graph = g;
        this.startNode = start;
        this.goalNode = goal;
        // Копіювання логу для безпеки, якщо він модифікується
        this.visualizationLog = new ArrayList<>(log);
        this.finalPath = finalPath;
        this.clusterSize = clusterSize;
        this.windowX = x;
        this.windowY = y;

    }

    // --- ОСНОВНИЙ МЕТОД ЗАПУСКУ ВІКНА ---
    public void show() {
        // Ініціалізація внутрішніх структур
        nodeStatusMap = new HashMap<>();
        nodeFScores = new HashMap<>();

        for (Node n : graph.getNodes()) {
            if (!n.isWalkable()) {
                nodeStatusMap.put(n, StepType.VISITED);
            }
        }

        int maxX = 0, maxY = 0;
        for (Node n : graph.getNodes()) {
            if (n.getX() > maxX) maxX = n.getX();
            if (n.getY() > maxY) maxY = n.getY();
        }

        final double CANVAS_WIDTH = (maxX + 1) * cellSize + 10;
        final double CANVAS_HEIGHT = (maxY + 1) * cellSize + 25;

        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Stage primaryStage = new Stage(); // Створення нового вікна
        primaryStage.setX(this.windowX);
        primaryStage.setY(this.windowY);

        // ----------------- ОСНОВНИЙ ТАЙМЕР АНІМАЦІЇ -----------------
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastUpdate >= FRAME_DELAY_NS) {
                    if (currentFrame < visualizationLog.size()) {

                        updateAndDrawFrame(gc, currentFrame);
                        currentFrame++;

                    } else if (currentFrame == visualizationLog.size()) {
                        drawFinalResult(gc);
                        currentFrame++;
                        this.stop();
                    }
                    lastUpdate = now;
                }
            }
        }.start();

        primaryStage.setTitle(title);
        primaryStage.setScene(new Scene(new VBox(canvas)));
        primaryStage.show();
    }

    private void updateAndDrawFrame(GraphicsContext gc, int frameIndex) {
        VisualState state = visualizationLog.get(frameIndex);

        // 1. Оновлюємо статус вузлів з логу
        for (Map.Entry<Node, StepType> entry : state.updatedNodes.entrySet()) {
            nodeStatusMap.put(entry.getKey(), entry.getValue());
        }

        // 2. Оновлення F-SCORES
        if (state.fScores != null) {
            for (Map.Entry<Node, Double> entry : state.fScores.entrySet()) {
                nodeFScores.put(entry.getKey(), entry.getValue());
            }
        }

        // 3. Малюємо поточний стан вузлів та інформацію
        drawGridAndNodes(gc, state.pathLength);

        // 4. Малюємо проміжний шлях
        if (state.processingNode != null) {
            drawCurrentPath(gc, state.processingNode);
        }
    }

    private void drawFinalResult(GraphicsContext gc) {
        // Фінальне відображення
        drawGridAndNodes(gc, finalPath.isEmpty() ? 0.0 : finalPath.get(finalPath.size() - 1).g);

        // Малюємо фінальний шлях
        if (finalPath != null && !finalPath.isEmpty()) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(3);
            for (int i = 1; i < finalPath.size(); i++) {
                Node a = finalPath.get(i - 1), b = finalPath.get(i);
                gc.strokeLine(a.getX() * cellSize + cellSize / 2.0, a.getY() * cellSize + cellSize / 2.0,
                        b.getX() * cellSize + cellSize / 2.0, b.getY() * cellSize + cellSize / 2.0);
            }
        }
    }

    private void drawGridAndNodes(GraphicsContext gc, double pathLength) {
        // Очищення фону
        gc.setFill(Color.WHITESMOKE);
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());

        // 1. Малюємо вузли та їхній стан
        for (Node n : graph.getNodes()) {
            double x = n.getX() * cellSize;
            double y = n.getY() * cellSize;

            Color fillColor = Color.LIGHTGRAY;
            StepType status = nodeStatusMap.get(n);

            if (!n.isWalkable()) {
                fillColor = Color.DARKGRAY;
            } else if (n == startNode) {
                fillColor = Color.GREEN;
            } else if (n == goalNode) {
                fillColor = Color.BLUE;
            } else if (status == StepType.VISITED) {
                fillColor = Color.ORANGE;
            } else if (status == StepType.OPEN) {
                fillColor = Color.YELLOW;
            }

            gc.setFill(fillColor);
            gc.fillRect(x + 1, y + 1, cellSize - 2, cellSize - 2);

            // Малюємо рамку
            gc.setStroke(Color.GRAY.deriveColor(0, 1.0, 1.0, 0.5));
            gc.strokeRect(x, y, cellSize, cellSize);

            // МАЛЮВАННЯ F-SCORE
            if (status == StepType.OPEN && nodeFScores.containsKey(n)) {
                double fScore = nodeFScores.get(n);

                gc.setFill(Color.BLACK);
                gc.setFont(Font.font("Arial", FontWeight.BOLD, cellSize / 3.0));
                gc.setTextAlign(TextAlignment.CENTER);

                String fText = String.format("%.1f", fScore);

                double textX = x + cellSize / 2.0;
                double textY = y + cellSize / 2.0 + cellSize / 9.0;

                gc.fillText(fText, textX, textY);
            }
        }

        // 2. Малювання сітки кластерів
        if (clusterSize > 0) {
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(3);

            double maxCoordX = gc.getCanvas().getWidth() - 10;
            double maxCoordY = gc.getCanvas().getHeight() - 25;

            int clusterPixels = clusterSize * cellSize;

            for (double x = clusterPixels; x < maxCoordX; x += clusterPixels) {
                gc.strokeLine(x, 0, x, maxCoordY);
            }

            for (double y = clusterPixels; y < maxCoordY; y += clusterPixels) {
                gc.strokeLine(0, y, maxCoordX, y);
            }
        }

        drawInfo(gc, pathLength);
    }

    private void drawCurrentPath(GraphicsContext gc, Node endNode) {
        List<Node> path = new ArrayList<>();
        Node cur = endNode;

        // Реконструкція: слідуємо за parent-покажчиками
        while (cur != null && cur.parent != null && cur != startNode) {
            path.add(cur);
            cur = cur.parent;
        }
        if (cur == startNode) path.add(startNode);

        Collections.reverse(path);

        // Малювання
        gc.setStroke(Color.CYAN);
        gc.setLineWidth(2);
        for (int i = 1; i < path.size(); i++) {
            Node a = path.get(i - 1), b = path.get(i);
            gc.strokeLine(a.getX() * cellSize + cellSize / 2.0, a.getY() * cellSize + cellSize / 2.0,
                    b.getX() * cellSize + cellSize / 2.0, b.getY() * cellSize + cellSize / 2.0);
        }
    }

    private void drawInfo(GraphicsContext gc, double pathLength) {
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        String info = String.format("Path Length (G): %.3f | Frame: %d", pathLength, currentFrame);
        gc.fillText(info, 10, gc.getCanvas().getHeight() - 10);
    }
}