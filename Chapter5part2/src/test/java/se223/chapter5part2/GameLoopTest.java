package se223.chapter5part2;

import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import se223.chapter5part2.controller.GameLoop;
import se223.chapter5part2.model.Direction;
import se223.chapter5part2.model.Food;
import se223.chapter5part2.model.SpecialFood;
import se223.chapter5part2.model.Snake;
import se223.chapter5part2.view.GameStage;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class GameLoopTest {
    private GameStage gameStage;
    private Snake snake;
    private Food normalFood;
    private SpecialFood specialFood;
    private GameLoop gameLoop;

    @BeforeAll
    static void initFx() {
        try { javafx.application.Platform.startup(() -> {}); }
        catch (IllegalStateException ignore) { /* already started */ }
    }

    @BeforeEach
    public void setUp() {
        gameStage = new GameStage();
        snake = new Snake(new Point2D(0, 0));
        normalFood = new Food(new Point2D(0, 1));
        specialFood = new SpecialFood(new Point2D(10, 10)); // keep it out of the way
        gameLoop = new GameLoop(gameStage, snake, normalFood, specialFood);
    }

    private void clockTickHelper() throws Exception {
        ReflectionHelper.invokeMethod(gameLoop, "keyProcess", new Class<?>[0]);
        ReflectionHelper.invokeMethod(gameLoop, "checkCollision", new Class<?>[0]);
        ReflectionHelper.invokeMethod(gameLoop, "redraw", new Class<?>[0]);
    }

    @Test
    public void keyProcess_pressRight_snakeTurnRight() throws Exception {
        ReflectionHelper.setField(gameStage, "key", KeyCode.RIGHT);
        ReflectionHelper.setField(snake, "direction", Direction.DOWN);
        clockTickHelper();
        Direction currentDirection = (Direction) ReflectionHelper.getField(snake, "direction");
        assertEquals(Direction.RIGHT, currentDirection);
    }

    @Test
    public void collided_snakeEatFood_shouldGrow() throws Exception {
        // head at (0,0), normal food at (0,1); moving DOWN eats it
        ReflectionHelper.setField(gameStage, "key", KeyCode.DOWN);
        clockTickHelper(); // move + collide + grow + respawn
        assertTrue(snake.getLength() > 1);
        // ensure the food moved
        clockTickHelper();
        assertNotEquals(new Point2D(0, 1), normalFood.getPosition());
    }

    @Test
    public void collided_snakeHitBorder_shouldPauseGame() throws Exception {
        // at (0,0) press LEFT => (-1,0) => border => game paused
        ReflectionHelper.setField(gameStage, "key", KeyCode.LEFT);
        clockTickHelper();
        Boolean paused = (Boolean) ReflectionHelper.getField(gameLoop, "paused");
        assertTrue(paused, "Game should pause on death (game over)");
    }

    @Test
    public void redraw_calledThreeTimes_snakeAndFoodsShouldRenderThreeTimes() throws Exception {
        GameStage mockGameStage = Mockito.mock(GameStage.class);
        Snake mockSnake = Mockito.mock(Snake.class);
        Food mockNormal = Mockito.mock(Food.class);
        Food mockSpecial = Mockito.mock(Food.class);

        GameLoop loop = new GameLoop(mockGameStage, mockSnake, mockNormal, mockSpecial);

        ReflectionHelper.invokeMethod(loop, "redraw", new Class<?>[0]);
        ReflectionHelper.invokeMethod(loop, "redraw", new Class<?>[0]);
        ReflectionHelper.invokeMethod(loop, "redraw", new Class<?>[0]);

        verify(mockGameStage, times(3)).render(mockSnake, mockNormal, mockSpecial);
    }
}