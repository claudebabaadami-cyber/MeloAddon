package com.melo.superheroes.client;

import com.melo.superheroes.roster.HeroRoster;
import java.util.Locale;

/**
 * Named visual profiles for the roster. Bits select distinct model attachments:
 * wings, horns, tail, tech pack, halo, spikes, energy shell and animated cape.
 */
public final class HeroVisualCatalog {
    private HeroVisualCatalog() {}

    public static int accessoryMask(int heroId) {
        String n = HeroRoster.getName(heroId).toLowerCase(Locale.ROOT);
        int mask = 0;
        if (has(n, "angel", "falcon", "wasp", "vulture", "surtur", "annihilus", "silver surfer", "nova", "yondu", "hyperion", "ghost rider", "hobgoblin")) mask |= 1;
        if (has(n, "loki", "hela", "surtur", "dormammu", "blackheart", "horn", "mephisto", "morbius", "scorpion", "hobgoblin")) mask |= 2;
        if (has(n, "venom", "carnage", "lizard", "sabretooth", "blackheart", "omega red", "scorpion", "blade", "morbius")) mask |= 4;
        if (has(n, "iron man", "war machine", "rocket", "star-lord", "vulture", "rescue",
                "yellowjacket", "justin hammer", "ultron", "sentinel", "a.i.m.", "modok", "shuri", "prowler", "madame masque", "valeria richards")) mask |= 8;
        if (has(n, "vision", "sentry", "captain marvel", "galactus", "spectrum", "wonder man", "adam warlock", "silver surfer", "nova", "blue marvel", "hyperion", "black bolt", "franklin richards")) mask |= 16;
        if (has(n, "wolverine", "black panther", "thanos", "juggernaut", "rhino",
                "abomination", "colossus", "red hulk", "maestro", "namor", "drax", "korg", "luke cage", "tombstone", "hulkling", "red guardian")) mask |= 32;
        if (has(n, "iron man", "thor", "storm", "scarlet witch", "doctor doom", "galactus",
                "captain marvel", "sentry", "void", "magneto", "thanos", "dormammu", "wiccan", "blue marvel", "nova", "adam warlock", "franklin richards", "ghost rider", "crystal")) mask |= 64;
        if (has(n, "thor", "doctor strange", "doctor doom", "magneto", "hela", "loki",
                "storm", "scarlet witch", "vision", "black panther", "captain america",
                "sue storm", "emma frost", "moon knight", "gorr", "silver surfer", "namor", "black bolt", "wiccan", "ghost rider", "blade", "black cat", "shuri", "iron fist")) mask |= 128;
        return mask;
    }

    private static boolean has(String name, String... terms) {
        for (String term : terms) if (name.contains(term)) return true;
        return false;
    }

    public static int color(int heroId) {
        int id = HeroRoster.normalize(heroId);
        float hue = (id + 0.5F) / (float) HeroRoster.NAMES.size();
        float saturation = 0.62F + (id % 4) * 0.08F;
        float brightness = 0.78F + (id % 3) * 0.07F;
        return java.awt.Color.HSBtoRGB(hue, Math.min(1F, saturation), Math.min(1F, brightness));
    }

    public static float animationSpeed(int heroId) {
        String n = HeroRoster.getName(heroId).toLowerCase(Locale.ROOT);
        if (has(n, "wasp", "falcon", "angel", "vulture", "nova", "yondu", "black cat", "silk")) return 0.105F;
        if (has(n, "hulk", "juggernaut", "rhino", "thing", "colossus", "drax", "korg", "luke cage", "tombstone")) return 0.025F;
        if (has(n, "sentry", "void", "vision", "spectrum", "captain marvel", "silver surfer", "blue marvel", "hyperion", "adam warlock")) return 0.065F;
        if (has(n, "spider", "venom", "carnage", "lizard")) return 0.085F;
        return 0.035F + (HeroRoster.normalize(heroId) % 7) * 0.004F;
    }

    public static float animationPhase(int heroId) {
        return HeroRoster.normalize(heroId) * 0.37F;
    }

    public static float animationAmplitude(int heroId) {
        String n = HeroRoster.getName(heroId).toLowerCase(Locale.ROOT);
        if (has(n, "galactus", "thanos", "hulk", "juggernaut", "rhino", "drax", "korg", "luke cage", "tombstone")) return 0.012F;
        if (has(n, "sentry", "void", "captain marvel", "thor", "storm", "silver surfer", "nova", "blue marvel", "hyperion", "adam warlock")) return 0.055F;
        return 0.025F + (HeroRoster.normalize(heroId) % 5) * 0.005F;
    }
}
