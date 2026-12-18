package com.codequest.engine;

import com.codequest.model.Direction;
import com.codequest.model.InputState;
import com.codequest.model.Player;
import com.codequest.model.TileMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private static final int TILE_SIZE = 48;

    private TileMap createTestMap() {
        return TileMap.fromAscii(new String[]{
                "#####",
                "#GGG#",
                "#GPG#",
                "#GGG#",
                "#####"
        }, TILE_SIZE);
    }

    @Test
    void movesPlayerInRequestedDirectionScaledByDeltaTime() {
        TileMap map = createTestMap();
        Player player = new Player(96, 96, 32, 32, 100.0);
        InputState input = new InputState();
        GameEngine engine = new GameEngine(map, player, input);

        input.setRight(true);
        engine.update(0.05);

        assertEquals(101.0, player.getX(), 1e-6);
        assertEquals(96.0, player.getY(), 1e-6);
        assertEquals(Direction.RIGHT, player.getFacing());
    }

    @Test
    void diagonalMovementIsNormalized() {
        TileMap map = createTestMap();
        Player player = new Player(96, 96, 32, 32, 100.0);
        InputState input = new InputState();
        GameEngine engine = new GameEngine(map, player, input);

        input.setRight(true);
        input.setDown(true);
        engine.update(0.05);

        double expectedDelta = (100.0 * 0.05) / Math.sqrt(2.0);
        assertEquals(96.0 + expectedDelta, player.getX(), 1e-6);
        assertEquals(96.0 + expectedDelta, player.getY(), 1e-6);
    }

    @Test
    void playerCannotWalkThroughSolidWallsAndSlidesAlongAxis() {
        TileMap map = createTestMap();
        // Near left wall (x=48 is walkable edge) and moving up-left
        Player player = new Player(50, 96, 32, 32, 200.0);
        InputState input = new InputState();
        GameEngine engine = new GameEngine(map, player, input);

        input.setLeft(true);
        input.setUp(true);
        for (int i = 0; i < 10; i++) {
            engine.update(0.05);
        }

        // Clamped at left wall (x=48) while still sliding upward until top wall (y=48)
        assertEquals(48.0, player.getX(), 1e-6);
        assertTrue(player.getY() >= 48.0);
        assertEquals(48.0, player.getY(), 1e-6);
    }
}
