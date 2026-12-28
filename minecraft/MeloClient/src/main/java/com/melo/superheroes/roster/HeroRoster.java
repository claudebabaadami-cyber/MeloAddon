package com.melo.superheroes.roster;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Requested character roster. The first kits receive the initial movement/defense ability set. */
public final class HeroRoster {
    public static final List<String> NAMES = Collections.unmodifiableList(Arrays.asList(
        "DOOM Slayer", "Iron Man", "Hulk", "Deadpool", "Wolverine", "Spider-Man", "You",
        "Carnage", "Sentry", "Void", "Fantastic Four", "Galactus", "Thor", "Captain America",
        "Black Widow", "Hawkeye", "Doctor Strange", "Black Panther", "Captain Marvel",
        "Scarlet Witch", "Vision", "Ant-Man", "Wasp", "Falcon", "Winter Soldier",
        "Star-Lord", "Gamora", "Rocket Raccoon", "Groot", "Daredevil", "Professor X",
        "Storm", "Cyclops", "Thanos", "Loki", "Ultron", "Red Skull", "Green Goblin",
        "Doctor Doom", "Magneto", "Venom", "Kingpin", "Ebony Maw", "Corvus Glaive",
        "Ronan the Accuser", "Killmonger", "Mysterio", "Vulture", "Hela", "Baron Zemo",
        "Kang the Conqueror", "Apocalypse", "Mystique", "Abomination"
    ));

    private HeroRoster() {}

    public static int normalize(int id) {
        return Math.floorMod(id, NAMES.size());
    }

    public static String getName(int id) {
        return NAMES.get(normalize(id));
    }
}
