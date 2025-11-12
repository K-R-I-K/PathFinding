package org.pathfinding.ui;

import org.pathfinding.model.GameGraph;
import org.pathfinding.model.Node;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

// Клас, який реєструє всі запити на візуалізацію
public class MainVisualizerApp extends Application {

    private int x = 0;
    private int y = 50;

    // Внутрішній клас для зберігання параметрів одного вікна
    private static class VisualizationTask {
        final GameGraph graph;
        final Node start;
        final Node goal;
        final List<VisualState> log;
        final List<Node> finalPath;
        final int clusterSize;
        final String title;

        VisualizationTask(String title, GameGraph g, Node start, Node goal, List<VisualState> log, List<Node> finalPath, int clusterSize) {
            this.title = title;
            this.graph = g;
            this.start = start;
            this.goal = goal;
            this.log = log;
            this.finalPath = finalPath;
            this.clusterSize = clusterSize;
        }
    }

    private static List<VisualizationTask> pendingVisualizations = new ArrayList<>();

    public static void registerVisualization(String title, GameGraph g, Node start, Node goal, List<VisualState> log, List<Node> finalPath, int clusterSize) {
        List<VisualState> logCopy = new ArrayList<>(log);
        pendingVisualizations.add(new VisualizationTask(title, g, start, goal, logCopy, finalPath, clusterSize));
    }

    public static void launchVisualizations() {
        launch();
    }

    @Override
    public void start(Stage primaryStage) {
        // Закриваємо порожнє головне вікно
        primaryStage.hide();

        // 3. Створення вікон для всіх зареєстрованих завдань
        for (VisualizationTask task : pendingVisualizations) {

            // 1. СТВОРЕННЯ ЕКЗЕМПЛЯРА: Передаємо всі параметри в конструктор
            VisualizerWindow window = new VisualizerWindow(
                    task.title, task.graph, task.start, task.goal, task.log, task.finalPath, task.clusterSize, x, y
            );
            x += 1000;

            // 2. ВИКЛИК МЕТОДУ: Викликаємо нестатичний метод show() на екземплярі
            window.show();
        }
    }
}