package se223.chapter5part2.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import se223.chapter5part2.model.Food;
import se223.chapter5part2.model.Snake;

public class GameStage extends Pane {
    public static final int WIDTH = 30;
    public static final int HEIGHT = 30;
    public static final int TILE_SIZE = 10;

    private final Canvas canvas;
    private KeyCode key;
    private final Label scoreLabel = new Label("Score: 0");

    public GameStage() {
        this.setHeight(TILE_SIZE * HEIGHT);
        this.setWidth(TILE_SIZE * WIDTH);

        canvas = new Canvas(TILE_SIZE * WIDTH,  TILE_SIZE * HEIGHT);

        scoreLabel.setFont(Font.font(14));
        scoreLabel.setTextFill(Color.BLACK);
        scoreLabel.setTranslateX(6);
        scoreLabel.setTranslateY(4);

        this.getChildren().add(canvas);      // canvas first
        this.getChildren().add(scoreLabel);  // label on top
    }

    public void render(Snake snake, Food normalFood, Food specialFood) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);

        // Snake
        gc.setFill(Color.BLUE);
        snake.getBody().forEach(p ->
                gc.fillRect(p.getX() * TILE_SIZE, p.getY() * TILE_SIZE, TILE_SIZE, TILE_SIZE)
        );

        // Normal food (red by default)
        gc.setFill(normalFood.getColor());
        gc.fillRect(normalFood.getPosition().getX() * TILE_SIZE,
                normalFood.getPosition().getY() * TILE_SIZE,
                TILE_SIZE, TILE_SIZE);

        // Special food (green)
        gc.setFill(specialFood.getColor());
        gc.fillRect(specialFood.getPosition().getX() * TILE_SIZE,
                specialFood.getPosition().getY() * TILE_SIZE,
                TILE_SIZE, TILE_SIZE);
    }

    public KeyCode getKey() { return key; }
    public void setKey(KeyCode key) { this.key = key; }

    public void setScore(int score) {
        javafx.application.Platform.runLater(() ->
                scoreLabel.setText("Score: " + score)
        );
    }
}
