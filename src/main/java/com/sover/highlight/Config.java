package com.sover.highlight;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sover_highlight.json");

    public boolean enabled = true;
    /** lower-case player name -> 0xRRGGBB */
    public Map<String, Integer> players = new LinkedHashMap<>();

    public static final Config INSTANCE = load();

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null && c.players != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[SoverHighlight] bad config: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[SoverHighlight] save failed: " + e);
        }
    }

    public static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
