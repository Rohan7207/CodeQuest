package com.codequest.engine;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.codequest.model.Coin;
import com.codequest.model.InputState;
import com.codequest.model.Player;
import com.codequest.model.Region;
import com.codequest.model.Room;
import com.codequest.model.TileMap;
import com.codequest.model.Transition;

class CoinCollectionTest {

    @Test
    void playerCollectsCoinOnceOnOverlapAndCannotRecollect() {
        TileMap map = TileMap.fromAscii(new String[]{
                "#####",
                "#GGG#",
                "#GGG#",
                "#####"
        }, 48);
        Coin coin = Coin.atTile(2, 1, 48);
        Room room = new Room("r1", "Test Room", "reg1", map, List.of(), List.of(coin));
        Region region = new Region("reg1", "Test Region", "Desc", List.of("r1"));
        WorldManager world = new WorldManager(List.of(region), List.of(room), "r1");

        Player player = new Player(56, 56, 32, 32, 200.0);
        InputState input = new InputState();
        GameEngine engine = new GameEngine(world, player, input, new Camera(960, 640));

        assertEquals(0, player.getCoinsCollected());
        assertFalse(coin.isCollected());

        // Move right onto tile (2, 1) where the coin is placed
        input.setRight(true);
        for (int i = 0; i < 6; i++) {
            engine.update(0.05);
        }

        assertTrue(coin.isCollected());
        assertEquals(1, player.getCoinsCollected());

        // Move left and back right over the same coin spot
        input.reset();
        input.setLeft(true);
        for (int i = 0; i < 6; i++) {
            engine.update(0.05);
        }
        input.reset();
        input.setRight(true);
        for (int i = 0; i < 6; i++) {
            engine.update(0.05);
        }

        assertFalse(coin.collect());
        assertEquals(1, player.getCoinsCollected());
    }

    @Test
    void allCoinsInDefaultWorldArePlacedOnWalkableTiles() {
        WorldManager world = WorldFactory.createDefaultWorld(GameEngine.DEFAULT_PLAYER_SIZE);
        for (Room room : world.getAllRooms()) {
            assertFalse(room.getCoins().isEmpty(), "Expected coins in room " + room.getId());
            for (Coin coin : room.getCoins()) {
                assertFalse(
                        CollisionDetector.collidesWithSolidTile(
                                room.getTileMap(),
                                coin.getX(),
                                coin.getY(),
                                coin.getSize(),
                                coin.getSize()
                        ),
                        "Coin placed on solid tile in room " + room.getId()
                );
            }
        }
    }

    @Test
    void collectedCoinsRemainCollectedAfterRoomTransitionAndReturn() {
        int tileSize = 48;
        TileMap map1 = TileMap.fromAscii(new String[]{
                "#####",
                "#GGGD",
                "#####"
        }, tileSize);
        TileMap map2 = TileMap.fromAscii(new String[]{
                "#####",
                "DGGG#",
                "#####"
        }, tileSize);

        Coin room1Coin = Coin.atTile(2, 1, tileSize);
        Room room1 = new Room(
                "r1",
                "Room 1",
                "reg1",
                map1,
                List.of(Transition.atTile(4, 1, tileSize, "r2", 1, 1, 32.0)),
                List.of(room1Coin)
        );
        Room room2 = new Room(
                "r2",
                "Room 2",
                "reg1",
                map2,
                List.of(Transition.atTile(0, 1, tileSize, "r1", 3, 1, 32.0)),
                List.of()
        );
        Region region = new Region("reg1", "Test Region", "Desc", List.of("r1", "r2"));
        WorldManager world = new WorldManager(List.of(region), List.of(room1, room2), "r1");

        double offset = (tileSize - 32.0) / 2.0;
        Player player = new Player(1 * tileSize + offset, 1 * tileSize + offset, 32.0, 32.0, 200.0);
        InputState input = new InputState();
        GameEngine engine = new GameEngine(world, player, input, new Camera(960, 640));

        // Walk east in room 1: collect coin at col 2, continue into exit at col 4 -> room 2
        input.setRight(true);
        for (int i = 0; i < 16; i++) {
            engine.update(0.05);
            if ("r2".equals(world.getCurrentRoom().getId())) {
                break;
            }
        }
        assertEquals("r2", world.getCurrentRoom().getId());
        assertTrue(room1Coin.isCollected());
        assertEquals(1, player.getCoinsCollected());

        // Return west into room 1 and walk back over col 2
        input.reset();
    input.setLeft(true);

    for (int i = 0; i < 10; i++) {
        engine.update(0.05);

        if ("r1".equals(world.getCurrentRoom().getId())) {
            break;
        }
    }
        assertEquals("r1", world.getCurrentRoom().getId());

        input.reset();
        input.setLeft(true);
        for (int i = 0; i < 8; i++) {
            engine.update(0.05);
        }

        assertTrue(room1Coin.isCollected());
        assertEquals(1, player.getCoinsCollected());
    }
}
