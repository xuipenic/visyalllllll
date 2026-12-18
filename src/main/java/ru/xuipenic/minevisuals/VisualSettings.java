package ru.xuipenic.minevisuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

public final class VisualSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir();
    private static final Path FILE = CONFIG_DIR.resolve("mine-visuals-100.json");
    private static final Path PROFILE = CONFIG_DIR.resolve("mine-visuals-profile.json");
    public static final Map<String, Boolean> enabled = new LinkedHashMap<>();
    public static boolean compactHud = false;
    public static boolean background = true;
    public static boolean shadow = true;
    public static boolean emeraldAccent = true;
    public static String lastMarker = "";
    public static int waypointX;
    public static int waypointZ;
    public static boolean waypointSet = false;
    public static int hudX = 8;
    public static int hudY = 8;
    public static float hudScale = 1.0f;
    public static boolean hudEditor = false;\n    public static boolean hudVisible = true;

    private VisualSettings() {}
    public static boolean isEnabled(String id, boolean fallback) { return enabled.getOrDefault(id, fallback); }
    public static void setEnabled(String id, boolean value) { enabled.put(id, value); save(); }

    public static void setWaypoint(int x, int z) {
        waypointX = x;
        waypointZ = z;
        waypointSet = true;
        lastMarker = x + " / " + z;
        save();
    }

    public static void clearWaypoint() {
        waypointSet = false;
        lastMarker = "";
        save();
    }

    public static void saveMarker(int x, int y, int z) {
        lastMarker = x + " / " + y + " / " + z;
        save();
    }

    public static void saveProfile() {
        save();
        try {
            Files.copy(FILE, PROFILE, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[MINE VISUALS] Profile saved.");
        } catch (IOException e) {
            System.err.println("[MINE VISUALS] Profile save failed: " + e.getMessage());
        }
    }

    public static void loadProfile() {
        if (!Files.exists(PROFILE)) {
            System.out.println("[MINE VISUALS] No saved profile yet. Press F7 first.");
            return;
        }
        try {
            Files.copy(PROFILE, FILE, StandardCopyOption.REPLACE_EXISTING);
            enabled.clear();
            load();
            System.out.println("[MINE VISUALS] Profile loaded.");
        } catch (IOException e) {
            System.err.println("[MINE VISUALS] Profile load failed: " + e.getMessage());
        }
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
            if (json.has("lastMarker") && json.get("lastMarker").isJsonPrimitive()) lastMarker = json.get("lastMarker").getAsString();
            waypointX = json.has("waypointX") ? json.get("waypointX").getAsInt() : 0;
            waypointZ = json.has("waypointZ") ? json.get("waypointZ").getAsInt() : 0;
            waypointSet = read(json, "waypointSet", false);
            hudX = json.has("hudX") ? json.get("hudX").getAsInt() : 8;
            hudY = json.has("hudY") ? json.get("hudY").getAsInt() : 8;
            hudScale = json.has("hudScale") ? Math.max(0.6f, Math.min(1.8f, json.get("hudScale").getAsFloat())) : 1.0f;
            hudEditor = false;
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
        json.addProperty("lastMarker", lastMarker);
        json.addProperty("waypointX", waypointX);
        json.addProperty("waypointZ", waypointZ);
        json.addProperty("waypointSet", waypointSet);
        json.addProperty("hudX", hudX);
        json.addProperty("hudY", hudY);
        json.addProperty("hudScale", hudScale);\n        json.addProperty("hudVisible", hudVisible);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json));
        } catch (IOException e) {
            System.err.println("[MINE VISUALS] Config save failed: " + e.getMessage());
        }
    }
}