package se223.chapter5part2;

import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se223.chapter5part2.controller.GameLoop;
import se223.chapter5part2.model.Direction;
import se223.chapter5part2.model.Food;
import se223.chapter5part2.model.SpecialFood;
import se223.chapter5part2.model.Snake;
import se223.chapter5part2.view.GameStage;

import static org.junit.jupiter.api.Assertions.*;

public class MovementRuleTest {
    private GameStage stage;
    private Snake snake;
    private Food normal;
    private SpecialFood special;
    private GameLoop loop;

    @BeforeAll
    static void initFx() {
        try { javafx.application.Platform.startup(() -> {}); }
        catch (IllegalStateException ignore) {}
    }

    @BeforeEach
    void setUp() {
        stage = new GameStage();
        snake = new Snake(new Point2D(5, 5));
        normal = new Food(new Point2D(10, 10));         // avoid collision
        special = new SpecialFood(new Point2D(12, 12)); // avoid collision
        loop = new GameLoop(stage, snake, normal, special);
    }

    @Test
    void pressingOppositeDirection_shouldBeIgnored() throws Exception {
        snake.setDirection(Direction.RIGHT);
        stage.setKey(KeyCode.LEFT); // opposite

        // call private keyProcess()
        ReflectionHelper.invokeMethod(loop, "keyProcess", new Class<?>[0]);

        assertEquals(Direction.RIGHT, snake.getDirection(),
                "Opposite direction should be ignored");
        assertEquals(new Point2D(6, 5), snake.getHead(),
                "Snake should still move right this tick");
    }

    @Test
    void pressingPerpendicularDirection_shouldTurn() throws Exception {
        snake.setDirection(Direction.RIGHT);
        stage.setKey(KeyCode.UP); // perpendicular

        ReflectionHelper.invokeMethod(loop, "keyProcess", new Class<?>[0]);

        assertEquals(Direction.UP, snake.getDirection(),
                "Perpendicular turn should be accepted");
        assertEquals(new Point2D(5, 4), snake.getHead(),
                "Snake should move up this tick");
    }
}
