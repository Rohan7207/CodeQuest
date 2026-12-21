package com.codequest.ui;

import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.codequest.engine.Camera;
import com.codequest.engine.GameEngine;
import com.codequest.engine.WorldFactory;
import com.codequest.model.Coin;
import com.codequest.model.GameState;
import com.codequest.model.Player;
import com.codequest.model.Room;
import com.codequest.model.TileMap;

class GamePanelTest {

    @Test
    void pauseAndResumeToggleTimerOverlayAndStateOnEdt() throws Exception {
        AtomicInteger backToMenuCount = new AtomicInteger();

        SwingUtilities.invokeAndWait(() -> {
            GamePanel panel = new GamePanel(backToMenuCount::incrementAndGet);
            try {
                panel.start();
                assertTrue(panel.isRunning());
                assertEquals(GameState.PLAYING, panel.getEngine().getGameState());
                assertFalse(panel.isPauseOverlayVisible());

                panel.pauseGame();
                assertFalse(panel.isRunning());
                assertEquals(GameState.PAUSED, panel.getEngine().getGameState());
                assertTrue(panel.isPauseOverlayVisible());

                panel.getResumeButton().doClick();
                assertTrue(panel.isRunning());
                assertEquals(GameState.PLAYING, panel.getEngine().getGameState());
                assertFalse(panel.isPauseOverlayVisible());

                panel.pauseGame();
                panel.getPauseMenuReturnButton().doClick();
            } finally {
                panel.cleanup();
            }
        });

        assertEquals(1, backToMenuCount.get());
    }

    @Test
    void resetGameRestoresPlayerWorldCameraStateAndOverlaysOnEdt() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GamePanel panel = new GamePanel(() -> {});
            try {
                panel.start();
                GameEngine engine = panel.getEngine();
                Player player = engine.getPlayer();

                // Damage player, collect a coin, move player/camera, and pause
                engine.damagePlayer(45);
                Coin firstCoin = engine.getWorldManager().getCurrentRoom().getCoins().get(0);
                player.setX(firstCoin.getX());
                player.setY(firstCoin.getY());
                engine.update(0.05);
                assertTrue(firstCoin.isCollected());
                assertEquals(1, player.getCoinsCollected());
                assertEquals(55, player.getCurrentHealth());

                panel.pauseGame();
                assertTrue(panel.isPauseOverlayVisible());
                assertEquals(GameState.PAUSED, engine.getGameState());

                panel.resetGame();

                GameEngine resetEngine = panel.getEngine();
                Player resetPlayer = resetEngine.getPlayer();
                int tileSize = TileMap.DEFAULT_TILE_SIZE;
                double offset = (tileSize - GameEngine.DEFAULT_PLAYER_SIZE) / 2.0;
                double expectedX = 14 * tileSize + offset;
                double expectedY = 9 * tileSize + offset;

                assertEquals(resetPlayer.getMaxHealth(), resetPlayer.getCurrentHealth());
                assertEquals(0, resetPlayer.getCoinsCollected());
                assertEquals(GameState.PLAYING, resetEngine.getGameState());
                assertFalse(panel.isPauseOverlayVisible());
                assertFalse(panel.isGameOverOverlayVisible());
                assertFalse(panel.isRunning());

                assertEquals(WorldFactory.REGION_WOODS, resetEngine.getWorldManager().getCurrentRegion().getId());
                assertEquals(WorldFactory.ROOM_WOODS_CLEARING, resetEngine.getWorldManager().getCurrentRoom().getId());
                assertEquals(expectedX, resetPlayer.getX(), 1e-6);
                assertEquals(expectedY, resetPlayer.getY(), 1e-6);

                Camera expectedCamera = new Camera(
                        resetEngine.getCamera().getViewportWidth(),
                        resetEngine.getCamera().getViewportHeight()
                );
                TileMap map = resetEngine.getTileMap();
                expectedCamera.centerOn(
                        resetPlayer.getCenterX(),
                        resetPlayer.getCenterY(),
                        map.getPixelWidth(),
                        map.getPixelHeight()
                );
                assertEquals(expectedCamera.getX(), resetEngine.getCamera().getX(), 1e-6);
                assertEquals(expectedCamera.getY(), resetEngine.getCamera().getY(), 1e-6);

                for (Room room : resetEngine.getWorldManager().getAllRooms()) {
                    for (Coin coin : room.getCoins()) {
                        assertFalse(coin.isCollected(), "Coin should be reset in room " + room.getId());
                    }
                }
            } finally {
                panel.cleanup();
            }
        });
    }

    @Test
    void gameOverStopsTimerDisplaysOverlayAndReturnsToMenuOnEdt() throws Exception {
        AtomicInteger backToMenuCount = new AtomicInteger();

        SwingUtilities.invokeAndWait(() -> {
            GamePanel panel = new GamePanel(backToMenuCount::incrementAndGet);
            try {
                panel.start();
                assertTrue(panel.isRunning());

                panel.getEngine().damagePlayer(panel.getEngine().getPlayer().getMaxHealth());
                assertEquals(GameState.GAME_OVER, panel.getEngine().getGameState());

                panel.start();
                assertFalse(panel.isRunning());
                assertTrue(panel.isGameOverOverlayVisible());
                assertFalse(panel.isPauseOverlayVisible());

                panel.getGameOverReturnButton().doClick();
            } finally {
                panel.cleanup();
            }
        });

        assertEquals(1, backToMenuCount.get());
    }
}
