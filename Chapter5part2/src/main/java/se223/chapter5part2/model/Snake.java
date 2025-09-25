package se223.chapter5part2.model;

import javafx.geometry.Point2D;
import se223.chapter5part2.view.GameStage;

import java.util.ArrayList;
import java.util.List;

public class Snake {
    private Direction direction;
    private Point2D head;
    private Point2D prev_tail;
    private List<Point2D> body;
    public Snake(Point2D position) {
        direction = Direction.DOWN;
        body = new ArrayList<>();
        this.head = position;
        this.body.add(this.head);
    }
    public void move() {
        head = head.add(direction.current);
        prev_tail = body.remove(body.size()-1);
        body.add(0,head);
    }
    public boolean checkDead() {
        boolean oob =
                head.getX() < 0 || head.getY() < 0
                        || head.getX() >= GameStage.WIDTH    // >= not >
                        || head.getY() >= GameStage.HEIGHT;  // >= not >
        boolean hitSelf = body.lastIndexOf(head) > 0;
        return oob || hitSelf;
    }
    public void setDirection(Direction direction) {
        // disallow an immediate reverse (RIGHT<->LEFT, UP<->DOWN)
        boolean opposite =
                (this.direction == Direction.UP    && direction == Direction.DOWN) ||
                        (this.direction == Direction.DOWN  && direction == Direction.UP)   ||
                        (this.direction == Direction.LEFT  && direction == Direction.RIGHT)||
                        (this.direction == Direction.RIGHT && direction == Direction.LEFT);

        if (opposite) return; // ignore illegal reverse
        this.direction = direction;
    }
    public Direction getDirection() { return this.direction; }
    public Point2D getHead() { return head; }
    public boolean collided(Food food) { return head.equals(food.getPosition()); }
    public void grow() { body.add(prev_tail); }
    public int getLength() { return body.size(); }
    public List<Point2D> getBody() { return body; }
}
