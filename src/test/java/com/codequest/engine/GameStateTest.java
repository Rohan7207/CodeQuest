package com.codequest.engine;

import com.codequest.model.Coin;
import com.codequest.model.GameState;
import com.codequest.model.InputState;
import com.codequest.model.Player;
import com.codequest.model.Region;
import com.codequest.model.Room;
import com.codequest.model.TileMap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GameStateTest {

    private GameEngine createTestEngine() {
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
        return new GameEngine(world, player, new InputState(), new Camera(960, 640));
    }

    @Test
    void pauseStopsMovementAndWorldUpdatesUntilResumed() {
        GameEngine engine = createTestEngine();
        assertEquals(GameState.PLAYING, engine.getGameState());

        engine.pause();
        assertEquals(GameState.PAUSED, engine.getGameState());

        double startX = engine.getPlayer().getX();
        engine.getInputState().setRight(true);
        engine.update(0.05);
        engine.update(0.05);

        // No movement or coin collection while paused
        assertEquals(startX, engine.getPlayer().getX(), 1e-6);
        assertEquals(0, engine.getPlayer().getCoinsCollected());
        assertFalse(engine.getPlayer().isMoving());

        engine.resume();
        assertEquals(GameState.PLAYING, engine.getGameState());
        engine.getInputState().setRight(true);
        engine.update(0.05);
        assertEquals(startX + 10.0, engine.getPlayer().getX(), 1e-6);
    }

    @Test
    void zeroHealthTriggersGameOverAndHaltsSimulation() {
        GameEngine engine = createTestEngine();

        engine.damagePlayer(100);
        assertEquals(0, engine.getPlayer().getCurrentHealth());
        assertEquals(GameState.GAME_OVER, engine.getGameState());

        // Cannot pause or move once game is over
        engine.pause();
        assertEquals(GameState.GAME_OVER, engine.getGameState());

        double xBefore = engine.getPlayer().getX();
        engine.getInputState().setRight(true);
        engine.update(0.05);
        assertEquals(xBefore, engine.getPlayer().getX(), 1e-6);
    }

    @Test
    void healingDuringGameOverDoesNotRestoreHealthOrChangeState() {
        GameEngine engine = createTestEngine();

        engine.damagePlayer(100);
        assertEquals(0, engine.getPlayer().getCurrentHealth());
        assertEquals(GameState.GAME_OVER, engine.getGameState());

        engine.healPlayer(50);
        assertEquals(0, engine.getPlayer().getCurrentHealth());
        assertEquals(GameState.GAME_OVER, engine.getGameState());
    }
}
