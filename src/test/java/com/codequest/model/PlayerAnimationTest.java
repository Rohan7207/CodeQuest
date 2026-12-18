package com.codequest.model;

import com.codequest.engine.GameEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerAnimationTest {

    @Test
    void walkAnimationAdvancesOnlyWhileMovingAndResetsOnStop() {
        TileMap map = TileMap.fromAscii(new String[]{
                "#####",
                "#GGG#",
                "#GGG#",
                "#####"
        }, 48);
        Player player = new Player(60, 60, 32, 32, 120.0);
        InputState input = new InputState();
        GameEngine engine = new GameEngine(map, player, input);

        assertFalse(player.isMoving());
        assertEquals(0, player.getAnimationFrame());

        input.setRight(true);
        engine.update(0.05);
        assertTrue(player.isMoving());
        assertEquals(1, player.getAnimationFrame());

        // Advance enough time to cycle walk frames
        for (int i = 0; i < 4; i++) {
            engine.update(0.05);
        }
        assertTrue(player.isMoving());
        assertEquals(2, player.getAnimationFrame());

        // Stop moving -> switches back to idle state
        input.reset();
        engine.update(0.05);
        assertFalse(player.isMoving());
        assertEquals(0, player.getAnimationFrame());
    }

    @Test
    void facingDirectionPersistsAfterStoppingMovement() {
        TileMap map = TileMap.fromAscii(new String[]{
                "#####",
                "#GGG#",
                "#GGG#",
                "#####"
        }, 48);
        Player player = new Player(60, 60, 32, 32, 120.0);
        InputState input = new InputState();
        GameEngine engine = new GameEngine(map, player, input);

        input.setUp(true);
        engine.update(0.05);
        assertEquals(Direction.UP, player.getFacing());

        input.reset();
        engine.update(0.05);
        assertEquals(Direction.UP, player.getFacing());
    }
}
