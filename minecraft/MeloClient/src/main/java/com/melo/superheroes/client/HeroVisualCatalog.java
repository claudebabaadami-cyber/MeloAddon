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

    private static int signatureHash(int heroId) {
        int x = HeroRoster.normalize(heroId) + 0x9E3779B9;
        x ^= x >>> 16;
        x *= 0x7FEB352D;
        x ^= x >>> 15;
        x *= 0x846CA68B;
        x ^= x >>> 16;
        return x;
    }

    /** Individually seeded motion rate; no shared archetype timing buckets. */
    public static float animationSpeed(int heroId) {
        return 0.018F + (signatureHash(heroId) & 0xFFFF) / 65535.0F * 0.112F;
    }

    /** Stable per-character phase so the roster does not animate in lockstep. */
    public static float animationPhase(int heroId) {
        return ((signatureHash(heroId) >>> 8) & 0xFFFFFF) / 16777215.0F * 6.2831853F;
    }

    /** Character-specific vertical idle amplitude. */
    public static float animationAmplitude(int heroId) {
        return 0.008F + ((signatureHash(heroId) >>> 16) & 0xFF) / 255.0F * 0.052F;
    }

    /** Independent oscillation rates for each signature model axis. */
    public static float animationFrequencyX(int heroId) {
        return 0.21F + ((signatureHash(heroId) >>> 3) & 0x3FF) / 1023.0F * 1.37F;
    }

    public static float animationFrequencyY(int heroId) {
        return 0.17F + ((signatureHash(heroId) >>> 13) & 0x3FF) / 1023.0F * 1.61F;
    }

    public static float animationFrequencyZ(int heroId) {
        return 0.19F + ((signatureHash(heroId) >>> 22) & 0x3FF) / 1023.0F * 1.23F;
    }

    public static float animationRollAmplitude(int heroId) {
        return 0.012F + ((signatureHash(heroId) >>> 5) & 0xFF) / 255.0F * 0.064F;
    }


}
