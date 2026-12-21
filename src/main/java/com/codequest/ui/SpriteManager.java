package com.codequest.ui;

import com.codequest.model.Direction;
import com.codequest.model.Player;
import com.codequest.model.TileType;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Centralized sprite resource loader and cache for tiles and player animations.
 * Attempts to load classpath PNG assets first and falls back gracefully to
 * generated pixel-art placeholder sprites when files are not present.
 */
public final class SpriteManager {

    private final Map<TileType, BufferedImage> tileSprites;
    private final Map<Direction, BufferedImage[]> playerIdleSprites;
    private final Map<Direction, BufferedImage[]> playerWalkSprites;
    private final BufferedImage coinSprite;

    /**
     * Loads and caches all tile, item, and character sprites once at initialization.
     */
    public SpriteManager() {
        this.tileSprites = new EnumMap<>(TileType.class);
        this.playerIdleSprites = new EnumMap<>(Direction.class);
        this.playerWalkSprites = new EnumMap<>(Direction.class);

        loadTileSprites();
        loadPlayerSprites();
        BufferedImage loadedCoin = tryLoadImage("/sprites/items/coin.png");
        this.coinSprite = loadedCoin != null ? loadedCoin : PixelArtSprites.createCoinSprite();
    }

    private void loadTileSprites() {
        for (TileType type : TileType.values()) {
            String path = "/sprites/tiles/" + type.name().toLowerCase(Locale.ROOT) + ".png";
            BufferedImage loaded = tryLoadImage(path);
            tileSprites.put(type, loaded != null ? loaded : PixelArtSprites.createTileSprite(type));
        }
    }

    private void loadPlayerSprites() {
        for (Direction direction : Direction.values()) {
            String dirName = direction.name().toLowerCase(Locale.ROOT);

            BufferedImage[] idleFrames = new BufferedImage[Player.IDLE_FRAME_COUNT];
            for (int i = 0; i < idleFrames.length; i++) {
                String path = "/sprites/player/" + dirName + "_idle_" + i + ".png";
                BufferedImage loaded = tryLoadImage(path);
                idleFrames[i] = loaded != null
                        ? loaded
                        : PixelArtSprites.createPlayerSprite(direction, false, i);
            }
            playerIdleSprites.put(direction, idleFrames);

            BufferedImage[] walkFrames = new BufferedImage[Player.WALK_FRAME_COUNT];
            for (int i = 0; i < walkFrames.length; i++) {
                String path = "/sprites/player/" + dirName + "_walk_" + i + ".png";
                BufferedImage loaded = tryLoadImage(path);
                walkFrames[i] = loaded != null
                        ? loaded
                        : PixelArtSprites.createPlayerSprite(direction, true, i);
            }
            playerWalkSprites.put(direction, walkFrames);
        }
    }

    private BufferedImage tryLoadImage(String resourcePath) {
        try (InputStream stream = SpriteManager.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                return null;
            }
            return ImageIO.read(stream);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Returns the cached sprite for the given tile type.
     *
     * @param type tile type
     * @return cached {@link BufferedImage}
     */
    public BufferedImage getTileSprite(TileType type) {
        Objects.requireNonNull(type, "type must not be null");
        return tileSprites.get(type);
    }

    /**
     * Returns the cached sprite frame for the player's current facing direction and animation state.
     *
     * @param direction facing direction
     * @param moving    whether the player is walking
     * @param frame     animation frame index
     * @return cached {@link BufferedImage}
     */
    public BufferedImage getPlayerSprite(Direction direction, boolean moving, int frame) {
        Objects.requireNonNull(direction, "direction must not be null");
        BufferedImage[] frames = moving
                ? playerWalkSprites.get(direction)
                : playerIdleSprites.get(direction);
        int safeIndex = Math.floorMod(frame, frames.length);
        return frames[safeIndex];
    }

    /**
     * Returns the cached coin sprite.
     *
     * @return cached coin {@link BufferedImage}
     */
    public BufferedImage getCoinSprite() {
        return coinSprite;
    }
}
