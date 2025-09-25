package se223.chapter5part2;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import se223.chapter5part2.model.SpecialFood;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpecialFoodTest {

    @Test
    void specialFood_shouldBeGreenAndWorthFive() {
        SpecialFood sf = new SpecialFood(new Point2D(3, 4));
        assertEquals(5, sf.getPoints(), "Special food must be worth 5 points");
        assertEquals(Color.GREEN, sf.getColor(), "Special food must be green");
    }
}

