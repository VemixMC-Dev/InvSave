package com.creativeloadouts.mixin;

import com.creativeloadouts.gui.PresetPanelWidget;
import com.creativeloadouts.gui.RenamePresetScreen;
import com.creativeloadouts.gui.SmallActionButton;
import com.creativeloadouts.preset.PresetManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects the Creative Loadouts preset panel into the Creative Inventory screen.
 *
 * NOTE: x, y, and backgroundWidth are protected fields declared in HandledScreen.
 * We do NOT use @Shadow for them — since this mixin extends HandledScreen<ScreenHandler>,
 * they are inherited and directly accessible as this.x / this.y / this.backgroundWidth.
 * Using @Shadow on parent-class fields causes a MixinApplyError at runtime.
 */
@Mixin(CreativeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin extends HandledScreen<ScreenHandler> {

    private PresetPanelWidget creativeLoadouts$panel;

    // Required by the compiler because HandledScreen has no no-arg constructor.
    // Mixin rewrites bytecode at load time; this is never actually invoked.
    protected CreativeInventoryScreenMixin(ScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    // ── init ──────────────────────────────────────────────────────────────

    @Inject(method = "init", at = @At("TAIL"))
    private void creativeLoadouts$onInit(CallbackInfo ci) {
        // x, y, backgroundWidth are inherited protected fields from HandledScreen —
        // accessible directly without @Shadow.
        creativeLoadouts$panel = new PresetPanelWidget(this.x, this.y, this.backgroundWidth);
        creativeLoadouts$addPresetButtons();
    }

    private void creativeLoadouts$addPresetButtons() {
        PresetPanelWidget panel = creativeLoadouts$panel;
        PresetManager pm = PresetManager.getInstance();

        for (int i = 0; i < PresetManager.PRESET_COUNT; i++) {
            final int idx = i;

            // Save — captures current inventory into this preset slot
            addDrawableChild(new SmallActionButton(
                    panel.getButtonX(idx, 0), panel.getButtonY(idx),
                    PresetPanelWidget.BTN_W, PresetPanelWidget.BTN_H,
                    Text.literal("S"),
                    () -> pm.savePreset(idx)
            ));

            // Load — applies this preset to the player
            addDrawableChild(new SmallActionButton(
                    panel.getButtonX(idx, 1), panel.getButtonY(idx),
                    PresetPanelWidget.BTN_W, PresetPanelWidget.BTN_H,
                    Text.literal("L"),
                    () -> pm.loadPreset(idx)
            ));

            // Rename — opens the rename dialog
            addDrawableChild(new SmallActionButton(
                    panel.getButtonX(idx, 2), panel.getButtonY(idx),
                    PresetPanelWidget.BTN_W, PresetPanelWidget.BTN_H,
                    Text.literal("R"),
                    () -> this.client.setScreen(
                            new RenamePresetScreen((CreativeInventoryScreen)(Object)this, idx))
            ));

            // Delete — clears the preset back to default
            addDrawableChild(new SmallActionButton(
                    panel.getButtonX(idx, 3), panel.getButtonY(idx),
                    PresetPanelWidget.BTN_W, PresetPanelWidget.BTN_H,
                    Text.literal("D"),
                    () -> pm.deletePreset(idx)
            ));

            // Duplicate — copies this preset into the next slot (wraps around)
            addDrawableChild(new SmallActionButton(
                    panel.getButtonX(idx, 4), panel.getButtonY(idx),
                    PresetPanelWidget.BTN_W, PresetPanelWidget.BTN_H,
                    Text.literal("C"),
                    () -> pm.duplicatePreset(idx, (idx + 1) % PresetManager.PRESET_COUNT)
            ));
        }
    }

    // ── render ────────────────────────────────────────────────────────────

    @Inject(method = "render", at = @At("HEAD"))
    private void creativeLoadouts$onRenderHead(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (creativeLoadouts$panel != null) {
            creativeLoadouts$panel.render(context);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void creativeLoadouts$onRenderTail(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (creativeLoadouts$panel != null) {
            creativeLoadouts$panel.renderTooltips(context, mouseX, mouseY);
            creativeLoadouts$renderButtonTooltips(context, mouseX, mouseY);
        }
    }

    private void creativeLoadouts$renderButtonTooltips(DrawContext context, int mouseX, int mouseY) {
        for (int i = 0; i < PresetManager.PRESET_COUNT; i++) {
            for (int b = 0; b < 5; b++) {
                int bx = creativeLoadouts$panel.getButtonX(i, b);
                int by = creativeLoadouts$panel.getButtonY(i);
                if (mouseX >= bx && mouseX < bx + PresetPanelWidget.BTN_W
                        && mouseY >= by && mouseY < by + PresetPanelWidget.BTN_H) {
                    context.drawTooltip(textRenderer,
                            Text.literal(creativeLoadouts$buttonTooltip(b)), mouseX, mouseY);
                    return;
                }
            }
        }
    }

    private static String creativeLoadouts$buttonTooltip(int b) {
        return switch (b) {
            case 0 -> "Save inventory to this slot";
            case 1 -> "Load inventory from this slot";
            case 2 -> "Rename this preset";
            case 3 -> "Delete this preset";
            case 4 -> "Duplicate to next slot";
            default -> "";
        };
    }
}
