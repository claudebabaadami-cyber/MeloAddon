package com.melo.superheroes.client;

import com.melo.superheroes.roster.HeroRoster;

/**
 * Per-character visual profile. Each roster index receives a stable palette,
 * accessory combination, and animation timing so switching heroes changes the
 * silhouette and motion rather than only changing the tint.
 */
public final class HeroVisualCatalog {
    private HeroVisualCatalog() {}

    public static int accessoryMask(int heroId) {
        return HeroRoster.normalize(heroId) + 1;
    }

    public static int color(int heroId) {
        int id = HeroRoster.normalize(heroId);
        float hue = (id + 0.5F) / (float) HeroRoster.NAMES.size();
        float saturation = 0.62F + (id % 4) * 0.08F;
        float brightness = 0.78F + (id % 3) * 0.07F;
        return java.awt.Color.HSBtoRGB(hue, Math.min(1F, saturation), Math.min(1F, brightness));
    }

    public static float animationSpeed(int heroId) {
        return 0.035F + (HeroRoster.normalize(heroId) % 13) * 0.006F;
    }

    public static float animationPhase(int heroId) {
        return HeroRoster.normalize(heroId) * 0.37F;
    }

    public static float animationAmplitude(int heroId) {
        return 0.025F + (HeroRoster.normalize(heroId) % 7) * 0.006F;
    }
}
