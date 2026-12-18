package com.codequest.model;

import java.util.List;
import java.util.Objects;

/**
 * Groups related {@link Room} identifiers under a named world region.
 */
public final class Region {

    private final String id;
    private final String name;
    private final String description;
    private final List<String> roomIds;

    /**
     * Creates a region metadata record.
     *
     * @param id          unique region identifier
     * @param name        display name
     * @param description short flavor description
     * @param roomIds     identifiers of rooms belonging to this region
     */
    public Region(String id, String name, String description, List<String> roomIds) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.roomIds = List.copyOf(Objects.requireNonNull(roomIds, "roomIds must not be null"));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getRoomIds() {
        return roomIds;
    }
}
