package com.codequest.model;

/**
 * Tracks directional movement input independently of UI key events.
 */
public final class InputState {

    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;

    public void setUp(boolean up) {
        this.up = up;
    }

    public void setDown(boolean down) {
        this.down = down;
    }

    public void setLeft(boolean left) {
        this.left = left;
    }

    public void setRight(boolean right) {
        this.right = right;
    }

    public boolean isUp() {
        return up;
    }

    public boolean isDown() {
        return down;
    }

    public boolean isLeft() {
        return left;
    }

    public boolean isRight() {
        return right;
    }

    /**
     * Clears all active directional flags.
     */
    public void reset() {
        up = false;
        down = false;
        left = false;
        right = false;
    }

    /**
     * Returns the normalized horizontal movement component in {@code [-1, 1]}.
     *
     * @return normalized X axis input
     */
    public double getNormalizedX() {
        int rawX = (right ? 1 : 0) - (left ? 1 : 0);
        int rawY = (down ? 1 : 0) - (up ? 1 : 0);
        if (rawX != 0 && rawY != 0) {
            return rawX / Math.sqrt(2.0);
        }
        return rawX;
    }

    /**
     * Returns the normalized vertical movement component in {@code [-1, 1]}.
     *
     * @return normalized Y axis input
     */
    public double getNormalizedY() {
        int rawX = (right ? 1 : 0) - (left ? 1 : 0);
        int rawY = (down ? 1 : 0) - (up ? 1 : 0);
        if (rawX != 0 && rawY != 0) {
            return rawY / Math.sqrt(2.0);
        }
        return rawY;
    }
}
