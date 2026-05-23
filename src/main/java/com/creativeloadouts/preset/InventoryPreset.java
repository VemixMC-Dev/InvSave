package com.creativeloadouts.preset;

import com.creativeloadouts.inventory.InventorySerializer;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryWrapper;

/**
 * Holds a snapshot of the player's full inventory as raw JSON so that
 * ItemStack objects are always decoded against the *current* world's
 * registry – avoiding cross-world registry-ID mismatches.
 *
 * Slot layout:
 *   main[0..8]   = hotbar slots 0-8
 *   main[9..35]  = main inventory rows
 *   armor[0]     = boots
 *   armor[1]     = leggings
 *   armor[2]     = chestplate
 *   armor[3]     = helmet
 *   offhand      = offhand slot
 */
public class InventoryPreset {

    private String name;

    // Raw JSON representation – never stale across world changes.
    private final JsonElement[] mainJson  = new JsonElement[36];
    private final JsonElement[] armorJson = new JsonElement[4];
    private JsonElement offhandJson = new JsonObject(); // empty sentinel

    public InventoryPreset(String name) {
        this.name = name;
        JsonObject empty = new JsonObject();
        for (int i = 0; i < 36; i++) mainJson[i]  = empty;
        for (int i = 0; i < 4;  i++) armorJson[i] = empty;
    }

    // ── Name ──────────────────────────────────────────────────────────────

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // ── Raw JSON accessors (used by PresetManager for persistence) ─────────

    public JsonElement[] getMainJson()  { return mainJson; }
    public JsonElement[] getArmorJson() { return armorJson; }
    public JsonElement   getOffhandJson() { return offhandJson; }
    public void setOffhandJson(JsonElement e) { offhandJson = e; }

    // ── Live ItemStack accessors – always decoded against current registry ──

    public ItemStack[] getMain(RegistryWrapper.WrapperLookup registries) {
        ItemStack[] stacks = new ItemStack[36];
        for (int i = 0; i < 36; i++)
            stacks[i] = InventorySerializer.stackFromJson(mainJson[i], registries);
        return stacks;
    }

    public ItemStack[] getArmor(RegistryWrapper.WrapperLookup registries) {
        ItemStack[] stacks = new ItemStack[4];
        for (int i = 0; i < 4; i++)
            stacks[i] = InventorySerializer.stackFromJson(armorJson[i], registries);
        return stacks;
    }

    public ItemStack getOffhand(RegistryWrapper.WrapperLookup registries) {
        return InventorySerializer.stackFromJson(offhandJson, registries);
    }

    /** Returns first non-empty hotbar item for UI preview. */
    public ItemStack getPreviewItem(RegistryWrapper.WrapperLookup registries) {
        ItemStack[] main = getMain(registries);
        for (int i = 0; i < 9; i++)  if (!main[i].isEmpty()) return main[i];
        for (int i = 9; i < 36; i++) if (!main[i].isEmpty()) return main[i];
        return ItemStack.EMPTY;
    }

    /** Deep-copies this preset. */
    public InventoryPreset copy() {
        InventoryPreset copy = new InventoryPreset(this.name);
        for (int i = 0; i < 36; i++) copy.mainJson[i]  = mainJson[i].deepCopy();
        for (int i = 0; i < 4;  i++) copy.armorJson[i] = armorJson[i].deepCopy();
        copy.offhandJson = offhandJson.deepCopy();
        return copy;
    }

    // ── Capture from live ItemStacks (called by InventoryLoader) ───────────

    public void setMain(int index, ItemStack stack, RegistryWrapper.WrapperLookup registries) {
        mainJson[index] = InventorySerializer.stackToJson(stack, registries);
    }

    public void setArmor(int index, ItemStack stack, RegistryWrapper.WrapperLookup registries) {
        armorJson[index] = InventorySerializer.stackToJson(stack, registries);
    }

    public void setOffhand(ItemStack stack, RegistryWrapper.WrapperLookup registries) {
        offhandJson = InventorySerializer.stackToJson(stack, registries);
    }

    // ── Bulk JSON load (called by PresetManager during file read) ───────────

    public void loadFromJson(JsonObject obj) {
        if (obj.has("name")) name = obj.get("name").getAsString();
        if (obj.has("main")) {
            JsonArray arr = obj.getAsJsonArray("main");
            for (int i = 0; i < 36 && i < arr.size(); i++)
                mainJson[i] = arr.get(i);
        }
        if (obj.has("armor")) {
            JsonArray arr = obj.getAsJsonArray("armor");
            for (int i = 0; i < 4 && i < arr.size(); i++)
                armorJson[i] = arr.get(i);
        }
        if (obj.has("offhand")) offhandJson = obj.get("offhand");
    }

    /** Serialises this preset to JSON for file storage. */
    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("name", name);

        JsonArray mainArray = new JsonArray();
        for (JsonElement e : mainJson) mainArray.add(e);
        obj.add("main", mainArray);

        JsonArray armorArray = new JsonArray();
        for (JsonElement e : armorJson) armorArray.add(e);
        obj.add("armor", armorArray);

        obj.add("offhand", offhandJson);
        return obj;
    }
}
