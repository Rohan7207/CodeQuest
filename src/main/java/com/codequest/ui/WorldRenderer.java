package com.codequest.ui;

import com.codequest.engine.Camera;
import com.codequest.engine.GameEngine;
import com.codequest.engine.WorldManager;
import com.codequest.model.Player;
import com.codequest.model.Region;
import com.codequest.model.Room;
import com.codequest.model.TileMap;
import com.codequest.model.Transition;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Objects;

/**
 * Renders the visible 2D pixel-art tile world, exit markers, animated player,
 * and screen-space HUD using {@link Camera} world-to-screen coordinate transforms.
 */
public final class WorldRenderer {

    private static final Color VIEWPORT_BG = new Color(16, 22, 32);
    private static final Color TRANSITION_GLOW = new Color(234, 192, 92, 70);
    private static final Color TRANSITION_BORDER = new Color(250, 218, 120, 150);
    private static final Color HUD_BG = new Color(16, 22, 32, 215);
    private static final Color HUD_BORDER = new Color(180, 146, 78, 170);
    private static final Color HUD_TEXT = new Color(248, 244, 232);
    private static final Font HUD_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Font LOCATION_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 13);

    private final SpriteManager spriteManager;

    /**
     * Creates a renderer backed by a centralized {@link SpriteManager}.
     */
    public WorldRenderer() {
        this(new SpriteManager());
    }

    /**
     * Creates a renderer using the provided {@link SpriteManager}.
     *
     * @param spriteManager centralized sprite cache
     */
    public WorldRenderer(SpriteManager spriteManager) {
        this.spriteManager = Objects.requireNonNull(spriteManager, "spriteManager must not be null");
    }

    /**
     * Renders the current {@link GameEngine} state into the given graphics context.
     *
     * @param g2             Java2D graphics context
     * @param engine         simulation engine state
     * @param viewportWidth  panel width in pixels
     * @param viewportHeight panel height in pixels
     */
    public void render(Graphics2D g2, GameEngine engine, int viewportWidth, int viewportHeight) {
        Objects.requireNonNull(g2, "g2 must not be null");
        Objects.requireNonNull(engine, "engine must not be null");

        if (viewportWidth <= 0 || viewportHeight <= 0) {
            return;
        }

        Camera camera = engine.getCamera();
        if (camera.getViewportWidth() != viewportWidth || camera.getViewportHeight() != viewportHeight) {
            camera.setViewportSize(viewportWidth, viewportHeight);
            engine.centerCameraOnPlayer();
        }

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        g2.setColor(VIEWPORT_BG);
        g2.fillRect(0, 0, viewportWidth, viewportHeight);

        WorldManager worldManager = engine.getWorldManager();
        Room room = worldManager.getCurrentRoom();
        Region region = worldManager.getCurrentRegion();
        TileMap map = room.getTileMap();
        Player player = engine.getPlayer();

        drawVisibleTiles(g2, map, camera, viewportWidth, viewportHeight);
        drawTransitionMarkers(g2, room, camera, viewportWidth, viewportHeight);
        drawPlayer(g2, player, camera, map.getTileSize());

        // Screen-space HUD (independent of camera movement)
        drawLocationHud(g2, region.getName() + " — " + room.getName());
        drawControlsHud(g2, viewportHeight);
    }

    private void drawVisibleTiles(
            Graphics2D g2,
            TileMap map,
            Camera camera,
            int viewportWidth,
            int viewportHeight
    ) {
        int tileSize = map.getTileSize();
        double camX = camera.getX();
        double camY = camera.getY();

        int startCol = Math.max(0, (int) Math.floor(camX / tileSize));
        int endCol = Math.min(map.getColumns() - 1, (int) Math.floor((camX + viewportWidth) / tileSize));
        int startRow = Math.max(0, (int) Math.floor(camY / tileSize));
        int endRow = Math.min(map.getRows() - 1, (int) Math.floor((camY + viewportHeight) / tileSize));

        for (int row = startRow; row <= endRow; row++) {
            for (int col = startCol; col <= endCol; col++) {
                int screenX = (int) Math.round(camera.worldToScreenX(col * (double) tileSize));
                int screenY = (int) Math.round(camera.worldToScreenY(row * (double) tileSize));
                BufferedImage sprite = spriteManager.getTileSprite(map.getTile(col, row));
                g2.drawImage(sprite, screenX, screenY, tileSize, tileSize, null);
            }
        }
    }

    private void drawTransitionMarkers(
            Graphics2D g2,
            Room room,
            Camera camera,
            int viewportWidth,
            int viewportHeight
    ) {
        for (Transition transition : room.getTransitions()) {
            int screenX = (int) Math.round(camera.worldToScreenX(transition.getTriggerX()));
            int screenY = (int) Math.round(camera.worldToScreenY(transition.getTriggerY()));
            int width = (int) Math.round(transition.getTriggerWidth());
            int height = (int) Math.round(transition.getTriggerHeight());

            if (screenX + width < 0 || screenX > viewportWidth
                    || screenY + height < 0 || screenY > viewportHeight) {
                continue;
            }

            g2.setColor(TRANSITION_GLOW);
            g2.fillRect(screenX + 4, screenY + 4, width - 8, height - 8);
            g2.setColor(TRANSITION_BORDER);
            g2.drawRect(screenX + 4, screenY + 4, width - 9, height - 9);
        }
    }

    private void drawPlayer(Graphics2D g2, Player player, Camera camera, int spriteDisplaySize) {
        BufferedImage sprite = spriteManager.getPlayerSprite(
                player.getFacing(),
                player.isMoving(),
                player.getAnimationFrame()
        );

        double worldSpriteX = player.getCenterX() - spriteDisplaySize / 2.0;
        double worldSpriteY = player.getY() + player.getHeight() - spriteDisplaySize;

        int screenX = (int) Math.round(camera.worldToScreenX(worldSpriteX));
        int screenY = (int) Math.round(camera.worldToScreenY(worldSpriteY));
        g2.drawImage(sprite, screenX, screenY, spriteDisplaySize, spriteDisplaySize, null);
    }

    private void drawLocationHud(Graphics2D g2, String locationText) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(LOCATION_FONT);
        int paddingX = 12;
        int boxWidth = g2.getFontMetrics().stringWidth(locationText) + paddingX * 2;
        int boxHeight = 28;
        int x = 14;
        int y = 12;

        g2.setColor(HUD_BG);
        g2.fillRoundRect(x, y, boxWidth, boxHeight, 8, 8);
        g2.setColor(HUD_BORDER);
        g2.drawRoundRect(x, y, boxWidth, boxHeight, 8, 8);
        g2.setColor(HUD_TEXT);
        g2.drawString(locationText, x + paddingX, y + 19);
    }

    private void drawControlsHud(Graphics2D g2, int viewportHeight) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        String text = "Move: WASD / Arrow Keys   |   Menu: Esc";
        g2.setFont(HUD_FONT);
        int paddingX = 12;
        int boxWidth = g2.getFontMetrics().stringWidth(text) + paddingX * 2;
        int boxHeight = 28;
        int x = 14;
        int y = viewportHeight - boxHeight - 14;

        g2.setColor(HUD_BG);
        g2.fillRoundRect(x, y, boxWidth, boxHeight, 8, 8);
        g2.setColor(HUD_BORDER);
        g2.drawRoundRect(x, y, boxWidth, boxHeight, 8, 8);
        g2.setColor(HUD_TEXT);
        g2.drawString(text, x + paddingX, y + 19);
    }
}
