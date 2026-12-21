package com.codequest.engine;

import com.codequest.model.Coin;
import com.codequest.model.Direction;
import com.codequest.model.GameState;
import com.codequest.model.InputState;
import com.codequest.model.Player;
import com.codequest.model.Region;
import com.codequest.model.Room;
import com.codequest.model.TileMap;
import com.codequest.model.Transition;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Pure-Java game simulation engine responsible for updating player movement,
 * coin collection, room transitions, game state, and camera tracking.
 */
public class GameEngine {

    public static final double DEFAULT_PLAYER_SIZE = 32.0;
    public static final double DEFAULT_PLAYER_SPEED = 180.0;
    public static final double MAX_DELTA_SECONDS = 0.05;
    public static final int DEFAULT_VIEWPORT_WIDTH = 960;
    public static final int DEFAULT_VIEWPORT_HEIGHT = 640;

    private final WorldManager worldManager;
    private final Player player;
    private final InputState inputState;
    private final Camera camera;
    private GameState gameState;

    /**
     * Creates a game engine with the default three-region world and starting clearing position.
     */
    public GameEngine() {
        this(
                WorldFactory.createDefaultWorld(DEFAULT_PLAYER_SIZE),
                createDefaultPlayer(TileMap.DEFAULT_TILE_SIZE),
                new InputState(),
                new Camera(DEFAULT_VIEWPORT_WIDTH, DEFAULT_VIEWPORT_HEIGHT)
        );
    }

    /**
     * Creates a single-room game engine for isolated map testing.
     *
     * @param tileMap    tile map for the world
     * @param player     player entity
     * @param inputState movement input state
     */
    public GameEngine(TileMap tileMap, Player player, InputState inputState) {
        this(
                createSingleRoomWorld(Objects.requireNonNull(tileMap, "tileMap must not be null")),
                player,
                inputState,
                new Camera(DEFAULT_VIEWPORT_WIDTH, DEFAULT_VIEWPORT_HEIGHT)
        );
    }

    /**
     * Creates a game engine with explicit world manager, player, input state, and camera.
     *
     * @param worldManager world and room coordinator
     * @param player       player entity
     * @param inputState   movement input state
     * @param camera       viewport camera
     */
    public GameEngine(WorldManager worldManager, Player player, InputState inputState, Camera camera) {
        this.worldManager = Objects.requireNonNull(worldManager, "worldManager must not be null");
        this.player = Objects.requireNonNull(player, "player must not be null");
        this.inputState = Objects.requireNonNull(inputState, "inputState must not be null");
        this.camera = Objects.requireNonNull(camera, "camera must not be null");
        this.gameState = player.isAlive() ? GameState.PLAYING : GameState.GAME_OVER;
        centerCameraOnPlayer();
    }

    private static WorldManager createSingleRoomWorld(TileMap tileMap) {
        String regionId = "default_region";
        String roomId = "default_room";
        Region region = new Region(regionId, "Default Region", "Single-room test region", List.of(roomId));
        Room room = new Room(roomId, "Default Room", regionId, tileMap, List.of());
        return new WorldManager(List.of(region), List.of(room), roomId);
    }

    private static Player createDefaultPlayer(int tileSize) {
        double offset = (tileSize - DEFAULT_PLAYER_SIZE) / 2.0;
        // Spawn on stone plaza tile (14, 9) in Whispering Woods - Forest Clearing
        double startX = 14 * tileSize + offset;
        double startY = 9 * tileSize + offset;
        return new Player(startX, startY, DEFAULT_PLAYER_SIZE, DEFAULT_PLAYER_SIZE, DEFAULT_PLAYER_SPEED);
    }

    /**
     * Advances the simulation by {@code deltaSeconds} only when {@link GameState#PLAYING}.
     *
     * @param deltaSeconds elapsed frame time in seconds
     */
    public void update(double deltaSeconds) {
        if (!player.isAlive()) {
            triggerGameOver();
            return;
        }
        if (gameState != GameState.PLAYING || deltaSeconds <= 0) {
            return;
        }
        double dt = Math.min(deltaSeconds, MAX_DELTA_SECONDS);

        double dirX = inputState.getNormalizedX();
        double dirY = inputState.getNormalizedY();
        if (dirX == 0.0 && dirY == 0.0) {
            player.updateAnimation(false, dt);
            collectOverlappingCoins();
            centerCameraOnPlayer();
            return;
        }

        updateFacing(dirX, dirY);

        TileMap currentMap = worldManager.getCurrentTileMap();
        double prevX = player.getX();
        double prevY = player.getY();

        double dx = dirX * player.getSpeed() * dt;
        double dy = dirY * player.getSpeed() * dt;

        double resolvedX = CollisionDetector.resolveHorizontalMovement(
                currentMap,
                prevX,
                prevY,
                player.getWidth(),
                player.getHeight(),
                dx
        );
        player.setX(resolvedX);

        double resolvedY = CollisionDetector.resolveVerticalMovement(
                currentMap,
                resolvedX,
                prevY,
                player.getWidth(),
                player.getHeight(),
                dy
        );
        player.setY(resolvedY);

        boolean moved = Math.abs(resolvedX - prevX) > 1e-6 || Math.abs(resolvedY - prevY) > 1e-6;
        player.updateAnimation(moved, dt);

        collectOverlappingCoins();

        Optional<Transition> transition = worldManager.checkAndApplyTransition(player);
        if (transition.isPresent()) {
            inputState.reset();
            player.updateAnimation(false, 0.0);
        }

        centerCameraOnPlayer();
    }

    private void collectOverlappingCoins() {
        for (Coin coin : worldManager.getCurrentRoom().getCoins()) {
            if (!coin.isCollected()
                    && coin.intersects(player.getX(), player.getY(), player.getWidth(), player.getHeight())
                    && coin.collect()) {
                player.addCoins(coin.getValue());
            }
        }
    }

    /**
     * Applies damage to the player and transitions to {@link GameState#GAME_OVER} if health reaches zero.
     *
     * @param amount non-negative damage points
     */
    public void damagePlayer(int amount) {
        if (gameState == GameState.GAME_OVER) {
            return;
        }
        player.takeDamage(amount);
        if (!player.isAlive()) {
            triggerGameOver();
        }
    }

    /**
     * Heals the player while alive.
     *
     * @param amount non-negative heal points
     */
    public void healPlayer(int amount) {
        if (gameState == GameState.GAME_OVER) {
            return;
        }
        player.heal(amount);
    }

    /**
     * Pauses the game if currently playing and clears held input state.
     */
    public void pause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
            inputState.reset();
            player.updateAnimation(false, 0.0);
        }
    }

    /**
     * Resumes the game if currently paused.
     */
    public void resume() {
        if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
            inputState.reset();
        }
    }

    /**
     * Toggles between {@link GameState#PLAYING} and {@link GameState#PAUSED}.
     */
    public void togglePause() {
        if (gameState == GameState.PLAYING) {
            pause();
        } else if (gameState == GameState.PAUSED) {
            resume();
        }
    }

    private void triggerGameOver() {
        gameState = GameState.GAME_OVER;
        inputState.reset();
        player.updateAnimation(false, 0.0);
    }

    /**
     * Repositions the camera on the player within the current room's map bounds.
     */
    public void centerCameraOnPlayer() {
        TileMap currentMap = worldManager.getCurrentTileMap();
        camera.centerOn(
                player.getCenterX(),
                player.getCenterY(),
                currentMap.getPixelWidth(),
                currentMap.getPixelHeight()
        );
    }

    private void updateFacing(double dirX, double dirY) {
        if (Math.abs(dirX) >= Math.abs(dirY)) {
            player.setFacing(dirX > 0 ? Direction.RIGHT : Direction.LEFT);
        } else {
            player.setFacing(dirY > 0 ? Direction.DOWN : Direction.UP);
        }
    }

    public GameState getGameState() {
        return gameState;
    }

    public WorldManager getWorldManager() {
        return worldManager;
    }

    public TileMap getTileMap() {
        return worldManager.getCurrentTileMap();
    }

    public Player getPlayer() {
        return player;
    }

    public InputState getInputState() {
        return inputState;
    }

    public Camera getCamera() {
        return camera;
    }
}
