package com.codequest.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable 2D grid of {@link TileType} cells representing the game world map,
 * with optional per-tile-type collision overrides.
 */
public final class TileMap {

    public static final int DEFAULT_TILE_SIZE = 48;

    private final int tileSize;
    private final int columns;
    private final int rows;
    private final TileType[][] tiles;
    private final Map<TileType, Boolean> solidOverrides;

    /**
     * Creates a tile map from a 2D row-major grid of tiles using default tile collision rules.
     *
     * @param tiles    row-major array {@code tiles[row][col]}
     * @param tileSize size of each square tile in pixels
     */
    public TileMap(TileType[][] tiles, int tileSize) {
        this(tiles, tileSize, Collections.emptyMap());
    }

    /**
     * Creates a tile map with explicit per-tile-type collision overrides.
     *
     * @param tiles          row-major array {@code tiles[row][col]}
     * @param tileSize       size of each square tile in pixels
     * @param solidOverrides optional overrides mapping {@link TileType} to solid state
     */
    public TileMap(TileType[][] tiles, int tileSize, Map<TileType, Boolean> solidOverrides) {
        Objects.requireNonNull(tiles, "tiles must not be null");
        Objects.requireNonNull(solidOverrides, "solidOverrides must not be null");
        if (tiles.length == 0 || tiles[0] == null || tiles[0].length == 0) {
            throw new IllegalArgumentException("Tile map must have at least one row and one column");
        }
        if (tileSize <= 0) {
            throw new IllegalArgumentException("tileSize must be positive");
        }

        this.rows = tiles.length;
        this.columns = tiles[0].length;
        this.tileSize = tileSize;
        this.tiles = new TileType[rows][columns];

        for (int r = 0; r < rows; r++) {
            if (tiles[r] == null || tiles[r].length != columns) {
                throw new IllegalArgumentException("All rows in tile map must have equal length");
            }
            for (int c = 0; c < columns; c++) {
                this.tiles[r][c] = Objects.requireNonNull(tiles[r][c], "Tile must not be null");
            }
        }

        EnumMap<TileType, Boolean> copy = new EnumMap<>(TileType.class);
        copy.putAll(solidOverrides);
        this.solidOverrides = Collections.unmodifiableMap(copy);
    }

    /**
     * Returns a new {@link TileMap} with the given {@link TileType} configured as solid or walkable.
     *
     * @param type  tile type to configure
     * @param solid {@code true} to block movement, {@code false} to allow walking
     * @return updated {@link TileMap} instance
     */
    public TileMap withSolidOverride(TileType type, boolean solid) {
        Objects.requireNonNull(type, "type must not be null");
        EnumMap<TileType, Boolean> updated = new EnumMap<>(TileType.class);
        updated.putAll(this.solidOverrides);
        updated.put(type, solid);
        return new TileMap(this.tiles, this.tileSize, updated);
    }

    /**
     * Builds the default fantasy clearing map with grass, dirt/stone paths, water, trees, rocks,
     * walls, and decorative wildflowers.
     *
     * @return default {@link TileMap}
     */
    public static TileMap createDefaultMap() {
        String[] layout = {
                "TTTTTTTTTTTTTTTTTTT",
                "TGFGGGDDDDDDDGGGRTT",
                "TGG##GGGGDGGGG##GGT",
                "TG###GGGGDGGGG###GT",
                "TGGGGFFGGDGGFFGGGGT",
                "TGGDDDDSSSSSDDDDGGT",
                "TGGGGGGSSSSSGGGWGGT",
                "TGRGGGGSDDDSGGWWWGT",
                "TGGGGGGDGGGDGGWWWGT",
                "TGFGDDDDGGGDDDDGGFT",
                "TGGGGGGRGGGRGGGGGGT",
                "TTTTTTTTTTTTTTTTTTT"
        };
        return fromAscii(layout, DEFAULT_TILE_SIZE);
    }

    /**
     * Parses a tile map from ASCII rows:
     * {@code #} = WALL, {@code P} = PATH, {@code D} = DIRT_PATH, {@code S} = STONE_PATH,
     * {@code G} = GRASS, {@code W} = WATER, {@code T} = TREE, {@code R} = ROCK, {@code F} = WILDFLOWER.
     *
     * @param layout   non-empty array of equal-length strings
     * @param tileSize tile size in pixels
     * @return parsed {@link TileMap}
     */
    public static TileMap fromAscii(String[] layout, int tileSize) {
        Objects.requireNonNull(layout, "layout must not be null");
        if (layout.length == 0 || layout[0].isEmpty()) {
            throw new IllegalArgumentException("Layout must not be empty");
        }
        int rows = layout.length;
        int cols = layout[0].length();
        TileType[][] grid = new TileType[rows][cols];
        for (int r = 0; r < rows; r++) {
            String row = layout[r];
            if (row.length() != cols) {
                throw new IllegalArgumentException("All layout rows must have equal length");
            }
            for (int c = 0; c < cols; c++) {
                grid[r][c] = switch (row.charAt(c)) {
                    case '#' -> TileType.WALL;
                    case 'P' -> TileType.PATH;
                    case 'D' -> TileType.DIRT_PATH;
                    case 'S' -> TileType.STONE_PATH;
                    case 'G' -> TileType.GRASS;
                    case 'W' -> TileType.WATER;
                    case 'T' -> TileType.TREE;
                    case 'R' -> TileType.ROCK;
                    case 'F' -> TileType.WILDFLOWER;
                    default -> throw new IllegalArgumentException("Unknown tile character: " + row.charAt(c));
                };
            }
        }
        return new TileMap(grid, tileSize);
    }

    public TileType getTile(int col, int row) {
        if (col < 0 || col >= columns || row < 0 || row >= rows) {
            return TileType.WALL;
        }
        return tiles[row][col];
    }

    public boolean isSolid(int col, int row) {
        TileType type = getTile(col, row);
        Boolean override = solidOverrides.get(type);
        return override != null ? override : type.isSolid();
    }

    public int getTileSize() {
        return tileSize;
    }

    public int getColumns() {
        return columns;
    }

    public int getRows() {
        return rows;
    }

    public int getPixelWidth() {
        return columns * tileSize;
    }

    public int getPixelHeight() {
        return rows * tileSize;
    }
}
