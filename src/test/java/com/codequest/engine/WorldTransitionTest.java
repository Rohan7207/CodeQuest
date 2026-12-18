package com.codequest.engine;

import com.codequest.model.InputState;
import com.codequest.model.Player;
import com.codequest.model.Room;
import com.codequest.model.TileMap;
import com.codequest.model.Transition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldTransitionTest {

    @Test
    void allDefaultWorldTransitionsHaveWalkableDestinationSpawns() {
        WorldManager world = WorldFactory.createDefaultWorld(GameEngine.DEFAULT_PLAYER_SIZE);

        assertEquals(3, world.getAllRegions().size());
        assertEquals(4, world.getAllRooms().size());

        for (Room room : world.getAllRooms()) {
            for (Transition transition : room.getTransitions()) {
                Room target = world.getRoom(transition.getTargetRoomId()).orElseThrow();
                assertFalse(
                        CollisionDetector.collidesWithSolidTile(
                                target.getTileMap(),
                                transition.getSpawnX(),
                                transition.getSpawnY(),
                                GameEngine.DEFAULT_PLAYER_SIZE,
                                GameEngine.DEFAULT_PLAYER_SIZE
                        ),
                        "Blocked spawn in room " + target.getId()
                );
            }
        }
    }

    @Test
    void transitionsBetweenRegionsRepositionPlayerAndCameraAndPreserveCollision() {
        WorldManager world = WorldFactory.createDefaultWorld(GameEngine.DEFAULT_PLAYER_SIZE);
        int tileSize = TileMap.DEFAULT_TILE_SIZE;
        double offset = (tileSize - GameEngine.DEFAULT_PLAYER_SIZE) / 2.0;

        // Place player one step west of the east exit (col 27, row 9) in woods_clearing
        Player player = new Player(
                26 * tileSize + offset,
                9 * tileSize + offset,
                GameEngine.DEFAULT_PLAYER_SIZE,
                GameEngine.DEFAULT_PLAYER_SIZE,
                200.0
        );
        InputState input = new InputState();
        Camera camera = new Camera(960, 640);
        GameEngine engine = new GameEngine(world, player, input, camera);

        assertEquals(WorldFactory.ROOM_WOODS_CLEARING, world.getCurrentRoom().getId());
        assertEquals(WorldFactory.REGION_WOODS, world.getCurrentRegion().getId());

        // Move east into transition at col 27, row 9 -> transitions to woods_grove at (1, 9)
        input.setRight(true);
        for (int i = 0; i < 6; i++) {
            engine.update(0.05);
        }

        assertEquals(WorldFactory.ROOM_WOODS_GROVE, world.getCurrentRoom().getId());
        assertEquals(1 * tileSize + offset, player.getX(), 12.0);
        assertEquals(9 * tileSize + offset, player.getY(), 1e-6);

        // Camera repositioned to clamp at left edge (x = 0) of woods_grove
        assertEquals(0.0, camera.getX(), 1e-6);

        // Verify collision still blocks walking into solid tree border at row 0 / col 0 above the path
        input.reset();
        player.setX(1 * tileSize + offset);
        player.setY(1 * tileSize + offset);
        input.setUp(true);
        for (int i = 0; i < 10; i++) {
            engine.update(0.05);
        }
        assertTrue(player.getY() >= tileSize);
        assertEquals((double) tileSize, player.getY(), 1e-6);

        // Walk south in woods_grove down column 13 to row 19 -> transitions to Ancient Ruins
        input.reset();
        player.setX(13 * tileSize + offset);
        player.setY(18 * tileSize + offset);
        input.setDown(true);
        for (int i = 0; i < 6; i++) {
            engine.update(0.05);
        }

        assertEquals(WorldFactory.ROOM_RUINS_COURTYARD, world.getCurrentRoom().getId());
        assertEquals(WorldFactory.REGION_RUINS, world.getCurrentRegion().getId());
        assertEquals(1 * tileSize + offset, player.getY(), 12.0);
        assertEquals(0.0, camera.getY(), 1e-6);
    }
}
