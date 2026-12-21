package com.codequest.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Represents an explorable room belonging to a {@link Region}, with a {@link TileMap},
 * exit transitions, and collectible coins.
 */
public final class Room {

    private final String id;
    private final String name;
    private final String regionId;
    private final TileMap tileMap;
    private final List<Transition> transitions;
    private final List<Coin> coins;

    /**
     * Creates a room definition without coins.
     *
     * @param id          unique room identifier
     * @param name        human-readable room name
     * @param regionId    owning region identifier
     * @param tileMap     tile map for this room
     * @param transitions exit transitions from this room
     */
    public Room(String id, String name, String regionId, TileMap tileMap, List<Transition> transitions) {
        this(id, name, regionId, tileMap, transitions, List.of());
    }

    /**
     * Creates a room definition with coins.
     *
     * @param id          unique room identifier
     * @param name        human-readable room name
     * @param regionId    owning region identifier
     * @param tileMap     tile map for this room
     * @param transitions exit transitions from this room
     * @param coins       collectible coins placed in this room
     */
    public Room(
            String id,
            String name,
            String regionId,
            TileMap tileMap,
            List<Transition> transitions,
            List<Coin> coins
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.regionId = Objects.requireNonNull(regionId, "regionId must not be null");
        this.tileMap = Objects.requireNonNull(tileMap, "tileMap must not be null");
        this.transitions = List.copyOf(Objects.requireNonNull(transitions, "transitions must not be null"));
        this.coins = List.copyOf(Objects.requireNonNull(coins, "coins must not be null"));
    }

    /**
     * Finds the first transition whose trigger zone intersects the given bounding box.
     *
     * @param x      entity X
     * @param y      entity Y
     * @param width  entity width
     * @param height entity height
     * @return matching transition if triggered
     */
    public Optional<Transition> findTriggeredTransition(double x, double y, double width, double height) {
        for (Transition transition : transitions) {
            if (transition.intersects(x, y, width, height)) {
                return Optional.of(transition);
            }
        }
        return Optional.empty();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegionId() {
        return regionId;
    }

    public TileMap getTileMap() {
        return tileMap;
    }

    public List<Transition> getTransitions() {
        return transitions;
    }

    public List<Coin> getCoins() {
        return coins;
    }
}
