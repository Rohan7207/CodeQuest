package com.codequest.model;

import java.util.Objects;

/**
 * Represents the player character with world coordinates, speed, collision bounds, and animation state.
 */
public class Player {

    public static final double WALK_FRAME_DURATION = 0.14;
    public static final double IDLE_FRAME_DURATION = 0.45;
    public static final int WALK_FRAME_COUNT = 4;
    public static final int IDLE_FRAME_COUNT = 2;

    private double x;
    private double y;
    private final double width;
    private final double height;
    private final double speed;
    private Direction facing;

    private boolean moving;
    private double animationTimer;
    private int animationFrame;

    /**
     * Creates a player at the given world position.
     *
     * @param x      initial X coordinate in pixels
     * @param y      initial Y coordinate in pixels
     * @param width  collision box width in pixels
     * @param height collision box height in pixels
     * @param speed  movement speed in pixels per second
     */
    public Player(double x, double y, double width, double height, double speed) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Player dimensions must be positive");
        }
        if (speed < 0) {
            throw new IllegalArgumentException("Player speed must be non-negative");
        }
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.facing = Direction.DOWN;
        this.moving = false;
        this.animationTimer = 0.0;
        this.animationFrame = 0;
    }

    /**
     * Advances idle or walking animation state based on movement and elapsed time.
     *
     * @param isMoving     {@code true} if the player actually moved this frame
     * @param deltaSeconds elapsed frame time in seconds
     */
    public void updateAnimation(boolean isMoving, double deltaSeconds) {
        if (deltaSeconds < 0) {
            return;
        }
        if (isMoving != this.moving) {
            this.moving = isMoving;
            this.animationTimer = 0.0;
            this.animationFrame = isMoving ? 1 : 0;
            return;
        }

        this.animationTimer += deltaSeconds;
        double frameDuration = this.moving ? WALK_FRAME_DURATION : IDLE_FRAME_DURATION;
        int frameCount = this.moving ? WALK_FRAME_COUNT : IDLE_FRAME_COUNT;

        while (this.animationTimer >= frameDuration) {
            this.animationTimer -= frameDuration;
            this.animationFrame = (this.animationFrame + 1) % frameCount;
        }
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getSpeed() {
        return speed;
    }

    public Direction getFacing() {
        return facing;
    }

    public void setFacing(Direction facing) {
        this.facing = Objects.requireNonNull(facing, "facing must not be null");
    }

    public boolean isMoving() {
        return moving;
    }

    public int getAnimationFrame() {
        return animationFrame;
    }

    public double getCenterX() {
        return x + width / 2.0;
    }

    public double getCenterY() {
        return y + height / 2.0;
    }
}
