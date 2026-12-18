package com.codequest.model;

/**
 * Tile types available in the 2D tile-based world, each with a default collision property.
 */
public enum TileType {
    GRASS(false),
    PATH(false),
    DIRT_PATH(false),
    STONE_PATH(false),
    WATER(true),
    TREE(true),
    ROCK(true),
    WALL(true),
    WILDFLOWER(false);

    private final boolean defaultSolid;

    TileType(boolean defaultSolid) {
        this.defaultSolid = defaultSolid;
    }

    /**
     * Returns whether this tile blocks entity movement by default.
     *
     * @return {@code true} if solid by default, {@code false} if walkable
     */
    public boolean isSolid() {
        return defaultSolid;
    }
}
