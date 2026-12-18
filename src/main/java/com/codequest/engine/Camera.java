package com.codequest.engine;

/**
 * Tracks the visible viewport in world coordinates and converts between world and screen space.
 * Camera calculations are independent of player movement and never mutate player coordinates.
 */
public final class Camera {

    private double x;
    private double y;
    private int viewportWidth;
    private int viewportHeight;

    /**
     * Creates a camera with the given initial viewport dimensions.
     *
     * @param viewportWidth  viewport width in pixels
     * @param viewportHeight viewport height in pixels
     */
    public Camera(int viewportWidth, int viewportHeight) {
        setViewportSize(viewportWidth, viewportHeight);
    }

    /**
     * Updates the viewport dimensions used for centering and clamping.
     *
     * @param viewportWidth  viewport width in pixels
     * @param viewportHeight viewport height in pixels
     */
    public void setViewportSize(int viewportWidth, int viewportHeight) {
        if (viewportWidth <= 0 || viewportHeight <= 0) {
            throw new IllegalArgumentException("Viewport dimensions must be positive");
        }
        this.viewportWidth = viewportWidth;
        this.viewportHeight = viewportHeight;
    }

    /**
     * Centers the camera on the target world point, clamping to map bounds when the map
     * exceeds the viewport or centering the map when it is smaller than the viewport.
     *
     * @param targetCenterX target center X in world pixels
     * @param targetCenterY target center Y in world pixels
     * @param worldWidth    total map width in pixels
     * @param worldHeight   total map height in pixels
     */
    public void centerOn(double targetCenterX, double targetCenterY, int worldWidth, int worldHeight) {
        this.x = computeAxisOffset(targetCenterX, viewportWidth, worldWidth);
        this.y = computeAxisOffset(targetCenterY, viewportHeight, worldHeight);
    }

    private double computeAxisOffset(double targetCenter, int viewportSize, int worldSize) {
        if (worldSize <= viewportSize) {
            return -(viewportSize - worldSize) / 2.0;
        }
        double desired = targetCenter - viewportSize / 2.0;
        return Math.max(0.0, Math.min(desired, worldSize - viewportSize));
    }

    /**
     * Converts a world X coordinate into screen-space X coordinate.
     *
     * @param worldX X coordinate in world pixels
     * @return X coordinate in screen pixels
     */
    public double worldToScreenX(double worldX) {
        return worldX - x;
    }

    /**
     * Converts a world Y coordinate into screen-space Y coordinate.
     *
     * @param worldY Y coordinate in world pixels
     * @return Y coordinate in screen pixels
     */
    public double worldToScreenY(double worldY) {
        return worldY - y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getViewportWidth() {
        return viewportWidth;
    }

    public int getViewportHeight() {
        return viewportHeight;
    }
}
