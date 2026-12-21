package com.codequest.ui;

import com.codequest.model.Direction;
import com.codequest.model.TileType;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Generates original 16x16 pixel-art placeholder sprites for tiles and the adventurer character.
 */
final class PixelArtSprites {

    static final int SPRITE_SIZE = 16;

    private static final Map<Character, Color> TILE_PALETTE = Map.ofEntries(
            Map.entry('.', new Color(0, 0, 0, 0)),
            Map.entry('g', new Color(74, 142, 62)),
            Map.entry('G', new Color(92, 166, 74)),
            Map.entry('d', new Color(56, 114, 48)),
            Map.entry('p', new Color(168, 128, 86)),
            Map.entry('P', new Color(190, 148, 102)),
            Map.entry('b', new Color(138, 102, 66)),
            Map.entry('s', new Color(132, 142, 154)),
            Map.entry('S', new Color(162, 172, 184)),
            Map.entry('k', new Color(98, 108, 120)),
            Map.entry('w', new Color(46, 116, 178)),
            Map.entry('W', new Color(74, 150, 212)),
            Map.entry('l', new Color(152, 212, 248)),
            Map.entry('t', new Color(36, 92, 42)),
            Map.entry('T', new Color(54, 126, 56)),
            Map.entry('L', new Color(82, 162, 76)),
            Map.entry('r', new Color(112, 82, 54)),
            Map.entry('R', new Color(116, 124, 134)),
            Map.entry('Q', new Color(156, 164, 176)),
            Map.entry('q', new Color(84, 92, 102)),
            Map.entry('f', new Color(244, 212, 72)),
            Map.entry('F', new Color(224, 96, 118)),
            Map.entry('v', new Color(248, 250, 252)),
            Map.entry('c', new Color(180, 124, 24)),
            Map.entry('C', new Color(238, 186, 48)),
            Map.entry('y', new Color(254, 232, 122))
    );

    private static final Map<Character, Color> HERO_PALETTE = Map.ofEntries(
            Map.entry('.', new Color(0, 0, 0, 0)),
            Map.entry('o', new Color(24, 28, 38)),
            Map.entry('h', new Color(108, 66, 38)),
            Map.entry('H', new Color(142, 90, 52)),
            Map.entry('s', new Color(240, 198, 160)),
            Map.entry('e', new Color(28, 36, 52)),
            Map.entry('t', new Color(44, 124, 96)),
            Map.entry('T', new Color(62, 158, 122)),
            Map.entry('c', new Color(172, 56, 56)),
            Map.entry('C', new Color(204, 76, 72)),
            Map.entry('g', new Color(216, 172, 64)),
            Map.entry('b', new Color(78, 52, 34)),
            Map.entry('p', new Color(56, 68, 92))
    );

    private PixelArtSprites() {
    }

    static BufferedImage createCoinSprite() {
        return fromPattern(new String[]{
                "................",
                ".....cccccc.....",
                "...ccCCCCCCcc...",
                "..cCCyyyyyyCCc..",
                "..cCyCCyyCCyCc..",
                ".cCCyCyCCyCyCCc.",
                ".cCCyCyCCyCyCCc.",
                ".cCCyCyCCyCyCCc.",
                ".cCCyCyCCyCyCCc.",
                ".cCCyCyCCyCyCCc.",
                "..cCyCCyyCCyCc..",
                "..cCCyyyyyyCCc..",
                "...ccCCCCCCcc...",
                ".....cccccc.....",
                "................",
                "................"
        }, TILE_PALETTE);
    }

    static BufferedImage createTileSprite(TileType type) {
        return switch (type) {
            case GRASS -> createGrassTile();
            case PATH, DIRT_PATH -> createDirtPathTile();
            case STONE_PATH -> createStonePathTile();
            case WATER -> createWaterTile();
            case TREE -> createTreeTile();
            case ROCK -> createRockTile();
            case WALL -> createWallTile();
            case WILDFLOWER -> createWildflowerTile();
        };
    }

    static BufferedImage createPlayerSprite(Direction direction, boolean moving, int frame) {
        int bobY = (!moving && frame == 1) || (moving && (frame == 1 || frame == 3)) ? 1 : 0;
        int stride = moving ? (frame == 1 ? -1 : (frame == 3 ? 1 : 0)) : 0;

        String[] base = switch (direction) {
            case DOWN -> new String[]{
                    ".....oooooo.....",
                    "....oHHHHHHo....",
                    "...oHHHHHHHHo...",
                    "...ohssssssho...",
                    "...ohseseseho...",
                    "....osssssso....",
                    "...ooCCCCCCoo...",
                    "..oCCTTTTTTCCo..",
                    "..oCTTTTTTTTCoo.",
                    "..oCooTTTTCoo...",
                    "...o..gggg..o...",
                    ".....oppppo.....",
                    ".....op..po.....",
                    ".....ob..bo.....",
                    "................",
                    "................"
            };
            case UP -> new String[]{
                    ".....oooooo.....",
                    "....oHHHHHHo....",
                    "...oHHHHHHHHo...",
                    "...ohhhhhhhho...",
                    "...ohhhhhhhho...",
                    "....ohhhhhho....",
                    "...ooCCCCCCoo...",
                    "..oCCCCCCCCCCo..",
                    "..oCCCCCCCCCCo..",
                    "..oCCoCCCCoCCo..",
                    "...o..CCCC..o...",
                    ".....oppppo.....",
                    ".....op..po.....",
                    ".....ob..bo.....",
                    "................",
                    "................"
            };
            case LEFT -> new String[]{
                    ".....oooooo.....",
                    "....oHHHHHHo....",
                    "...oHHHHHHHHo...",
                    "...ohssssssho...",
                    "...ohsessshho...",
                    "....osssshho....",
                    "....ooCCCCoo....",
                    "...oCTTTTTCCo...",
                    "...oCTTTTTCCo...",
                    "....ooTTTTCCo...",
                    ".....oggggo.....",
                    ".....oppppo.....",
                    ".....op..po.....",
                    ".....ob..bo.....",
                    "................",
                    "................"
            };
            case RIGHT -> new String[]{
                    ".....oooooo.....",
                    "....oHHHHHHo....",
                    "...oHHHHHHHHo...",
                    "...ohssssssho...",
                    "...ohhhssseso...",
                    "....ohhsssso....",
                    "....ooCCCCoo....",
                    "...oCCTTTTTCo...",
                    "...oCCTTTTTCo...",
                    "....oCCTTTToo...",
                    ".....oggggo.....",
                    ".....oppppo.....",
                    ".....op..po.....",
                    ".....ob..bo.....",
                    "................",
                    "................"
            };
        };

        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        try {
            // Subtle ground shadow
            g2.setColor(new Color(0, 0, 0, 75));
            g2.fillRect(4, 14, 8, 2);

            for (int y = 0; y < SPRITE_SIZE; y++) {
                String row = base[y];
                int targetY = y + bobY;
                if (targetY < 0 || targetY >= SPRITE_SIZE) {
                    continue;
                }
                for (int x = 0; x < SPRITE_SIZE; x++) {
                    char ch = row.charAt(x);
                    if (ch == '.') {
                        continue;
                    }
                    int targetX = x;
                    if (y >= 12 && stride != 0) {
                        if (x < 8 && stride < 0) {
                            targetY = Math.max(0, targetY - 1);
                        } else if (x >= 8 && stride > 0) {
                            targetY = Math.max(0, targetY - 1);
                        }
                    }
                    Color color = HERO_PALETTE.get(ch);
                    if (color != null) {
                        g2.setColor(color);
                        g2.fillRect(targetX, targetY, 1, 1);
                    }
                }
            }
        } finally {
            g2.dispose();
        }
        return img;
    }

    private static BufferedImage createGrassTile() {
        BufferedImage img = fillBase(TILE_PALETTE.get('g'));
        int[][] speckles = {
                {2, 3}, {11, 2}, {6, 8}, {13, 11}, {3, 13}, {9, 14}
        };
        for (int[] p : speckles) {
            img.setRGB(p[0], p[1], TILE_PALETTE.get('G').getRGB());
        }
        img.setRGB(2, 4, TILE_PALETTE.get('d').getRGB());
        img.setRGB(11, 3, TILE_PALETTE.get('d').getRGB());
        img.setRGB(13, 12, TILE_PALETTE.get('d').getRGB());
        return img;
    }

    private static BufferedImage createDirtPathTile() {
        BufferedImage img = fillBase(TILE_PALETTE.get('p'));
        int[][] light = {{2, 2}, {9, 4}, {5, 10}, {13, 8}, {10, 13}};
        int[][] dark = {{4, 5}, {12, 2}, {7, 13}, {1, 11}, {14, 14}};
        for (int[] p : light) {
            img.setRGB(p[0], p[1], TILE_PALETTE.get('P').getRGB());
        }
        for (int[] p : dark) {
            img.setRGB(p[0], p[1], TILE_PALETTE.get('b').getRGB());
        }
        return img;
    }

    private static BufferedImage createStonePathTile() {
        return fromPattern(new String[]{
                "kkkkkkkkkkkkkkkk",
                "kSSSSSSkSSSSSSSk",
                "kSssssSkSsssssSk",
                "kSssssSkSsssssSk",
                "kSSSSSSkSSSSSSSk",
                "kkkkkkkkkkkkkkkk",
                "kSSSkSSSSSSSkSSk",
                "kSsskSsssssSkSsk",
                "kSsskSsssssSkSsk",
                "kSSSkSSSSSSSkSSk",
                "kkkkkkkkkkkkkkkk",
                "kSSSSSSSkSSSSSSk",
                "kSsssssSkSssssSk",
                "kSsssssSkSssssSk",
                "kSSSSSSSkSSSSSSk",
                "kkkkkkkkkkkkkkkk"
        }, TILE_PALETTE);
    }

    private static BufferedImage createWaterTile() {
        return fromPattern(new String[]{
                "wwwwwwwwwwwwwwww",
                "wWWllWWWWwwwwwww",
                "wwwwwwwwwwWWllWw",
                "wwwwWWWWwwwwwwww",
                "wWWwwwwwwwllWWww",
                "wwwwwwwwwwwwwwww",
                "wwwllWWwwwwwwwww",
                "wwwwwwwwwWWllWWw",
                "wwwwwwwwwwwwwwww",
                "wWWllWWwwwwwwwww",
                "wwwwwwwwwwWWWWww",
                "wwwwWWWWwwwwwwww",
                "wwwwwwwwwwllWWww",
                "wllWWwwwwwwwwwww",
                "wwwwwwwwWWWWwwww",
                "wwwwwwwwwwwwwwww"
        }, TILE_PALETTE);
    }

    private static BufferedImage createTreeTile() {
        return fromPattern(new String[]{
                "gggggttttttggggg",
                "gggttTTTTTTttggg",
                "ggttTTLLLLTTttgg",
                "gttTTLLLLLLTTttg",
                "gtTTLLTTTTLLTTtg",
                "gtTTTttttttTTTtg",
                "gtTTTTLLLLTTTTtg",
                "gttTTTTTTTTTTttg",
                "ggtttTTTTTTtttgg",
                "ggggttttttttgggg",
                "ggggggrrrrgggggg",
                "ggggggrrrrgggggg",
                "ggggggrrrrgggggg",
                "gggdddrrrrdddggg",
                "gggggggggggggggg",
                "gggggggggggggggg"
        }, TILE_PALETTE);
    }

    private static BufferedImage createRockTile() {
        return fromPattern(new String[]{
                "gggggggggggggggg",
                "gggggggggggggggg",
                "gggggqqqqqqggggg",
                "gggqqQQQQQQqqggg",
                "ggqQQQRRRRQQQqgg",
                "ggqQQRRRRRRQQqgg",
                "gqQQRRRRRRRRQQqg",
                "gqQRRRRRRRRRRQqg",
                "gqRRRRRRRRRRRRqg",
                "gqRRRRqqqqRRRRqg",
                "ggqqRRqRRqRRqqgg",
                "gggqqqqqqqqqqggg",
                "ggggddddddddgggg",
                "gggggggggggggggg",
                "gggggggggggggggg",
                "gggggggggggggggg"
        }, TILE_PALETTE);
    }

    private static BufferedImage createWallTile() {
        return fromPattern(new String[]{
                "qqqqqqqqqqqqqqqq",
                "qQQQQQQqQQQQQQQq",
                "qQRRRRRqQRRRRRsq",
                "qQRRRRRqQRRRRRsq",
                "qqqqqqqqqqqqqqqq",
                "qQQQqQQQQQQqQQQq",
                "qQRsqQRRRRsqQRsq",
                "qQRsqQRRRRsqQRsq",
                "qqqqqqqqqqqqqqqq",
                "qQQQQQQqQQQQQQQq",
                "qQRRRRsqQRRRRRsq",
                "qQRRRRsqQRRRRRsq",
                "qqqqqqqqqqqqqqqq",
                "qQQQqQQQQQQqQQQq",
                "qQRsqQRRRRsqQRsq",
                "qqqqqqqqqqqqqqqq"
        }, TILE_PALETTE);
    }

    private static BufferedImage createWildflowerTile() {
        BufferedImage img = createGrassTile();
        int[][] yellowFlowers = {{4, 4}, {11, 10}};
        int[][] pinkFlowers = {{10, 4}, {5, 11}};
        for (int[] p : yellowFlowers) {
            img.setRGB(p[0], p[1], TILE_PALETTE.get('v').getRGB());
            img.setRGB(p[0] - 1, p[1], TILE_PALETTE.get('f').getRGB());
            img.setRGB(p[0] + 1, p[1], TILE_PALETTE.get('f').getRGB());
            img.setRGB(p[0], p[1] - 1, TILE_PALETTE.get('f').getRGB());
            img.setRGB(p[0], p[1] + 1, TILE_PALETTE.get('f').getRGB());
        }
        for (int[] p : pinkFlowers) {
            img.setRGB(p[0], p[1], TILE_PALETTE.get('v').getRGB());
            img.setRGB(p[0] - 1, p[1], TILE_PALETTE.get('F').getRGB());
            img.setRGB(p[0] + 1, p[1], TILE_PALETTE.get('F').getRGB());
            img.setRGB(p[0], p[1] - 1, TILE_PALETTE.get('F').getRGB());
            img.setRGB(p[0], p[1] + 1, TILE_PALETTE.get('F').getRGB());
        }
        return img;
    }

    private static BufferedImage fillBase(Color base) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        try {
            g2.setColor(base);
            g2.fillRect(0, 0, SPRITE_SIZE, SPRITE_SIZE);
        } finally {
            g2.dispose();
        }
        return img;
    }

    private static BufferedImage fromPattern(String[] rows, Map<Character, Color> palette) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < SPRITE_SIZE; y++) {
            String row = rows[y];
            for (int x = 0; x < SPRITE_SIZE; x++) {
                Color color = palette.get(row.charAt(x));
                if (color != null) {
                    img.setRGB(x, y, color.getRGB());
                }
            }
        }
        return img;
    }
}
