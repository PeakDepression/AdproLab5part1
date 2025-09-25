package se223.chapter5part2.model;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public class SpecialFood extends Food {
    public SpecialFood() { super(); }
    public SpecialFood(Point2D pos) { super(pos); }
    @Override public int getPoints() { return 5; }
    @Override public Color getColor() { return Color.GREEN; }
}