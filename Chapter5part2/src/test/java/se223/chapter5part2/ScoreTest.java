package se223.chapter5part2;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se223.chapter5part2.controller.GameLoop;
import se223.chapter5part2.model.Food;
import se223.chapter5part2.model.SpecialFood;
import se223.chapter5part2.model.Snake;
import se223.chapter5part2.view.GameStage;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ScoreTest {
    private GameStage gameStage;

    @BeforeAll
    static void initFx() {
        try { javafx.application.Platform.startup(() -> {}); }
        catch (IllegalStateException ignore) {}
    }

    @BeforeEach
    void setUp() {
        gameStage = new GameStage();
    }

    @Test
    void eatingNormalFood_shouldIncreaseScoreByOne() throws Exception {
        Snake snake = new Snake(new Point2D(5, 5));
        Food normal = new Food(new Point2D(5, 5));          // collide immediately
        SpecialFood special = new SpecialFood(new Point2D(10, 10)); // no collision

        GameLoop loop = new GameLoop(gameStage, snake, normal, special);

        var check = GameLoop.class.getDeclaredMethod("checkCollision");
        check.setAccessible(true);
        int before = loop.getScore();
        check.invoke(loop);
        int after = loop.getScore();

        assertEquals(before + 1, after, "Eating normal food should add 1 point");
    }

    @Test
    void eatingSpecialFood_shouldIncreaseScoreByFive() throws Exception {
        Snake snake = new Snake(new Point2D(5, 5));
        Food normal = new Food(new Point2D(10, 10));         // no collision
        SpecialFood special = new SpecialFood(new Point2D(5, 5)); // collide immediately

        GameLoop loop = new GameLoop(gameStage, snake, normal, special);

        var check = GameLoop.class.getDeclaredMethod("checkCollision");
        check.setAccessible(true);
        int before = loop.getScore();
        check.invoke(loop);
        int after = loop.getScore();

        assertEquals(before + 5, after, "Eating special food should add 5 points");
    }
}