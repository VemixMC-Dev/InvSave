package com.creativeloadouts.gui;

import com.creativeloadouts.preset.PresetManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * A minimal modal screen that lets the player rename a preset.
 * Pressing the Confirm button saves the name and returns to the
 * previous screen. Escape or Cancel discards the change.
 */
public class RenamePresetScreen extends Screen {

    private static final int PANEL_W = 200;
    private static final int PANEL_H = 60;

    private final Screen parent;
    private final int presetIndex;
    private TextFieldWidget nameField;

    public RenamePresetScreen(Screen parent, int presetIndex) {
        super(Text.literal("Rename Preset"));
        this.parent = parent;
        this.presetIndex = presetIndex;
    }

    @Override
    protected void init() {
        int cx = this.width  / 2;
        int cy = this.height / 2;

        int panelX = cx - PANEL_W / 2;
        int panelY = cy - PANEL_H / 2;

        // Text input field
        nameField = new TextFieldWidget(
                textRenderer,
                panelX + 5, panelY + 18,
                PANEL_W - 10, 16,
                Text.literal("Preset name")
        );
        nameField.setMaxLength(32);
        nameField.setText(PresetManager.getInstance().getPreset(presetIndex).getName());
        nameField.setFocused(true);
        addDrawableChild(nameField);

        // Confirm button
        addDrawableChild(ButtonWidget.builder(Text.literal("Confirm"), btn -> confirm())
                .dimensions(cx - 51, panelY + PANEL_H - 16, 50, 14)
                .build());

        // Cancel button
        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), btn -> cancel())
                .dimensions(cx + 1, panelY + PANEL_H - 16, 50, 14)
                .build());
    }

    private void confirm() {
        PresetManager.getInstance().renamePreset(presetIndex, nameField.getText());
        close();
    }

    private void cancel() {
        close();
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Darken the screen behind the dialog without calling renderBackground,
        // which would trigger applyBlur a second time and crash in 1.21.11.
        context.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);

        int cx = this.width  / 2;
        int cy = this.height / 2;
        int panelX = cx - PANEL_W / 2;
        int panelY = cy - PANEL_H / 2;

        // Panel background (vanilla container gray)
        context.fill(panelX - 1, panelY - 1, panelX + PANEL_W + 1, panelY + PANEL_H + 1, 0xFF373737);
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xFFC6C6C6);

        // Title text
        context.drawTextWithShadow(textRenderer, title, panelX + 5, panelY + 5, 0xFF404040);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
