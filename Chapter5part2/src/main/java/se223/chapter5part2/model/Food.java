// Food.java
package se223.chapter5part2.model;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import se223.chapter5part2.view.GameStage;

import java.util.Random;

public class Food {
    private Point2D position;
    private Random rn;

    public Food(Point2D position) {
        this.rn = new Random();
        this.position = position;
    }
    public Food() {
        this.rn = new Random();
        this.position = new Point2D(rn.nextInt(GameStage.WIDTH), rn.nextInt(GameStage.HEIGHT));
    }
    public void respawn() {
        Point2D prev_position = this.position;
        do {
            this.position = new Point2D(rn.nextInt(GameStage.WIDTH), rn.nextInt(GameStage.HEIGHT));
        } while (prev_position == this.position); // (note: reference compare as in your original)
    }
    public Point2D getPosition() { return this.position; }

    // NEW: scoring + colour
    public int getPoints() { return 1; }
    public Color getColor() { return Color.RED; }
}
