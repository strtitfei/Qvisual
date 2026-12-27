package com.qvisual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Minimal persistent store for the ClickGUI: one float/bool value per module
 * setting, keyed by "<Category>.<Module>.<Setting>". Saved as pretty JSON to
 * config/qvisual.json so it survives restarts.
 */
public final class QVisualConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("qvisual.json");

    private static Map<String, Object> values = new LinkedHashMap<>();

    private QVisualConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            String json = Files.readString(FILE, StandardCharsets.UTF_8);
            Map<?, ?> raw = GSON.fromJson(json, Map.class);
            values = new LinkedHashMap<>();
            if (raw != null) {
                for (Map.Entry<?, ?> e : raw.entrySet()) {
                    values.put(String.valueOf(e.getKey()), e.getValue());
                }
            }
        } catch (IOException e) {
            values = new LinkedHashMap<>();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(values), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Non-fatal: settings just won't persist this session.
        }
    }

    public static boolean getBool(String key, boolean def) {
        Object v = values.get(key);
        return v instanceof Boolean ? (Boolean) v : def;
    }

    public static void setBool(String key, boolean value) {
        values.put(key, value);
        save();
    }

    public static float getFloat(String key, float def) {
        Object v = values.get(key);
        return v instanceof Number ? ((Number) v).floatValue() : def;
    }

    public static void setFloat(String key, float value) {
        values.put(key, value);
        save();
    }
}
