package se223.chapter5part2.controller;

import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import se223.chapter5part2.model.Direction;
import se223.chapter5part2.model.Food;
import se223.chapter5part2.model.Snake;
import se223.chapter5part2.model.SpecialFood;
import se223.chapter5part2.view.GameStage;

public class GameLoop implements Runnable {
    private final GameStage gameStage;
    private Snake snake;
    private Food normalFood;
    private Food specialFood;
    private final float interval = 1000.0f / 10;
    private volatile boolean running = true;
    private volatile boolean paused  = false;
    private int score = 0;

    public GameLoop(GameStage gameStage, Snake snake, Food normalFood, Food specialFood) {
        this.gameStage = gameStage;
        this.snake = snake;
        this.normalFood = normalFood;
        this.specialFood = specialFood;
    }

    public int getScore() { return score; }

    private void keyProcess() {
        if (paused) return;
        var curKey = gameStage.getKey();
        var curDir = snake.getDirection();
        if (curKey == KeyCode.UP    && curDir != Direction.DOWN)  snake.setDirection(Direction.UP);
        else if (curKey == KeyCode.DOWN  && curDir != Direction.UP)    snake.setDirection(Direction.DOWN);
        else if (curKey == KeyCode.LEFT  && curDir != Direction.RIGHT) snake.setDirection(Direction.LEFT);
        else if (curKey == KeyCode.RIGHT && curDir != Direction.LEFT)  snake.setDirection(Direction.RIGHT);
        snake.move();
    }

    private void checkCollision() {
        if (paused) return;

        // normal food
        if (snake.collided(normalFood)) {
            snake.grow();
            normalFood.respawn();
            score += normalFood.getPoints(); // +1
            gameStage.setScore(score);
        }

        // special food
        if (snake.collided(specialFood)) {
            snake.grow();
            specialFood.respawn();
            score += specialFood.getPoints(); // +5
            gameStage.setScore(score);
        }

        if (snake.checkDead()) {
            paused = true;
            showGameOverAndReset();
        }
    }

    private void showGameOverAndReset() {
        Platform.runLater(() -> {
            Alert a = new Alert(AlertType.INFORMATION);
            a.setTitle("Game Over");
            a.setHeaderText(null);
            a.setContentText("Game Over");
            a.showAndWait();          // wait for OK
            resetGame();              // then reset
            paused = false;           // and resume
        });
    }

    private void resetGame() {
        Point2D centre = new Point2D(GameStage.WIDTH / 2, GameStage.HEIGHT / 2);
        snake = new Snake(centre);
        // respawn BOTH foods so existing references remain valid
        normalFood.respawn();
        specialFood.respawn();
        gameStage.setKey(null);
        score = 0;                    // if you want a fresh score each life
        gameStage.setScore(score);
    }

    private void redraw() { gameStage.render(snake, normalFood, specialFood); }

    @Override public void run() {
        while (running) {
            keyProcess();
            checkCollision();
            redraw();
            try { Thread.sleep((long) interval); } catch (InterruptedException ignored) {}
        }
    }
}