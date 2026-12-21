package com.codequest.engine;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.codequest.model.Player;
import com.codequest.model.Region;
import com.codequest.model.Room;
import com.codequest.model.TileMap;
import com.codequest.model.Transition;

/**
 * Manages the active {@link Region}, active {@link Room}, and safe room-to-room transitions.
 */
public final class WorldManager {

    private final Map<String, Region> regions;
    private final Map<String, Room> rooms;

    private Room currentRoom;
    private Region currentRegion;
    private boolean awaitingTransitionExit;

    /**
     * Creates a world manager with the given regions, rooms, and starting room.
     *
     * @param regions        all regions in the world
     * @param rooms          all rooms in the world
     * @param startingRoomId identifier of the initial active room
     */
    public WorldManager(Collection<Region> regions, Collection<Room> rooms, String startingRoomId) {
        Objects.requireNonNull(regions, "regions must not be null");
        Objects.requireNonNull(rooms, "rooms must not be null");
        Objects.requireNonNull(startingRoomId, "startingRoomId must not be null");

        Map<String, Region> regionMap = new LinkedHashMap<>();
        for (Region region : regions) {
            regionMap.put(region.getId(), region);
        }
        this.regions = Collections.unmodifiableMap(regionMap);

        Map<String, Room> roomMap = new LinkedHashMap<>();
        for (Room room : rooms) {
            roomMap.put(room.getId(), room);
        }
        this.rooms = Collections.unmodifiableMap(roomMap);

        setCurrentRoom(startingRoomId);
    }

    /**
     * Evaluates whether the player has entered a transition zone in the current room,
     * switches rooms if triggered, and places the player at a safe spawn position.
     *
     * @param player active player entity
     * @return applied {@link Transition}, or empty if no transition occurred
     */
    public Optional<Transition> checkAndApplyTransition(Player player) {
        Objects.requireNonNull(player, "player must not be null");

        Optional<Transition> hit = currentRoom.findTriggeredTransition(
                player.getX(),
                player.getY(),
                player.getWidth(),
                player.getHeight()
        );

        if (hit.isEmpty()) {
            awaitingTransitionExit = false;
            return Optional.empty();
        }

        if (awaitingTransitionExit) {
            return Optional.empty();
        }

        Transition transition = hit.get();
        Room targetRoom = rooms.get(transition.getTargetRoomId());
        if (targetRoom == null) {
            throw new IllegalStateException("Target room not found: " + transition.getTargetRoomId());
        }

        if (CollisionDetector.collidesWithSolidTile(
                targetRoom.getTileMap(),
                transition.getSpawnX(),
                transition.getSpawnY(),
                player.getWidth(),
                player.getHeight()
        )) {
            throw new IllegalStateException(
                    "Transition spawn is blocked by a solid tile in room: " + targetRoom.getId()
            );
        }

        setCurrentRoom(targetRoom.getId());
        player.setX(transition.getSpawnX());
        player.setY(transition.getSpawnY());
        awaitingTransitionExit = currentRoom.findTriggeredTransition(
                player.getX(),
                player.getY(),
                player.getWidth(),
                player.getHeight()
        ).isPresent();
        return Optional.of(transition);
    }

    private void setCurrentRoom(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Unknown room id: " + roomId);
        }
        Region region = regions.get(room.getRegionId());
        if (region == null) {
            throw new IllegalStateException("Unknown region id for room " + roomId + ": " + room.getRegionId());
        }
        this.currentRoom = room;
        this.currentRegion = region;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public Region getCurrentRegion() {
        return currentRegion;
    }

    public TileMap getCurrentTileMap() {
        return currentRoom.getTileMap();
    }

    public Optional<Room> getRoom(String roomId) {
        return Optional.ofNullable(rooms.get(roomId));
    }

    public Optional<Region> getRegion(String regionId) {
        return Optional.ofNullable(regions.get(regionId));
    }

    public Collection<Region> getAllRegions() {
        return regions.values();
    }

    public Collection<Room> getAllRooms() {
        return rooms.values();
    }
}
