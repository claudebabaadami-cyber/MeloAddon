package com.melo.superheroes.client;

import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/**
 * Original procedural 64x32 pixel costume atlas for every roster entry.
 * Character families get distinct palettes and readable costume motifs.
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

        String name = HeroRoster.getName(id).toLowerCase(Locale.ROOT);
        int[] p = palette(name, id);
        int[] pixels = new int[WIDTH * HEIGHT];

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int color = basePixel(x, y, id, p);
                if (isWebHero(name) && webPixel(x, y)) color = p[2];
                if (isArmor(name) && armorPixel(x, y)) color = p[2];
                if (isGamma(name) && gammaPixel(x, y, id)) color = p[2];
                if (isCosmic(name) && cosmicPixel(x, y)) color = p[2];
                if (isMystic(name) && runePixel(x, y, id)) color = p[2];
                if (isMutant(name) && mutantPixel(x, y)) color = p[2];
                if (isTech(name) && techPixel(x, y)) color = p[2];

                // Face panel, eye lenses, chest insignia and belt details.
                if (y < 8 && x >= 22 && x <= 41 && y >= 3 && y <= 5) color = p[1];
                if (y >= 3 && y <= 4 && ((x >= 24 && x <= 28) || (x >= 35 && x <= 39))) color = p[3];
                if (y >= 10 && y <= 17 && x >= 27 && x <= 36 && emblemPixel(name, x, y, id)) color = p[2];
                if (y >= 20 && y <= 22 && (x % 8 == 0 || x % 8 == 1)) color = p[2];
                if (y >= 24 && y <= 29 && (x < 7 || x > 56) && (y + x + id) % 3 == 0) color = p[3];

                // Fine pixel highlights and dark seams add material definition.
                if (((x * 13 + y * 7 + id * 11) % 37) == 0) color = p[3];
                if (y > 8 && y < 30 && (x % 16 == 0) && (y % 5 != 0)) color = p[1];
                pixels[y * WIDTH + x] = 0xFF000000 | (color & 0x00FFFFFF);
            }
        }

        DynamicTexture texture = new DynamicTexture(WIDTH, HEIGHT);
        System.arraycopy(pixels, 0, texture.getTextureData(), 0, pixels.length);
        texture.updateDynamicTexture();
        ResourceLocation location = Minecraft.getMinecraft().getTextureManager()
            .getDynamicTextureLocation("melo_hero_" + id, texture);
        TEXTURES.put(id, location);
        return location;
    }

    private static int basePixel(int x, int y, int id, int[] p) {
        if (y < 8) return (x >= 20 && x <= 43) ? p[0] : p[1];
        if (y < 20) {
            int stripe = (x / 4 + y / 3 + id) % 7;
            return stripe == 0 || stripe == 1 ? p[1] : p[0];
        }
        return ((x / 4 + y / 3 + id) % 5 == 0) ? p[1] : p[0];
    }

    private static int[] palette(String n, int id) {
        int primary = 0x315F9B, secondary = 0x202B3C, accent = 0xE5C64B, light = 0xDCE8F3;
        if (isWebHero(n)) { primary = n.contains("carnage") ? 0x8F1425 : 0xB52231; secondary = 0x17243A; accent = 0xE8E8E8; light = 0xF4C7C7; }
        else if (isArmor(n)) { primary = n.contains("war machine") ? 0x59616D : 0xB73529; secondary = 0x26303D; accent = 0xEAC45B; light = 0xDDEAF4; }
        else if (isGamma(n)) { primary = 0x438B43; secondary = 0x302343; accent = 0x9DD96B; light = 0xD8E8C8; }
        else if (n.contains("thor") || n.contains("hela") || n.contains("surtur") || n.contains("loki") || n.contains("enchantress") || n.contains("executioner")) { primary = n.contains("loki") || n.contains("enchantress") ? 0x176344 : 0x315B98; secondary = 0x252B3A; accent = 0xD9B64B; light = 0xE9E2C8; }
        else if (n.contains("doom")) { primary = 0x486B50; secondary = 0x34383B; accent = 0xC7A84D; light = 0xD5D9D8; }
        else if (n.contains("captain") || n.contains("winter") || n.contains("falcon") || n.contains("red skull")) { primary = 0x24519A; secondary = 0xB72C32; accent = 0xE6E5D8; light = 0xAFCBEA; }
        else if (isMystic(n)) { primary = n.contains("vision") ? 0x4B9A72 : 0x682C91; secondary = 0x202B45; accent = 0xD84B57; light = 0xE8C9F2; }
        else if (isMutant(n)) { primary = 0x315B9B; secondary = 0x262B38; accent = 0xE2B83F; light = 0xD4DDED; }
        else if (isCosmic(n)) { primary = 0x6846A1; secondary = 0x29213B; accent = 0xC65B55; light = 0xD9C8F1; }
        else if (isTech(n)) { primary = 0x3D687D; secondary = 0x202B38; accent = 0x67D4D1; light = 0xDCEEF0; }

        // Named comic-costume palettes for high-profile identities.
        if (n.contains("spider-man") || n.contains("spider man") || n.equals("spider-man")) {
            primary = 0xC62828; secondary = 0x153B79; accent = 0xE7E9EF; light = 0xF2D2D2;
        } else if (n.contains("deadpool")) {
            primary = 0xB51F2A; secondary = 0x18191D; accent = 0xE5E5E5; light = 0xD6B7B7;
        } else if (n.contains("black panther") || n.contains("killmonger")) {
            primary = 0x17191F; secondary = 0x342B46; accent = 0x9A83BD; light = 0xD8D0E6;
        } else if (n.contains("captain marvel")) {
            primary = 0x1F4A9B; secondary = 0xB72D34; accent = 0xE8C44F; light = 0xE5E9F1;
        } else if (n.contains("scarlet witch") || n.contains("wanda")) {
            primary = 0x781E35; secondary = 0x2D1D2D; accent = 0xC85B75; light = 0xF0D2D9;
        } else if (n.contains("magneto")) {
            primary = 0x6B2A82; secondary = 0x9A263B; accent = 0xD5C8E3; light = 0xF0E6F2;
        } else if (n.contains("wolverine") || n.contains("sabretooth")) {
            primary = 0xD6B42D; secondary = 0x1D4D92; accent = 0x252932; light = 0xE8E6D8;
        } else if (n.contains("hulk") || n.contains("maestro") || n.contains("red hulk")) {
            primary = n.contains("red hulk") ? 0x9D302D : 0x4B923E; secondary = 0x332B36; accent = 0xB5D77A; light = 0xE0E9D4;
        } else if (n.contains("thor")) {
            primary = 0x31599B; secondary = 0x7D202A; accent = 0xD9B54A; light = 0xE5E8F0;
        } else if (n.contains("doctor strange")) {
            primary = 0x2D4C7E; secondary = 0x8D2D2D; accent = 0xD9B14C; light = 0xE2D7C5;
        } else if (n.contains("loki")) {
            primary = 0x176344; secondary = 0xD1B23B; accent = 0x252A35; light = 0xDDE7D8;
        } else if (n.contains("thanos")) {
            primary = 0x6845A0; secondary = 0x343B9A; accent = 0xD6B44D; light = 0xD9C8EF;
        } else if (n.contains("green goblin")) {
            primary = 0x4A8A42; secondary = 0x6A3B91; accent = 0xD7B949; light = 0xE0EAD8;
        } else if (n.contains("venom")) {
            primary = 0x171A22; secondary = 0x252B39; accent = 0xE8E9F0; light = 0xFFFFFF;
        } else if (n.contains("carnage")) {
            primary = 0x9D1E2B; secondary = 0x25232A; accent = 0xE9E7E8; light = 0xFFFFFF;
        } else if (n.contains("vision")) {
            primary = 0x4C9A73; secondary = 0xB33A36; accent = 0xE0C54D; light = 0xDDEFE2;
        } else if (n.contains("ultron")) {
            primary = 0xB5B9C2; secondary = 0x303743; accent = 0xD54B42; light = 0xEEF0F4;
        } else if (n.contains("doctor doom")) {
            primary = 0x42694B; secondary = 0x33383C; accent = 0xC5A94D; light = 0xD8DEDC;
        }
        int variation = (id * 7) % 13 - 6;
        primary = shift(primary, variation);
        return new int[] { primary, secondary, accent, light };
    }

    private static boolean isWebHero(String n) { return n.contains("spider") || n.contains("venom") || n.contains("carnage") || n.contains("deadpool"); }
    private static boolean isArmor(String n) { return n.contains("iron man") || n.contains("war machine") || n.contains("rescue") || n.contains("hammer") || n.contains("mandarin") || n.contains("whiplash"); }
    private static boolean isGamma(String n) { return n.contains("hulk") || n.contains("abomination") || n.contains("maestro") || n.contains("leader"); }
    private static boolean isCosmic(String n) { return n.contains("thanos") || n.contains("galactus") || n.contains("dormammu") || n.contains("mephisto") || n.contains("blackheart") || n.contains("sentry") || n.contains("void") || n.contains("captain marvel") || n.contains("spectrum"); }
    private static boolean isMystic(String n) { return n.contains("strange") || n.contains("wanda") || n.contains("scarlet") || n.contains("vision") || n.contains("mordo") || n.contains("hela") || n.contains("loki") || n.contains("enchantress"); }
    private static boolean isMutant(String n) { return n.contains("wolverine") || n.contains("cyclops") || n.contains("storm") || n.contains("jean") || n.contains("xavier") || n.contains("beast") || n.contains("iceman") || n.contains("nightcrawler") || n.contains("colossus") || n.contains("rogue") || n.contains("gambit") || n.contains("jubilee") || n.contains("bishop") || n.contains("psylocke") || n.contains("polaris") || n.contains("magneto") || n.contains("apocalypse") || n.contains("mystique") || n.contains("juggernaut") || n.contains("sabertooth") || n.contains("sentinel") || n.contains("onslaught"); }
    private static boolean isTech(String n) { return n.contains("ultron") || n.contains("modok") || n.contains("sentinel") || n.contains("rocket") || n.contains("ant-man") || n.contains("wasp") || n.contains("yellowjacket") || n.contains("kang") || n.contains("high evolutionary") || n.contains("maker"); }

    private static boolean webPixel(int x, int y) {
        int dx = Math.abs(x - 31), dy = Math.abs(y - 15);
        return (dx + dy) % 6 == 0 || (x == 31) || (y == 15);
    }
    private static boolean armorPixel(int x, int y) {
        return (x >= 29 && x <= 34 && y >= 10 && y <= 16) || (y == 9 && x % 3 == 0) || (x % 8 == 0 && y >= 9 && y <= 19);
    }
    private static boolean gammaPixel(int x, int y, int id) {
        return y >= 8 && y <= 21 && ((x * 3 + y * 5 + id) % 11 < 2);
    }
    private static boolean cosmicPixel(int x, int y) {
        int dx = x - 31, dy = y - 13;
        return dx * dx + dy * dy <= 8 || (y == 8 && x % 5 == 0);
    }
    private static boolean runePixel(int x, int y, int id) {
        return y >= 8 && y <= 20 && ((x + y + id) % 9 == 0 || (x - y + 64) % 13 == 0);
    }
    private static boolean mutantPixel(int x, int y) {
        return (x >= 28 && x <= 35 && y >= 9 && y <= 18 && (x == 28 || x == 35 || y == 9 || y == 18));
    }
    private static boolean techPixel(int x, int y) {
        return (x % 8 == 0 && y >= 8 && y <= 22) || (y % 6 == 0 && x >= 8 && x <= 55);
    }
    private static boolean emblemPixel(String n, int x, int y, int id) {
        int dx = x - 31, dy = y - 13;
        if (n.contains("spider") || n.contains("venom") || n.contains("carnage"))
            return dx == 0 || dy == 0 || Math.abs(dx) == Math.abs(dy);
        if (n.contains("deadpool"))
            return (Math.abs(dx) >= 2 && Math.abs(dx) <= 4 && dy == -1) || (Math.abs(dx) >= 2 && Math.abs(dx) <= 4 && dy == 2);
        if (n.contains("captain america") || n.contains("red skull") || n.contains("taskmaster"))
            return Math.abs(dx) + Math.abs(dy) <= 3 || (dy == 0 && Math.abs(dx) <= 4);
        if (n.contains("iron man") || n.contains("war machine") || n.contains("rescue"))
            return dx * dx + dy * dy <= 5 || (Math.abs(dx) == 1 && dy >= -4 && dy <= 4);
        if (n.contains("thor") || n.contains("storm") || n.contains("electro"))
            return (Math.abs(dx) <= 1 && dy >= -4 && dy <= 3) || (Math.abs(dx) == 3 && dy == -2);
        if (n.contains("hulk") || n.contains("abomination") || n.contains("maestro") || n.contains("thing"))
            return (Math.abs(dx) <= 3 && dy >= -2 && dy <= 2) || (Math.abs(dx) == 4 && dy == 0);
        if (n.contains("doom"))
            return Math.abs(dx) == 2 || (dy == 0 && Math.abs(dx) <= 4) || (dx == 0 && dy >= -3 && dy <= 3);
        if (n.contains("wolverine") || n.contains("sabretooth") || n.contains("lady deathstrike"))
            return dy == 0 && Math.abs(dx) <= 4;
        if (n.contains("strange") || n.contains("mordo") || n.contains("scarlet") || n.contains("wanda"))
            return Math.abs(dx) + Math.abs(dy) == 3 || (dx == 0 && Math.abs(dy) <= 4);
        if (n.contains("black panther") || n.contains("killmonger"))
            return (Math.abs(dx) == 3 && dy <= -1) || (Math.abs(dx) <= 2 && dy >= 0 && dy <= 3);
        if (n.contains("vision"))
            return Math.abs(dx) + Math.abs(dy) <= 4 && (dx == 0 || dy == 0 || Math.abs(dx) == Math.abs(dy));
        if (n.contains("thanos"))
            return (Math.abs(dx) <= 3 && dy == -2) || (Math.abs(dx) <= 2 && dy >= -1 && dy <= 3);
        if (n.contains("galactus") || n.contains("sentry") || n.contains("void") || n.contains("captain marvel"))
            return dx * dx + dy * dy <= 9 && (dx * dx + dy * dy >= 4 || dx == 0 || dy == 0);
        if (n.contains("moon knight"))
            return (dx * dx + dy * dy <= 12 && dx <= 0) || (Math.abs(dx) <= 1 && dy == 0);
        if (n.contains("hawkeye") || n.contains("bullseye"))
            return Math.abs(dx) == Math.abs(dy) || dx == 0;
        if (n.contains("loki") || n.contains("hela") || n.contains("enchantress"))
            return (Math.abs(dx) == 3 && dy >= -3 && dy <= 1) || (Math.abs(dx) <= 1 && dy == -3);
        if (n.contains("green goblin") || n.contains("vulture"))
            return (Math.abs(dx) <= 3 && dy == -2) || (Math.abs(dx) == 3 && dy >= -1 && dy <= 3);
        if (n.contains("fantastic") || n.contains("reed") || n.contains("sue storm") || n.contains("johnny") || n.contains("ben grimm"))
            return Math.abs(dx) + Math.abs(dy) <= 4 && (Math.abs(dx) == 3 || Math.abs(dy) == 3);
        if (n.contains("cyclops") || n.contains("x-men") || n.contains("jean grey") || n.contains("beast")
                || n.contains("iceman") || n.contains("rogue") || n.contains("gambit") || n.contains("jubilee"))
            return dx == 0 || dy == 0;
        // Every other roster entry receives a deterministic individual glyph,
        // so the complete roster does not collapse to one generic chest mark.
        int pattern = Math.floorMod(id, 5);
        if (pattern == 0) return dx == 0 || Math.abs(dx) == Math.abs(dy);
        if (pattern == 1) return dy == 0 || (Math.abs(dx) == 3 && Math.abs(dy) <= 3);
        if (pattern == 2) return dx * dx + dy * dy <= 8 && (dx == 0 || dy == 0 || Math.abs(dx) == Math.abs(dy));
        if (pattern == 3) return Math.abs(dx) + Math.abs(dy) == 3 || (Math.abs(dx) == 1 && dy == 0);
        return Math.abs(dx) <= 3 && (dy == -2 || dy == 2 || dx == 0);
    }
    private static int shift(int rgb, int amount) {
        return (clamp(((rgb >> 16) & 255) + amount) << 16) | (clamp(((rgb >> 8) & 255) + amount) << 8) | clamp((rgb & 255) + amount);
    }
    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}
