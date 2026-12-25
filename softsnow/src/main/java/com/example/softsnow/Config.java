package com.example.softsnow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public enum Footprints { OFF, PLAYERS, ALL }
    public enum Healing { OFF, SLOW, FAST }

    public volatile int amount = 8;          // 0..8 пикселей
    public volatile int radius = 32;         // 16..64 блока
    public volatile int footprintDepth = 3;  // 1..7
    public volatile boolean everywhere = false;
    public volatile Footprints footprints = Footprints.ALL;
    public volatile Healing healing = Healing.SLOW;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("softsnow.json");
    private static Config instance = new Config();

    public static Config get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) instance = c;
            }
        } catch (Exception e) {
            System.err.println("[softsnow] config load failed: " + e);
        }
        Config c = instance;
        c.amount = Math.max(0, Math.min(8, c.amount));
        c.radius = Math.max(16, Math.min(64, c.radius));
        c.footprintDepth = Math.max(1, Math.min(7, c.footprintDepth));
        if (c.footprints == null) c.footprints = Footprints.ALL;
        if (c.healing == null) c.healing = Healing.SLOW;
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (Exception e) {
            System.err.println("[softsnow] config save failed: " + e);
        }
    }
}
