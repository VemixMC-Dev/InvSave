package com.creativeloadouts.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.text.Text;

/**
 * A compact button (16×12) that renders with a flat, vanilla-palette style.
 * Used for the Save / Load / Rename / Delete / Duplicate actions per preset row.
 *
 * Extends ClickableWidget (rather than PressableWidget) because PressableWidget
 * made renderWidget final in 1.21.11, preventing fully-custom drawing.
 */
public class SmallActionButton extends ClickableWidget {

    // Background colors matching the vanilla container palette
    private static final int COLOR_NORMAL        = 0xFF8B8B8B;
    private static final int COLOR_HOVERED       = 0xFFADADAD;
    private static final int COLOR_DISABLED      = 0xFF5A5A5A;
    private static final int COLOR_BORDER_LIGHT  = 0xFFFFFFFF;
    private static final int COLOR_BORDER_DARK   = 0xFF373737;
    private static final int COLOR_TEXT          = 0xFFFFFFFF;
    private static final int COLOR_TEXT_DISABLED = 0xFFA0A0A0;

    private final Runnable action;

    public SmallActionButton(int x, int y, int width, int height, Text label, Runnable action) {
        super(x, y, width, height, label);
        this.action = action;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (this.active && this.isValidClickButton(click.buttonInfo()) && this.isMouseOver(click.x(), click.y())) {
            action.run();
            return true;
        }
        return false;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();

        // Background fill
        int bgColor = !this.active ? COLOR_DISABLED : (this.isHovered() ? COLOR_HOVERED : COLOR_NORMAL);
        context.fill(x, y, x + w, y + h, bgColor);

        // Top-left highlight (light edge)
        context.fill(x,         y,         x + w - 1, y + 1,     COLOR_BORDER_LIGHT); // top
        context.fill(x,         y,         x + 1,     y + h - 1, COLOR_BORDER_LIGHT); // left
        // Bottom-right shadow (dark edge)
        context.fill(x + 1,     y + h - 1, x + w,     y + h,     COLOR_BORDER_DARK); // bottom
        context.fill(x + w - 1, y + 1,     x + w,     y + h,     COLOR_BORDER_DARK); // right

        // Centered label text
        int textColor = this.active ? COLOR_TEXT : COLOR_TEXT_DISABLED;
        context.drawCenteredTextWithShadow(
                MinecraftClient.getInstance().textRenderer,
                getMessage(),
                x + w / 2,
                y + (h - 7) / 2,
                textColor
        );
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
