package com.codequest.engine;

import com.codequest.model.Region;
import com.codequest.model.Room;
import com.codequest.model.TileMap;
import com.codequest.model.Transition;

import java.util.List;

/**
 * Constructs the default explorable world with three regions and connected rooms.
 */
public final class WorldFactory {

    public static final String REGION_WOODS = "whispering_woods";
    public static final String REGION_MEADOW = "sunlit_meadow";
    public static final String REGION_RUINS = "ancient_ruins";

    public static final String ROOM_WOODS_CLEARING = "woods_clearing";
    public static final String ROOM_WOODS_GROVE = "woods_grove";
    public static final String ROOM_MEADOW_FIELDS = "meadow_fields";
    public static final String ROOM_RUINS_COURTYARD = "ruins_courtyard";

    private WorldFactory() {
    }

    /**
     * Builds the default {@link WorldManager} containing Whispering Woods, Sunlit Meadow,
     * and Ancient Ruins.
     *
     * @param playerSize player bounding box size in pixels for spawn alignment
     * @return configured {@link WorldManager}
     */
    public static WorldManager createDefaultWorld(double playerSize) {
        int tileSize = TileMap.DEFAULT_TILE_SIZE;

        Region woods = new Region(
                REGION_WOODS,
                "Whispering Woods",
                "A tranquil forest of ancient pines, mossy boulders, and winding trails.",
                List.of(ROOM_WOODS_CLEARING, ROOM_WOODS_GROVE)
        );
        Region meadow = new Region(
                REGION_MEADOW,
                "Sunlit Meadow",
                "Open wildflower fields crossed by clear streams and stone walkways.",
                List.of(ROOM_MEADOW_FIELDS)
        );
        Region ruins = new Region(
                REGION_RUINS,
                "Ancient Ruins",
                "Weathered stone courtyards and sunken walls from a forgotten age.",
                List.of(ROOM_RUINS_COURTYARD)
        );

        Room woodsClearing = createWoodsClearing(tileSize, playerSize);
        Room woodsGrove = createWoodsGrove(tileSize, playerSize);
        Room meadowFields = createMeadowFields(tileSize, playerSize);
        Room ruinsCourtyard = createRuinsCourtyard(tileSize, playerSize);

        return new WorldManager(
                List.of(woods, meadow, ruins),
                List.of(woodsClearing, woodsGrove, meadowFields, ruinsCourtyard),
                ROOM_WOODS_CLEARING
        );
    }

    private static Room createWoodsClearing(int tileSize, double playerSize) {
        TileMap map = TileMap.fromAscii(new String[]{
                "TTTTTTTTTTTTTTTTTTTTTTTTTTTT",
                "TGGGFFGGGGGGGGDDDDGGGGGGGRTT",
                "TGGTTTGGGGGGDDDDDDGGGGTTTGGT",
                "TGGTTTGGGGGGDDGGDDGGGGTTTGGT",
                "TGGGGGGGGGGGDDGGDDGGGGGGGGGT",
                "TGRGGGGFFGGGDDGGDDGGGFFGGGGT",
                "TGGGGGGGGGGGDDGGDDGGGGGGGGGT",
                "TGGGGGTTTGGGDDGGDDGGTTTGGGGT",
                "TGGGGGTTTGGGDDSSDDGGTTTGGGGT",
                "TGGGGGGGGDDDDSSSSDDDDDDDDDDD",
                "TGGGGGGGGDDDDSSSSDDDDDDDDDDD",
                "TGGGFFGGGGGGDDSSDDGGGGGGGGGT",
                "TGGGGGGGGGGGDDGGDDGGGGRGGGGT",
                "TGGTTTGGGGGGDDGGDDGGGGTTTGGT",
                "TGGTTTGGFFGGDDGGDDGGGGTTTGGT",
                "TGGGGGGGGGGGDDGGDDGGGGGGGGGT",
                "TGRGGGGGGGGGDDGGDDGGGGFFGGGT",
                "TGGGGTTTTGGGDDGGDDGGGGGGGGGT",
                "TGGGGGGGGGGGDDDDDDGGGGGGGGGT",
                "TTTTTTTTTTTTTDDDDTTTTTTTTTTT"
        }, tileSize);

        List<Transition> transitions = List.of(
                Transition.atTile(27, 9, tileSize, ROOM_WOODS_GROVE, 1, 9, playerSize),
                Transition.atTile(27, 10, tileSize, ROOM_WOODS_GROVE, 1, 10, playerSize),
                Transition.atTile(13, 19, tileSize, ROOM_MEADOW_FIELDS, 13, 1, playerSize),
                Transition.atTile(14, 19, tileSize, ROOM_MEADOW_FIELDS, 14, 1, playerSize)
        );

        return new Room(
                ROOM_WOODS_CLEARING,
                "Forest Clearing",
                REGION_WOODS,
                map,
                transitions
        );
    }

    private static Room createWoodsGrove(int tileSize, double playerSize) {
        TileMap map = TileMap.fromAscii(new String[]{
                "TTTTTTTTTTTTTTTTTTTTTTTTTTTT",
                "TGGGGGGGRGGGGGGGGGGGGGGTTTGT",
                "TGGTTTGGGGGGFFGGTTTGGGGTTTGT",
                "TGGTTTGGGGGGGGGGTTTGGGGGGGGT",
                "TGGGGGGGGWWWWGGGGGGGGGRGGGGT",
                "TGGGFFGGWWWWWWGGGGFFGGGGGGGT",
                "TGGGGGGGWWWWWWGGGGGGTTTGGGGT",
                "TGRGGGGGGWWWWGGGGGGGTTTGGGGT",
                "TGGGGGGGGGGGGGGGGGGGGGGGGGGT",
                "DDDDDDDDDDDDDDSSGGGGGGGGGGGT",
                "DDDDDDDDDDDDDDSSGGGGGGGGGGGT",
                "TGGGGGGGGGGGGSSSSGGGGGGFFGGT",
                "TGGTTTGGGGGGGSSSSGGGGTTTGGGT",
                "TGGTTTGGFFGGGSSSSGGGGTTTGGGT",
                "TGGGGGGGGGGGGSSSSGGGGGGGGGGT",
                "TGGGGGRGGGGGGSSSSGGGGRGGGGGT",
                "TGGGGGGGGGGGGSSSSGGGGGGGGGGT",
                "TGGTTTGGGGGGGSSSSGGGGGGFFGGT",
                "TGGGGGGGGGGGGSSSSGGGGGGGGGGT",
                "TTTTTTTTTTTTTSSSSSTTTTTTTTTT"
        }, tileSize);

        List<Transition> transitions = List.of(
                Transition.atTile(0, 9, tileSize, ROOM_WOODS_CLEARING, 26, 9, playerSize),
                Transition.atTile(0, 10, tileSize, ROOM_WOODS_CLEARING, 26, 10, playerSize),
                Transition.atTile(13, 19, tileSize, ROOM_RUINS_COURTYARD, 13, 1, playerSize),
                Transition.atTile(14, 19, tileSize, ROOM_RUINS_COURTYARD, 14, 1, playerSize)
        );

        return new Room(
                ROOM_WOODS_GROVE,
                "Deep Grove",
                REGION_WOODS,
                map,
                transitions
        );
    }

    private static Room createMeadowFields(int tileSize, double playerSize) {
        TileMap map = TileMap.fromAscii(new String[]{
                "TTTTTTTTTTTTTDDDDTTTTTTTTTTTTT",
                "TGGFFGGGGGGGGDDDDGGGGGGFFGGGGT",
                "TGGGGGGFFGGGGDDDDGGGGGGGGGGGGT",
                "TGGGGGGGGGGGGDDDDGGGGWWWWGGGGT",
                "TGGFFGGGGGGGGDDDDGGGWWWWWWGGGT",
                "TGGGGGRGGGGGGDDDDGGGWWWWWWGGGT",
                "TGGGGGGGGFFGGDDDDGGGGWWWWGGGGT",
                "TGGGGGGGGGGGGDDDDGGGGGGGGGGGGT",
                "TGGFFGGGGGGGGSSSSGGGGGGFFGGGGT",
                "TGGGGGGGGGGDDSSSSSSSSSSSSSSSSS",
                "TGGGGFFGGGGDDSSSSSSSSSSSSSSSSS",
                "TGGGGGGGGGGGGSSSSGGGGGGGGGGGGT",
                "TGGWWWWGGGGGGDDDDGGFFGGGGGGGGT",
                "TWWWWWWWGGGGGGGGGGGGGGGGRGGGGT",
                "TWWWWWWWGGFFGGGGGGGGGGGGGGGGGT",
                "TGGWWWWGGGGGGGGGRGGGGFFGGGGGGT",
                "TGGGGGGGGFFGGGGGGGGGGGGGGGGGGT",
                "TGGGGGRGGGGGGGGFFGGGGGGGGGGGGT",
                "TGGGGGGGGGGGGGGGGGGGGFFGGGGGGT",
                "TTTTTTTTTTTTTTTTTTTTTTTTTTTTTT"
        }, tileSize);

        List<Transition> transitions = List.of(
                Transition.atTile(13, 0, tileSize, ROOM_WOODS_CLEARING, 13, 18, playerSize),
                Transition.atTile(14, 0, tileSize, ROOM_WOODS_CLEARING, 14, 18, playerSize),
                Transition.atTile(29, 9, tileSize, ROOM_RUINS_COURTYARD, 1, 9, playerSize),
                Transition.atTile(29, 10, tileSize, ROOM_RUINS_COURTYARD, 1, 10, playerSize)
        );

        return new Room(
                ROOM_MEADOW_FIELDS,
                "Flower Fields",
                REGION_MEADOW,
                map,
                transitions
        );
    }

    private static Room createRuinsCourtyard(int tileSize, double playerSize) {
        TileMap map = TileMap.fromAscii(new String[]{
                "#############SSSS#############",
                "#GGGGGGGGGGGGSSSSGGGGGGGGGGGG#",
                "#GG###GGGGGGGSSSSGGGGGGG###GG#",
                "#GG###GGGRGGGSSSSGGGRGGG###GG#",
                "#GGGGGGGGGGGGSSSSGGGGGGGGGGGG#",
                "#GGGGWWWWGGGGSSSSGGGGWWWWGGGG#",
                "#GGGGWWWWGGGGSSSSGGGGWWWWGGGG#",
                "#GGGGGGGGGGGGSSSSGGGGGGGGGGGG#",
                "#GG##GGGGGGSSSSSSSSGGGGGG##GG#",
                "SSSSSSSSSSSSSSSSSSSSSSSSS##GG#",
                "SSSSSSSSSSSSSSSSSSSSSSSSS##GG#",
                "#GG##GGGGGGSSSSSSSSGGGGGG##GG#",
                "#GGGGGGGGGGGGSSSSGGGGGGGGGGGG#",
                "#GGG###GGGGGGSSSSGGGGGG###GGG#",
                "#GGG###GGGGGGSSSSGGGGGG###GGG#",
                "#GGGGGGGGRGGGSSSSGGGRGGGGGGGG#",
                "#GGGGGGGGGGGGSSSSGGGGGGGGGGGG#",
                "#GG##GGGGGGGGGGGGGGGGGGGG##GG#",
                "#GGGGGGGGGGGGGGGGGGGGGGGGGGGG#",
                "##############################"
        }, tileSize);

        List<Transition> transitions = List.of(
                Transition.atTile(13, 0, tileSize, ROOM_WOODS_GROVE, 13, 18, playerSize),
                Transition.atTile(14, 0, tileSize, ROOM_WOODS_GROVE, 14, 18, playerSize),
                Transition.atTile(0, 9, tileSize, ROOM_MEADOW_FIELDS, 28, 9, playerSize),
                Transition.atTile(0, 10, tileSize, ROOM_MEADOW_FIELDS, 28, 10, playerSize)
        );

        return new Room(
                ROOM_RUINS_COURTYARD,
                "Sunken Courtyard",
                REGION_RUINS,
                map,
                transitions
        );
    }
}
