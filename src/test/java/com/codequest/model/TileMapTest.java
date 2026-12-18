package com.codequest.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TileMapTest {

    @Test
    void defaultMapHasWalkablePathsAndSolidObstacles() {
        TileMap map = TileMap.createDefaultMap();

        // Perimeter trees are solid
        assertTrue(map.isSolid(0, 0));
        // Stone plaza spawn tile (7, 5) is walkable
        assertFalse(map.isSolid(7, 5));
        // Wildflowers are decorative and walkable
        assertFalse(map.isSolid(2, 1));
        // Water, rock, and wall are solid by default
        assertTrue(map.isSolid(15, 6)); // WATER
        assertTrue(map.isSolid(16, 1)); // ROCK
        assertTrue(map.isSolid(3, 2));  // WALL
    }

    @Test
    void waterTreesAndRocksCanBeConfiguredAsWalkableOrSolid() {
        TileMap map = TileMap.fromAscii(new String[]{
                "WTR",
                "GFD"
        }, 48);

        assertTrue(map.isSolid(0, 0));
        assertTrue(map.isSolid(1, 0));
        assertTrue(map.isSolid(2, 0));
        assertFalse(map.isSolid(0, 1));
        assertFalse(map.isSolid(1, 1));
        assertFalse(map.isSolid(2, 1));

        TileMap walkableWaterMap = map.withSolidOverride(TileType.WATER, false);
        assertFalse(walkableWaterMap.isSolid(0, 0));
        assertTrue(walkableWaterMap.isSolid(1, 0));

        TileMap walkableNatureMap = walkableWaterMap
                .withSolidOverride(TileType.TREE, false)
                .withSolidOverride(TileType.ROCK, false);
        assertFalse(walkableNatureMap.isSolid(1, 0));
        assertFalse(walkableNatureMap.isSolid(2, 0));
    }
}
