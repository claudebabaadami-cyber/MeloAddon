package com.melo.superheroes.client;

import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import java.util.HashMap;
import java.util.Map;

/**
 * Generates original 64x32 pixel-art costume atlases at runtime.
 * No third-party character textures are copied or redistributed.
 */
public final class HeroTextureCatalog {
    private static final Map<Integer, ResourceLocation> TEXTURES = new HashMap<Integer, ResourceLocation>();
    private static final int WIDTH = 64;
    private static final int HEIGHT = 32;

    private HeroTextureCatalog() {}

    public static ResourceLocation get(int heroId) {
        int id = HeroRoster.normalize(heroId);
        ResourceLocation cached = TEXTURES.get(id);
        if (cached != null) return cached;

        int[] palette = palette(id);
        DynamicTexture texture = new DynamicTexture(WIDTH, HEIGHT);
        int[] pixels = texture.getTextureData();

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int color;
                int band = (y / 4 + (x / 8)) % 5;
                if (y < 8) {
                    color = (x >= 20 && x <= 43 && y >= 3 && y <= 5) ? palette[2] : palette[0];
                } else if (y >= 8 && y < 20) {
                    color = band == 0 || band == 3 ? palette[1] : palette[0];
                } else {
                    color = (x / 4 + y / 3) % 4 == 0 ? palette[1] : palette[0];
                }

                // Pixel-art chest crest and shoulder/arm markings.
                if (y >= 10 && y <= 16 && x >= 27 && x <= 36) {
                    int dx = Math.abs(x - 31);
                    int dy = Math.abs(y - 13);
                    if (dx + dy <= 4 || (x >= 29 && x <= 33 && y >= 12 && y <= 14)) {
                        color = palette[2];
                    }
                }
                if ((x < 8 || x >= 56) && y >= 9 && y <= 18 && ((x + y + id) % 5 == 0)) {
                    color = palette[2];
                }
                if (y >= 22 && ((x + id) % 16 < 2)) color = palette[2];

                // Fine highlights make the flat atlas read as pixelated fabric/armor.
                if (((x * 7 + y * 11 + id * 13) % 29) == 0) color = palette[3];
                pixels[y * WIDTH + x] = 0xFF000000 | (color & 0x00FFFFFF);
            }
        }

        texture.updateDynamicTexture();
        ResourceLocation location = Minecraft.getMinecraft().getTextureManager()
            .getDynamicTextureLocation("melo_hero_" + id, texture);
        TEXTURES.put(id, location);
        return location;
    }

    private static int[] palette(int id) {
        String name = HeroRoster.getName(id).toLowerCase(java.util.Locale.ROOT);
        int primary = 0x3977B8;
        int secondary = 0x18283E;
        int accent = 0xE8D34B;
        int highlight = 0xD5E8F5;

        if (name.contains("spider") || name.contains("carnage") || name.contains("deadpool")) {
            primary = name.contains("carnage") ? 0x8F101C : 0xB51E2B;
            secondary = 0x17243B; accent = 0xE9E9E9; highlight = 0xF4C7C7;
        } else if (name.contains("iron man") || name.contains("war machine") || name.contains("rescue") || name.contains("hammer")) {
            primary = name.contains("war machine") ? 0x58616D : 0xB83227;
            secondary = 0xB88A38; accent = 0xF5D76E; highlight = 0xDDEAF2;
        } else if (name.contains("hulk") || name.contains("abomination") || name.contains("maestro")) {
            primary = 0x438B43; secondary = 0x34264A; accent = 0x6BBD63; highlight = 0xD8E7C6;
        } else if (name.contains("thor") || name.contains("loki") || name.contains("hela") || name.contains("surtur")) {
            primary = name.contains("loki") ? 0x176344 : 0x315C9B;
            secondary = 0x252B3A; accent = 0xD9B64B; highlight = 0xE9E2C8;
        } else if (name.contains("doom") || name.contains("magneto") || name.contains("ultron")) {
            primary = name.contains("doom") ? 0x426C52 : 0x7B263C;
            secondary = 0x31343A; accent = 0xC5A64B; highlight = 0xD7DADD;
        } else if (name.contains("captain") || name.contains("winter") || name.contains("falcon")) {
            primary = 0x24519A; secondary = 0xB72C32; accent = 0xE6E5D8; highlight = 0xAFCBEA;
        } else if (name.contains("strange") || name.contains("wanda") || name.contains("scarlet") || name.contains("vision")) {
            primary = name.contains("vision") ? 0x4B9A72 : 0x682C91;
            secondary = 0x202B45; accent = 0xD84B57; highlight = 0xE8C9F2;
        } else if (name.contains("x") || name.contains("wolverine") || name.contains("cyclops") || name.contains("storm") || name.contains("jean")) {
            primary = 0x315B9B; secondary = 0x262B38; accent = 0xE2B83F; highlight = 0xD4DDED;
        } else if (name.contains("thanos") || name.contains("galactus") || name.contains("dormammu") || name.contains("mephisto")) {
            primary = 0x6846A1; secondary = 0x29213B; accent = 0xC65B55; highlight = 0xD9C8F1;
        }

        // Deterministic per-character hue variation prevents duplicate-looking suits.
        int variation = (id * 17) % 31 - 15;
        primary = shift(primary, variation);
        return new int[] { primary, secondary, accent, highlight };
    }

    private static int shift(int rgb, int amount) {
        int r = clamp(((rgb >> 16) & 255) + amount);
        int g = clamp(((rgb >> 8) & 255) + amount);
        int b = clamp((rgb & 255) + amount);
        return (r << 16) | (g << 8) | b;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
