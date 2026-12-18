package com.codequest.model;

import java.util.Objects;

/**
 * Defines a room-to-room transition trigger zone and destination spawn coordinates.
 */
public final class Transition {

    private final double triggerX;
    private final double triggerY;
    private final double triggerWidth;
    private final double triggerHeight;
    private final String targetRoomId;
    private final double spawnX;
    private final double spawnY;

    /**
     * Creates a transition zone in world pixel coordinates.
     *
     * @param triggerX      left edge of trigger zone in pixels
     * @param triggerY      top edge of trigger zone in pixels
     * @param triggerWidth  trigger width in pixels
     * @param triggerHeight trigger height in pixels
     * @param targetRoomId  destination room identifier
     * @param spawnX        player spawn X in destination room (pixels)
     * @param spawnY        player spawn Y in destination room (pixels)
     */
    public Transition(
            double triggerX,
            double triggerY,
            double triggerWidth,
            double triggerHeight,
            String targetRoomId,
            double spawnX,
            double spawnY
    ) {
        if (triggerWidth <= 0 || triggerHeight <= 0) {
            throw new IllegalArgumentException("Trigger dimensions must be positive");
        }
        this.triggerX = triggerX;
        this.triggerY = triggerY;
        this.triggerWidth = triggerWidth;
        this.triggerHeight = triggerHeight;
        this.targetRoomId = Objects.requireNonNull(targetRoomId, "targetRoomId must not be null");
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }

    /**
     * Creates a tile-aligned transition zone and centers a {@code playerSize} entity on the destination tile.
     *
     * @param triggerCol   trigger tile column
     * @param triggerRow   trigger tile row
     * @param tileSize     tile size in pixels
     * @param targetRoomId destination room identifier
     * @param spawnCol     destination spawn tile column
     * @param spawnRow     destination spawn tile row
     * @param playerSize   player bounding-box size in pixels
     * @return configured {@link Transition}
     */
    public static Transition atTile(
            int triggerCol,
            int triggerRow,
            int tileSize,
            String targetRoomId,
            int spawnCol,
            int spawnRow,
            double playerSize
    ) {
        double offset = (tileSize - playerSize) / 2.0;
        return new Transition(
                triggerCol * (double) tileSize,
                triggerRow * (double) tileSize,
                tileSize,
                tileSize,
                targetRoomId,
                spawnCol * (double) tileSize + offset,
                spawnRow * (double) tileSize + offset
        );
    }

    /**
     * Checks whether an axis-aligned bounding box overlaps this transition zone.
     *
     * @param x      entity left X
     * @param y      entity top Y
     * @param width  entity width
     * @param height entity height
     * @return {@code true} if overlapping
     */
    public boolean intersects(double x, double y, double width, double height) {
        return x < triggerX + triggerWidth
                && x + width > triggerX
                && y < triggerY + triggerHeight
                && y + height > triggerY;
    }

    public double getTriggerX() {
        return triggerX;
    }

    public double getTriggerY() {
        return triggerY;
    }

    public double getTriggerWidth() {
        return triggerWidth;
    }

    public double getTriggerHeight() {
        return triggerHeight;
    }

    public String getTargetRoomId() {
        return targetRoomId;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }
}
