package com.creativeloadouts.inventory;

import com.creativeloadouts.CreativeLoadouts;
import com.creativeloadouts.preset.InventoryPreset;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.registry.RegistryWrapper;

public final class InventoryLoader {

    private static final int HELMET_SLOT       = 5;
    private static final int CHESTPLATE_SLOT   = 6;
    private static final int LEGGINGS_SLOT     = 7;
    private static final int BOOTS_SLOT        = 8;
    private static final int MAIN_SLOT_START   = 9;
    private static final int HOTBAR_SLOT_START = 36;
    private static final int OFFHAND_SLOT      = 45;

    private static final int INV_BOOTS_SLOT      = 36;
    private static final int INV_LEGGINGS_SLOT   = 37;
    private static final int INV_CHESTPLATE_SLOT = 38;
    private static final int INV_HELMET_SLOT     = 39;
    private static final int INV_OFFHAND_SLOT    = 40;

    private InventoryLoader() {}

    /**
     * Applies a preset to the player, decoding ItemStacks against the
     * *current* world's registry to avoid cross-world ID mismatches.
     */
    public static void applyPreset(InventoryPreset preset) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;

        if (player == null) {
            CreativeLoadouts.LOGGER.warn("applyPreset called with no player");
            return;
        }
        if (!player.isCreative()) {
            CreativeLoadouts.LOGGER.warn("applyPreset called outside creative mode – aborting");
            return;
        }

        // Always use the current world's registry – never a cached one.
        RegistryWrapper.WrapperLookup registries = InventorySerializer.getRegistries();
        if (registries == null) return;

        ItemStack[] main  = preset.getMain(registries);
        ItemStack[] armor = preset.getArmor(registries);
        ItemStack offhand = preset.getOffhand(registries);

        for (int i = 0; i < 9; i++)
            setSlot(player, HOTBAR_SLOT_START + i, main[i]);
        for (int i = 9; i < 36; i++)
            setSlot(player, MAIN_SLOT_START + (i - 9), main[i]);

        setSlot(player, HELMET_SLOT,     armor[3]);
        setSlot(player, CHESTPLATE_SLOT, armor[2]);
        setSlot(player, LEGGINGS_SLOT,   armor[1]);
        setSlot(player, BOOTS_SLOT,      armor[0]);
        setSlot(player, OFFHAND_SLOT,    offhand);
    }

    private static void setSlot(ClientPlayerEntity player, int handlerSlot, ItemStack stack) {
        ItemStack toSet = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();

        player.networkHandler.sendPacket(new CreativeInventoryActionC2SPacket(handlerSlot, toSet.copy()));

        if (handlerSlot >= HOTBAR_SLOT_START && handlerSlot <= HOTBAR_SLOT_START + 8)
            player.getInventory().setStack(handlerSlot - HOTBAR_SLOT_START, toSet);
        else if (handlerSlot >= MAIN_SLOT_START && handlerSlot <= MAIN_SLOT_START + 26)
            player.getInventory().setStack(9 + (handlerSlot - MAIN_SLOT_START), toSet);
        else if (handlerSlot == BOOTS_SLOT)      player.getInventory().setStack(INV_BOOTS_SLOT, toSet);
        else if (handlerSlot == LEGGINGS_SLOT)   player.getInventory().setStack(INV_LEGGINGS_SLOT, toSet);
        else if (handlerSlot == CHESTPLATE_SLOT) player.getInventory().setStack(INV_CHESTPLATE_SLOT, toSet);
        else if (handlerSlot == HELMET_SLOT)     player.getInventory().setStack(INV_HELMET_SLOT, toSet);
        else if (handlerSlot == OFFHAND_SLOT)    player.getInventory().setStack(INV_OFFHAND_SLOT, toSet);
    }

    /**
     * Captures the current player inventory into a preset as raw JSON,
     * using the current world's registry.
     */
    public static void captureInto(InventoryPreset preset) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;

        if (player == null) {
            CreativeLoadouts.LOGGER.warn("captureInto called with no player");
            return;
        }

        RegistryWrapper.WrapperLookup registries = InventorySerializer.getRegistries();
        if (registries == null) return;

        for (int i = 0; i < 36; i++)
            preset.setMain(i, player.getInventory().getStack(i).copy(), registries);
        for (int i = 0; i < 4; i++)
            preset.setArmor(i, player.getInventory().getStack(INV_BOOTS_SLOT + i).copy(), registries);
        preset.setOffhand(player.getInventory().getStack(INV_OFFHAND_SLOT).copy(), registries);
    }
}
