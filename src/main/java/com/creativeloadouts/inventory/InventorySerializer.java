package com.creativeloadouts.inventory;

import com.creativeloadouts.CreativeLoadouts;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;

/**
 * Converts ItemStack instances to and from JsonElement using Minecraft's own
 * ItemStack.CODEC so that all NBT / component data is preserved exactly.
 */
public final class InventorySerializer {

    private InventorySerializer() {}

    /**
     * Serializes a single ItemStack to a JsonElement.
     * Empty stacks are serialised as an empty JsonObject so the slot position
     * is always present in the saved file.
     */
    public static JsonElement stackToJson(ItemStack stack, RegistryWrapper.WrapperLookup registries) {
        if (stack.isEmpty()) {
            return new JsonObject(); // empty sentinel
        }
        try {
            RegistryOps<JsonElement> ops = registries.getOps(JsonOps.INSTANCE);
            return ItemStack.CODEC.encodeStart(ops, stack)
                    .resultOrPartial(err -> CreativeLoadouts.LOGGER.error("Failed to encode ItemStack: {}", err))
                    .orElse(new JsonObject());
        } catch (Exception e) {
            CreativeLoadouts.LOGGER.error("Exception encoding ItemStack", e);
            return new JsonObject();
        }
    }

    /**
     * Deserializes a JsonElement back into an ItemStack.
     * Returns ItemStack.EMPTY on any failure or for the empty sentinel.
     */
    public static ItemStack stackFromJson(JsonElement json, RegistryWrapper.WrapperLookup registries) {
        if (json == null || !json.isJsonObject() || json.getAsJsonObject().isEmpty()) {
            return ItemStack.EMPTY;
        }
        try {
            RegistryOps<JsonElement> ops = registries.getOps(JsonOps.INSTANCE);
            return ItemStack.CODEC.decode(ops, json)
                    .resultOrPartial(err -> CreativeLoadouts.LOGGER.error("Failed to decode ItemStack: {}", err))
                    .map(pair -> pair.getFirst())
                    .orElse(ItemStack.EMPTY);
        } catch (Exception e) {
            CreativeLoadouts.LOGGER.error("Exception decoding ItemStack", e);
            return ItemStack.EMPTY;
        }
    }

    /**
     * Convenience: obtain the registry lookup from the current client world.
     * Returns null when called outside of an active world (should not happen
     * during normal mod usage since the creative screen requires a world).
     */
    public static RegistryWrapper.WrapperLookup getRegistries() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            CreativeLoadouts.LOGGER.error("getRegistries() called with no active world");
            return null;
        }
        return client.world.getRegistryManager();
    }
}
