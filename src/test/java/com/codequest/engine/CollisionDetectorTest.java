package com.codequest.engine;

import com.codequest.model.TileMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollisionDetectorTest {

    private static final int TILE_SIZE = 48;

    private TileMap createCorridorMap() {
        return TileMap.fromAscii(new String[]{
                "#####",
                "#GGG#",
                "#GPG#",
                "#GGG#",
                "#####"
        }, TILE_SIZE);
    }

    @Test
    void detectsOverlapWithSolidWallAndAllowsWalkableTiles() {
        TileMap map = createCorridorMap();

        assertFalse(CollisionDetector.collidesWithSolidTile(map, 56, 56, 32, 32));
        assertTrue(CollisionDetector.collidesWithSolidTile(map, 40, 56, 32, 32));
        assertTrue(CollisionDetector.collidesWithSolidTile(map, 56, 40, 32, 32));
    }

    @Test
    void horizontalResolutionStopsFlushAgainstWall() {
        TileMap map = createCorridorMap();

        double resolvedRight = CollisionDetector.resolveHorizontalMovement(map, 150, 56, 32, 32, 30);
        // Wall starts at column 4 -> x = 192; 192 - 32 = 160
        assertEquals(160.0, resolvedRight, 1e-6);

        double resolvedLeft = CollisionDetector.resolveHorizontalMovement(map, 56, 56, 32, 32, -25);
        // Left wall ends at column 1 -> x = 48
        assertEquals(48.0, resolvedLeft, 1e-6);
    }

    @Test
    void verticalResolutionStopsFlushAgainstWall() {
        TileMap map = createCorridorMap();

        double resolvedDown = CollisionDetector.resolveVerticalMovement(map, 56, 150, 32, 32, 30);
        // Bottom wall starts at row 4 -> y = 192; 192 - 32 = 160
        assertEquals(160.0, resolvedDown, 1e-6);

        double resolvedUp = CollisionDetector.resolveVerticalMovement(map, 56, 56, 32, 32, -25);
        // Top wall ends at row 1 -> y = 48
        assertEquals(48.0, resolvedUp, 1e-6);
    }
}
