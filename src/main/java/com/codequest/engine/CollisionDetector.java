package com.codequest.engine;

import com.codequest.model.TileMap;

import java.util.Objects;

/**
 * Performs axis-aligned bounding-box (AABB) collision checks against a {@link TileMap}.
 */
public final class CollisionDetector {

    private static final double EPSILON = 1e-6;

    private CollisionDetector() {
        // Utility class
    }

    /**
     * Checks whether the given bounding box overlaps any solid tile in the map.
     *
     * @param map    tile map to test against
     * @param x      left edge in pixels
     * @param y      top edge in pixels
     * @param width  box width in pixels
     * @param height box height in pixels
     * @return {@code true} if any overlapping tile is solid
     */
    public static boolean collidesWithSolidTile(
            TileMap map,
            double x,
            double y,
            double width,
            double height
    ) {
        Objects.requireNonNull(map, "map must not be null");
        int tileSize = map.getTileSize();

        int minCol = (int) Math.floor(x / tileSize);
        int maxCol = (int) Math.floor((x + width - EPSILON) / tileSize);
        int minRow = (int) Math.floor(y / tileSize);
        int maxRow = (int) Math.floor((y + height - EPSILON) / tileSize);

        for (int row = minRow; row <= maxRow; row++) {
            for (int col = minCol; col <= maxCol; col++) {
                if (map.isSolid(col, row)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Resolves horizontal movement by sliding up to the nearest solid tile boundary on impact.
     *
     * @param map    tile map
     * @param x      current X position
     * @param y      current Y position
     * @param width  entity width
     * @param height entity height
     * @param dx     desired horizontal displacement
     * @return resolved X position
     */
    public static double resolveHorizontalMovement(
            TileMap map,
            double x,
            double y,
            double width,
            double height,
            double dx
    ) {
        if (dx == 0.0) {
            return x;
        }
        double targetX = x + dx;
        if (!collidesWithSolidTile(map, targetX, y, width, height)) {
            return targetX;
        }

        int tileSize = map.getTileSize();
        if (dx > 0) {
            int blockingCol = (int) Math.floor((targetX + width - EPSILON) / tileSize);
            return Math.max(x, blockingCol * (double) tileSize - width);
        } else {
            int blockingCol = (int) Math.floor(targetX / tileSize);
            return Math.min(x, (blockingCol + 1) * (double) tileSize);
        }
    }

    /**
     * Resolves vertical movement by sliding up to the nearest solid tile boundary on impact.
     *
     * @param map    tile map
     * @param x      current X position
     * @param y      current Y position
     * @param width  entity width
     * @param height entity height
     * @param dy     desired vertical displacement
     * @return resolved Y position
     */
    public static double resolveVerticalMovement(
            TileMap map,
            double x,
            double y,
            double width,
            double height,
            double dy
    ) {
        if (dy == 0.0) {
            return y;
        }
        double targetY = y + dy;
        if (!collidesWithSolidTile(map, x, targetY, width, height)) {
            return targetY;
        }

        int tileSize = map.getTileSize();
        if (dy > 0) {
            int blockingRow = (int) Math.floor((targetY + height - EPSILON) / tileSize);
            return Math.max(y, blockingRow * (double) tileSize - height);
        } else {
            int blockingRow = (int) Math.floor(targetY / tileSize);
            return Math.min(y, (blockingRow + 1) * (double) tileSize);
        }
    }
}
