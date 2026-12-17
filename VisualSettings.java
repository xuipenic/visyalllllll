package ru.xuipenic.minevisuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class VisualSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mine-visuals-100.json");
    public static final Map<String, Boolean> enabled = new LinkedHashMap<>();
    public static boolean compactHud = false;
    public static boolean background = true;
    public static boolean shadow = true;
    public static boolean emeraldAccent = true;

    private VisualSettings() {}

    public static boolean isEnabled(String id, boolean fallback) {
        return enabled.getOrDefault(id, fallback);
    }
    public static void setEnabled(String id, boolean value) {
        enabled.put(id, value);
        save();
    }
    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject json = GSON.fromJson(Files.readString(FILE), JsonObject.class);
            if (json == null) return;
            if (json.has("features") && json.get("features").isJsonObject()) {
                for (var entry : json.getAsJsonObject("features").entrySet()) {
                    if (entry.getValue().isJsonPrimitive()) enabled.put(entry.getKey(), entry.getValue().getAsBoolean());
                }
            }
            compactHud = read(json, "compactHud", false);
            background = read(json, "background", true);
            shadow = read(json, "shadow", true);
            emeraldAccent = read(json, "emeraldAccent", true);
        } catch (Exception e) {
            System.err.println("[MINE VISUALS] Config load failed: " + e.getMessage());
        }
    }
    private static boolean read(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }
    public static void save() {
        JsonObject json = new JsonObject();
        JsonObject features = new JsonObject();
        enabled.forEach(features::addProperty);
        json.add("features", features);
        json.addProperty("compactHud", compactHud);
        json.addProperty("background", background);
        json.addProperty("shadow", shadow);
        json.addProperty("emeraldAccent", emeraldAccent);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json));
        } catch (IOException e) {
            System.err.println("[MINE VISUALS] Config save failed: " + e.getMessage());
        }
    }
}
