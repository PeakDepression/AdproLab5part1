package se223.chapter5part1;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import se223.chapter5part1.model.GameCharacter;
import se223.chapter5part1.model.Keys;
import se223.chapter5part1.view.GameStage;
import javafx.scene.input.KeyCode;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

public class GameCharacterTest {

    @BeforeAll
    static void initFx() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
    }

    private GameCharacter makeCharAt(int x) {
        return new GameCharacter(
                0, x, 30,
                "assets/Character1.png",
                4, 3, 2,
                111, 97,
                KeyCode.A, KeyCode.D, KeyCode.W
        );
    }

    //checkReachGameWall() tests


    @Test
    void checkReachGameWall_hitsLeftBoundary() {
        GameCharacter c = makeCharAt(5);
        c.moveLeft();
        for (int i = 0; i < 50; i++) c.repaint();
        c.checkReachGameWall();
        assertEquals(0, c.getX(), "Character should clamp to x = 0 at the left boundary");
    }

    @Test
    void checkReachGameWall_hitsRightBoundary() {
        GameCharacter c = makeCharAt(GameStage.WIDTH - 10);
        c.moveRight();
        for (int i = 0; i < 100; i++) c.repaint();
        c.checkReachGameWall();
        assertEquals(GameStage.WIDTH, c.getX(), "Character should clamp to right boundary");
    }

    //jump() tests

    @Test
    void jump_whenCanJump_shouldStartJumping() throws Exception {
        GameCharacter c = makeCharAt(100);
        setBoolean(c, "canJump", true);
        c.jump();
        assertTrue(getBoolean(c, "isJumping"));
        assertFalse(getBoolean(c, "isFalling"));
        assertEquals(getInt(c, "yMaxVelocity"), getInt(c, "yVelocity"));
    }

    @Test
    void jump_whenCannotJump_shouldDoNothing() throws Exception {
        GameCharacter c = makeCharAt(100);
        setBoolean(c, "canJump", false);
        c.jump();
        assertFalse(getBoolean(c, "isJumping"));
        assertEquals(0, getInt(c, "yVelocity"));
    }

    //collided() tests

    @Test
    void collided_whenHorizontalOverlap_shouldStopMovement() throws Exception {
        GameCharacter left = makeCharAt(100);
        GameCharacter right = makeCharAt(250); // target

        // Place 'left' so that: left.x < right.x AND left.x > right.x - left.width
        // This simulates a horizontal overlap from the left while moving right.
        int clampTarget = right.getX() - left.getCharacterWidth(); // where code will clamp to
        int startJustInside = clampTarget + 10;                    // slightly beyond clamp
        setInt(left, "x", startJustInside);
        setBoolean(left, "isMoveRight", true);

        boolean collided = left.collided(right);

        assertFalse(collided, "Horizontal collision does not count as a vertical stomp");
        assertEquals(clampTarget, left.getX(),
                "Left character x should clamp to right.x - left.width");
        assertFalse(getBoolean(left, "isMoveRight"),
                "Left character should have stopped after horizontal collision");
    }

    @Test
    void collided_whenVerticalOverlap_shouldIncreaseScoreAndRespawnTarget() throws Exception {
        GameCharacter bottom = makeCharAt(200);
        GameCharacter top = makeCharAt(200);

        setInt(top, "y", bottom.getY() - top.getCharacterHeight() + 5);
        setBoolean(top, "isFalling", true);

        top.repaint();
        bottom.repaint();

        int initialScore = top.getScore();
        boolean collided = top.collided(bottom);

        assertTrue(collided, "Vertical collision should be detected");
        assertEquals(initialScore + 1, top.getScore(),
                "Top character should gain a point after stomping bottom");
    }

    //Keys class tests

    @Test
    void keys_singleKeyPress_changesState() {
        Keys keys = new Keys();
        keys.add(KeyCode.A);
        assertTrue(keys.isPressed(KeyCode.A), "Key A should be marked as pressed");
        keys.remove(KeyCode.A);
        assertFalse(keys.isPressed(KeyCode.A), "Key A should be released after remove()");
    }

    @Test
    void keys_multipleKeyPresses_workIndependently() {
        Keys keys = new Keys();
        keys.add(KeyCode.A);
        keys.add(KeyCode.D);
        assertTrue(keys.isPressed(KeyCode.A), "Key A should be pressed");
        assertTrue(keys.isPressed(KeyCode.D), "Key D should be pressed");
        keys.remove(KeyCode.A);
        assertFalse(keys.isPressed(KeyCode.A), "Key A should now be released");
        assertTrue(keys.isPressed(KeyCode.D), "Key D should remain pressed");
    }

    private void setInt(Object target, String field, int value) throws Exception {
        var f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.setInt(target, value);
    }

    private void setBoolean(Object target, String field, boolean value) throws Exception {
        var f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.setBoolean(target, value);
    }

    private boolean getBoolean(Object target, String field) throws Exception {
        var f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        return f.getBoolean(target);
    }

    private int getInt(Object target, String field) throws Exception {
        var f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        return f.getInt(target);
    }
}
