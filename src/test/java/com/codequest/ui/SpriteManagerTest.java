package com.codequest.ui;

import com.codequest.model.Direction;
import com.codequest.model.Player;
import com.codequest.model.TileType;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SpriteManagerTest {

    @Test
    void providesNonNullSpritesForAllTileTypesAndPlayerStates() {
        SpriteManager sprites = new SpriteManager();

        for (TileType type : TileType.values()) {
            BufferedImage tile = sprites.getTileSprite(type);
            assertNotNull(tile, "Missing sprite for tile type: " + type);
            assertEquals(PixelArtSprites.SPRITE_SIZE, tile.getWidth());
            assertEquals(PixelArtSprites.SPRITE_SIZE, tile.getHeight());
        }

        for (Direction direction : Direction.values()) {
            for (int i = 0; i < Player.IDLE_FRAME_COUNT; i++) {
                BufferedImage idle = sprites.getPlayerSprite(direction, false, i);
                assertNotNull(idle);
            }
            for (int i = 0; i < Player.WALK_FRAME_COUNT; i++) {
                BufferedImage walk = sprites.getPlayerSprite(direction, true, i);
                assertNotNull(walk);
            }
        }
    }
}
