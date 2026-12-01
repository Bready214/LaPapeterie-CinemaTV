package com.cinematv.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** Tuile colorée façon "smart TV". */
public class AppTile extends AbstractButton {
    private final int color;
    private final Runnable action;

    public AppTile(int x, int y, int w, int h, String name, int color, Runnable action) {
        super(x, y, w, h, Component.literal(name));
        this.color = color;
        this.action = action;
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean hover = isHoveredOrFocused();
        if (hover) g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFFFFFFFF);
        g.fillGradient(x, y, x + w, y + h, color, darken(color));
        var font = Minecraft.getInstance().font;
        g.drawCenteredString(font, getMessage(), x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private static int darken(int c) {
        int r = (c >> 16 & 0xFF) * 6 / 10, gr = (c >> 8 & 0xFF) * 6 / 10, b = (c & 0xFF) * 6 / 10;
        return 0xFF000000 | r << 16 | gr << 8 | b;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
