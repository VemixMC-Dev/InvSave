package com.creativeloadouts.gui;

import com.creativeloadouts.preset.InventoryPreset;
import com.creativeloadouts.preset.PresetManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Handles the visual rendering of the preset panel (background, labels, item
 * preview icons).  Button widgets themselves are registered on the parent screen
 * by {@link CreativeInventoryScreenMixin} so Minecraft's focus / click system
 * manages them normally.
 *
 * This class is NOT a widget; it is called from the mixin's render method.
 */
public final class PresetPanelWidget {

    // ── Panel geometry ─────────────────────────────────────────────────────

    /** Horizontal gap between the creative-inventory background and our panel. */
    public static final int PANEL_OFFSET_X = 4;

    /** Panel outer dimensions. */
    public static final int PANEL_W = 98;
    public static final int PANEL_H = 136; // matches creative screen backgroundHeight

    // Per-entry layout (all relative to the top-left of the content area)
    private static final int ENTRY_H       = 24; // height of one preset row
    private static final int ENTRY_GAP     = 2;  // vertical gap between rows
    private static final int CONTENT_PAD_X = 3;  // inner horizontal padding
    private static final int CONTENT_PAD_Y = 4;  // inner top/bottom padding

    // Button geometry within a row
    public static final int BTN_W = 16;
    public static final int BTN_H = 12;
    private static final int BTN_GAP = 3; // gap between buttons

    // Panel border colors (matches vanilla container texture palette)
    private static final int COLOR_PANEL_BG      = 0xFFC6C6C6;
    private static final int COLOR_BORDER_OUTER  = 0xFF373737;
    private static final int COLOR_BORDER_INNER  = 0xFFFFFFFF;
    private static final int COLOR_ENTRY_BG      = 0xFFB8B8B8;
    private static final int COLOR_LABEL         = 0xFF404040;

    // ── State ──────────────────────────────────────────────────────────────

    private final int panelX;
    private final int panelY;

    /**
     * @param screenX The HandledScreen.x value (top-left of the creative background).
     * @param screenY The HandledScreen.y value.
     * @param bgWidth The creative background width (backgroundWidth field).
     */
    public PresetPanelWidget(int screenX, int screenY, int bgWidth) {
        this.panelX = screenX + bgWidth + PANEL_OFFSET_X;
        this.panelY = screenY;
    }

    // ── Public queries for button placement ────────────────────────────────

    /**
     * Returns the absolute screen X for the start of a button row in a given preset row.
     * Button index: 0=Save, 1=Load, 2=Rename, 3=Delete, 4=Duplicate
     */
    public int getButtonX(int presetIndex, int buttonIndex) {
        int entryX = panelX + CONTENT_PAD_X;
        return entryX + buttonIndex * (BTN_W + BTN_GAP);
    }

    /**
     * Returns the absolute screen Y for the button row inside a given preset row.
     */
    public int getButtonY(int presetIndex) {
        return panelY + CONTENT_PAD_Y + presetIndex * (ENTRY_H + ENTRY_GAP) + 12;
    }

    // ── Rendering ──────────────────────────────────────────────────────────

    /**
     * Called from the mixin's render() method (before super so buttons draw on top).
     */
    public void render(DrawContext context) {
        drawPanelBackground(context);

        PresetManager pm = PresetManager.getInstance();
        for (int i = 0; i < PresetManager.PRESET_COUNT; i++) {
            drawPresetEntry(context, i, pm.getPreset(i));
        }
    }

    private void drawPanelBackground(DrawContext context) {
        int x = panelX;
        int y = panelY;
        int w = PANEL_W;
        int h = PANEL_H;

        // Outer dark border
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, COLOR_BORDER_OUTER);
        // Inner highlight (top-left edges)
        context.fill(x, y, x + w, y + 1,     COLOR_BORDER_INNER);
        context.fill(x, y, x + 1, y + h,     COLOR_BORDER_INNER);
        // Main background
        context.fill(x + 1, y + 1, x + w, y + h, COLOR_PANEL_BG);
    }

    private void drawPresetEntry(DrawContext context, int index, InventoryPreset preset) {
        int entryX = panelX + CONTENT_PAD_X;
        int entryY = panelY + CONTENT_PAD_Y + index * (ENTRY_H + ENTRY_GAP);

        int entryW = PANEL_W - CONTENT_PAD_X * 2;

        // Entry background tint
        context.fill(entryX, entryY, entryX + entryW, entryY + ENTRY_H, COLOR_ENTRY_BG);

        // Item preview icon (16×16, or nothing if empty)
        ItemStack preview = preset.getPreviewItem(com.creativeloadouts.inventory.InventorySerializer.getRegistries());
        if (!preview.isEmpty()) {
            context.drawItem(preview, entryX, entryY);
        }

        // Preset name label (shifted right of the icon, 18px)
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        String name = preset.getName();
        // Truncate if too long to fit
        int maxNameW = entryW - 20; // 18 icon + 2 gap
        if (tr.getWidth(name) > maxNameW) {
            name = tr.trimToWidth(name, maxNameW - tr.getWidth("…")) + "…";
        }
        context.drawTextWithShadow(tr, Text.literal(name), entryX + 18, entryY + 2, COLOR_LABEL);

        // Button row is rendered by actual SmallActionButton widgets (added to the screen)
    }

    // ── Tooltip helpers ────────────────────────────────────────────────────

    /**
     * Renders tooltip text if the mouse is over the name area of a preset entry.
     * Called after super.render() so the tooltip floats on top.
     */
    public void renderTooltips(DrawContext context, int mouseX, int mouseY) {
        PresetManager pm = PresetManager.getInstance();
        for (int i = 0; i < PresetManager.PRESET_COUNT; i++) {
            int entryX = panelX + CONTENT_PAD_X;
            int entryY = panelY + CONTENT_PAD_Y + i * (ENTRY_H + ENTRY_GAP);
            int entryW = PANEL_W - CONTENT_PAD_X * 2;

            if (mouseX >= entryX && mouseX < entryX + entryW
                    && mouseY >= entryY && mouseY < entryY + 10) {

                ItemStack preview = pm.getPreset(i).getPreviewItem(com.creativeloadouts.inventory.InventorySerializer.getRegistries());
                if (!preview.isEmpty()) {
                    context.drawItemTooltip(MinecraftClient.getInstance().textRenderer, preview, mouseX, mouseY);
                }
            }
        }
    }
}
