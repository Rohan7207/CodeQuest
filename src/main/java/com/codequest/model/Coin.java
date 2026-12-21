package com.codequest.model;

/**
 * Collectible coin placed in a {@link Room}.
 */
public final class Coin {

    public static final double DEFAULT_SIZE = 24.0;
    public static final int DEFAULT_VALUE = 1;

    private final double x;
    private final double y;
    private final double size;
    private final int value;
    private boolean collected;

    /**
     * Creates a collectible coin at the given world coordinates.
     *
     * @param x     left edge in pixels
     * @param y     top edge in pixels
     * @param size  square bounding-box size in pixels
     * @param value coin value added when collected
     */
    public Coin(double x, double y, double size, int value) {
        if (size <= 0) {
            throw new IllegalArgumentException("Coin size must be positive");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("Coin value must be positive");
        }
        this.x = x;
        this.y = y;
        this.size = size;
        this.value = value;
        this.collected = false;
    }

    /**
     * Creates a default coin centered on the specified tile coordinates.
     *
     * @param col      tile column
     * @param row      tile row
     * @param tileSize tile size in pixels
     * @return centered {@link Coin}
     */
    public static Coin atTile(int col, int row, int tileSize) {
        double offset = (tileSize - DEFAULT_SIZE) / 2.0;
        return new Coin(col * (double) tileSize + offset, row * (double) tileSize + offset, DEFAULT_SIZE, DEFAULT_VALUE);
    }

    /**
     * Checks whether the given bounding box overlaps this coin.
     *
     * @param px     entity left X
     * @param py     entity top Y
     * @param pw     entity width
     * @param ph     entity height
     * @return {@code true} if overlapping
     */
    public boolean intersects(double px, double py, double pw, double ph) {
        return px < x + size
                && px + pw > x
                && py < y + size
                && py + ph > y;
    }

    /**
     * Marks this coin as collected if it has not already been collected.
     *
     * @return {@code true} if newly collected, {@code false} if already collected
     */
    public boolean collect() {
        if (collected) {
            return false;
        }
        collected = true;
        return true;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSize() {
        return size;
    }

    public int getValue() {
        return value;
    }

    public boolean isCollected() {
        return collected;
    }
}
