package com.creativeloadouts.preset;

import com.creativeloadouts.CreativeLoadouts;
import com.google.gson.*;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Manages the five inventory presets: in-memory CRUD and JSON persistence.
 *
 * Presets are stored in:
 *   <game-dir>/creative_loadouts/presets.json
 */
public final class PresetManager {

    public static final int PRESET_COUNT = 5;

    private static final PresetManager INSTANCE = new PresetManager();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_DIR  = Paths.get("creative_loadouts");
    private static final Path SAVE_FILE = SAVE_DIR.resolve("presets.json");

    private final InventoryPreset[] presets = new InventoryPreset[PRESET_COUNT];

    private PresetManager() {
        for (int i = 0; i < PRESET_COUNT; i++)
            presets[i] = new InventoryPreset("Inventory " + (i + 1));
    }

    public static PresetManager getInstance() { return INSTANCE; }

    public InventoryPreset getPreset(int index) { return presets[index]; }

    // ── CRUD ───────────────────────────────────────────────────────────────

    public void savePreset(int index) {
        com.creativeloadouts.inventory.InventoryLoader.captureInto(presets[index]);
        save();
    }

    public void loadPreset(int index) {
        com.creativeloadouts.inventory.InventoryLoader.applyPreset(presets[index]);
    }

    public void renamePreset(int index, String newName) {
        presets[index].setName(newName.isBlank() ? "Inventory " + (index + 1) : newName);
        save();
    }

    public void deletePreset(int index) {
        presets[index] = new InventoryPreset("Inventory " + (index + 1));
        save();
    }

    public void duplicatePreset(int src, int dst) {
        InventoryPreset copy = presets[src].copy();
        copy.setName(presets[dst].getName());
        presets[dst] = copy;
        save();
    }

    // ── Persistence ────────────────────────────────────────────────────────

    /**
     * Loads raw JSON from disk – no registry needed since ItemStacks are
     * decoded lazily at apply-time against the current world's registry.
     */
    public void load() {
        if (!Files.exists(SAVE_FILE)) return;
        try (Reader reader = Files.newBufferedReader(SAVE_FILE, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null || !root.has("presets")) return;

            JsonArray array = root.getAsJsonArray("presets");
            for (int i = 0; i < PRESET_COUNT && i < array.size(); i++)
                presets[i].loadFromJson(array.get(i).getAsJsonObject());

            CreativeLoadouts.LOGGER.info("Loaded presets from {}", SAVE_FILE);
        } catch (IOException | JsonParseException e) {
            CreativeLoadouts.LOGGER.error("Failed to load presets from {}", SAVE_FILE, e);
        }
    }

    public void save() {
        try {
            Files.createDirectories(SAVE_DIR);
            JsonObject root = new JsonObject();
            JsonArray array = new JsonArray();
            for (InventoryPreset preset : presets) array.add(preset.toJson());
            root.add("presets", array);
            try (Writer writer = Files.newBufferedWriter(SAVE_FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException e) {
            CreativeLoadouts.LOGGER.error("Failed to save presets to {}", SAVE_FILE, e);
        }
    }
}
