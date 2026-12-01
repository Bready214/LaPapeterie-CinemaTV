package com.cinematv.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Commandes façon contrôleur DJ : potards, faders, pads. */
public final class DjWidgets {

    private static void ring(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            int x = cx + (int) Math.round(Math.cos(a) * r), y = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    private static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int w = (int) Math.sqrt(r * r - dy * dy);
            g.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, color);
        }
    }

    private static void line(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= n; i++) {
            int x = x0 + (x1 - x0) * i / Math.max(1, n), y = y0 + (y1 - y0) * i / Math.max(1, n);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    /**
     * Potard rotatif : glisser verticalement pour tourner, double-clic (ou clic droit) = position centrale.
     * Arc lumineux de 270° comme sur un vrai contrôleur.
     */
    public static class Knob extends AbstractWidget {
        private final int min, max, center;
        private final IntSupplier get;
        private final IntConsumer set;
        private final String label;
        private final int accent;
        private long lastClick;
        private double dragAcc;

        public Knob(int x, int y, int size, String label, int min, int max, int center, int accent,
                    IntSupplier get, IntConsumer set) {
            super(x, y, size, size + 9, Component.literal(label));
            this.min = min;
            this.max = max;
            this.center = center;
            this.get = get;
            this.set = set;
            this.label = label;
            this.accent = accent;
        }

        private float frac(int v) {
            return (v - min) / (float) (max - min);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
            int s = getWidth(), cx = getX() + s / 2, cy = getY() + s / 2, r = s / 2 - 1;
            int v = get.getAsInt();
            // arc de valeur (depuis le centre pour les potards bipolaires)
            double a0 = Math.toRadians(135), span = Math.toRadians(270);
            float fc = frac(center), fv = frac(v);
            for (int i = 0; i <= 60; i++) {
                float f = i / 60f;
                double a = a0 + span * f;
                boolean lit = (f >= Math.min(fc, fv) && f <= Math.max(fc, fv)) && v != center;
                int col = lit ? accent : 0xFF2A3040;
                int x = cx + (int) Math.round(Math.cos(a) * r), y = cy + (int) Math.round(Math.sin(a) * r);
                g.fill(x, y, x + 1, y + 1, col);
                int x2 = cx + (int) Math.round(Math.cos(a) * (r - 1)), y2 = cy + (int) Math.round(Math.sin(a) * (r - 1));
                g.fill(x2, y2, x2 + 1, y2 + 1, col);
            }
            disc(g, cx, cy, r - 3, isHoveredOrFocused() ? 0xFF3A4150 : 0xFF2B303B);
            ring(g, cx, cy, r - 3, 0xFF4A5162);
            double a = a0 + span * fv;
            line(g, cx, cy, cx + (int) Math.round(Math.cos(a) * (r - 4)), cy + (int) Math.round(Math.sin(a) * (r - 4)), 0xFFFFFFFF);
            var font = Minecraft.getInstance().font;
            g.pose().pushPose();
            g.pose().translate(cx, getY() + s + 1, 0);
            g.pose().scale(0.6f, 0.6f, 1);
            g.drawCenteredString(font, label, 0, 0, 0xFF9AA3B5);
            g.pose().popPose();
            if (isHovered()) {
                g.renderTooltip(font, Component.literal(label + " : " + v), mx, my);
            }
        }

        @Override
        public void onClick(double mx, double my) {
            long now = System.currentTimeMillis();
            if (now - lastClick < 300) set.accept(center);
            lastClick = now;
            dragAcc = 0;
        }

        @Override
        protected void onDrag(double mx, double my, double dx, double dy) {
            dragAcc += -dy * (max - min) / 120.0;
            int step = (int) dragAcc;
            if (step != 0) {
                dragAcc -= step;
                set.accept(Mth.clamp(get.getAsInt() + step, min, max));
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button == 1 && isMouseOver(mx, my)) {
                set.accept(center);
                return true;
            }
            return super.mouseClicked(mx, my, button);
        }

        @Override
        public boolean mouseScrolled(double mx, double my, double delta) {
            if (!isMouseOver(mx, my)) return false;
            set.accept(Mth.clamp(get.getAsInt() + (int) Math.signum(delta) * Math.max(1, (max - min) / 40), min, max));
            return true;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    /** Fader vertical (volume de voie, pitch) ou horizontal (crossfader). */
    public static class Fader extends AbstractWidget {
        private final boolean vertical;
        private final int min, max, center;
        private final IntSupplier get;
        private final IntConsumer set;
        private final String label;
        private final int accent;
        /** Pour le pitch : le haut = valeur minimale (comme sur une platine). */
        private final boolean inverted;
        private long lastClick;

        public Fader(int x, int y, int w, int h, boolean vertical, String label, int min, int max, int center,
                     boolean inverted, int accent, IntSupplier get, IntConsumer set) {
            super(x, y, w, h, Component.literal(label));
            this.vertical = vertical;
            this.min = min;
            this.max = max;
            this.center = center;
            this.inverted = inverted;
            this.get = get;
            this.set = set;
            this.label = label;
            this.accent = accent;
        }

        private float frac() {
            float f = (get.getAsInt() - min) / (float) (max - min);
            return inverted ? 1 - f : f;
        }

        private void setFrom(double mx, double my) {
            double f = vertical ? 1 - (my - getY() - 4) / (getHeight() - 8.0) : (mx - getX() - 4) / (getWidth() - 8.0);
            f = Mth.clamp(f, 0, 1);
            if (inverted) f = 1 - f;
            int v = min + (int) Math.round(f * (max - min));
            if (Math.abs(v - center) <= (max - min) / 50) v = center; // cran au centre
            set.accept(v);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            float f = frac();
            if (vertical) {
                int cx = x + w / 2;
                g.fill(cx - 1, y + 4, cx + 2, y + h - 4, 0xFF05070B);
                for (int i = 0; i <= 10; i++) {
                    int ty = y + 4 + (h - 8) * i / 10;
                    g.fill(x + 1, ty, x + 4, ty + 1, 0xFF3A4150);
                    g.fill(x + w - 4, ty, x + w - 1, ty + 1, 0xFF3A4150);
                }
                int cy = y + 4 + (int) ((1 - f) * (h - 8));
                g.fill(x + 2, cy - 4, x + w - 2, cy + 4, 0xFF1C1F26);
                g.fill(x + 2, cy - 4, x + w - 2, cy - 3, 0xFF8A93A6);
                g.fill(x + 3, cy - 1, x + w - 3, cy + 1, isHoveredOrFocused() ? 0xFFFFFFFF : accent);
            } else {
                int cy = y + h / 2;
                g.fill(x + 4, cy - 1, x + w - 4, cy + 2, 0xFF05070B);
                for (int i = 0; i <= 10; i++) {
                    int tx = x + 4 + (w - 8) * i / 10;
                    g.fill(tx, y + 1, tx + 1, y + 4, 0xFF3A4150);
                }
                int cx = x + 4 + (int) (f * (w - 8));
                g.fill(cx - 5, y + 2, cx + 5, y + h - 2, 0xFF1C1F26);
                g.fill(cx - 5, y + 2, cx + 5, y + 3, 0xFF8A93A6);
                g.fill(cx - 1, y + 3, cx + 1, y + h - 3, isHoveredOrFocused() ? 0xFFFFFFFF : accent);
            }
            if (isHovered()) {
                g.renderTooltip(Minecraft.getInstance().font, Component.literal(label + " : " + get.getAsInt()), mx, my);
            }
        }

        @Override
        public void onClick(double mx, double my) {
            long now = System.currentTimeMillis();
            if (now - lastClick < 300) {
                set.accept(center);
            } else {
                setFrom(mx, my);
            }
            lastClick = now;
        }

        @Override
        protected void onDrag(double mx, double my, double dx, double dy) {
            setFrom(mx, my);
        }

        @Override
        public boolean mouseScrolled(double mx, double my, double delta) {
            if (!isMouseOver(mx, my)) return false;
            set.accept(Mth.clamp(get.getAsInt() + (int) Math.signum(delta) * (inverted ? -1 : 1), min, max));
            return true;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    /** Pad lumineux (hot cue, sampler, effet). */
    public static class Pad extends AbstractWidget {
        private final java.util.function.Supplier<String> text;
        private final IntSupplier color;
        private final java.util.function.BooleanSupplier lit;
        private final Runnable action;
        private final Runnable rightAction;
        private long flashUntil;

        public Pad(int x, int y, int w, int h, java.util.function.Supplier<String> text, IntSupplier color,
                   java.util.function.BooleanSupplier lit, Runnable action, Runnable rightAction) {
            super(x, y, w, h, Component.empty());
            this.text = text;
            this.color = color;
            this.lit = lit;
            this.action = action;
            this.rightAction = rightAction;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int c = color.getAsInt();
            boolean on = lit.getAsBoolean() || System.currentTimeMillis() < flashUntil;
            g.fill(x, y, x + w, y + h, 0xFF0A0C10);
            int body = on ? c : (0xFF000000 | ((c >> 16 & 0xFF) / 4) << 16 | ((c >> 8 & 0xFF) / 4) << 8 | (c & 0xFF) / 4);
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, body);
            if (isHoveredOrFocused()) g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x88FFFFFF);
            var font = Minecraft.getInstance().font;
            String s = text.get();
            float sc = font.width(s) > w - 4 ? Math.max(0.5f, (w - 4) / (float) font.width(s)) : 1f;
            g.pose().pushPose();
            g.pose().translate(x + w / 2f, y + h / 2f - 4 * sc, 0);
            g.pose().scale(sc, sc, 1);
            g.drawCenteredString(font, s, 0, 0, on ? 0xFF000000 : 0xFFDDDDDD);
            g.pose().popPose();
        }

        @Override
        public void onClick(double mx, double my) {
            flashUntil = System.currentTimeMillis() + 180;
            action.run();
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button == 1 && rightAction != null && isMouseOver(mx, my)) {
                rightAction.run();
                return true;
            }
            return super.mouseClicked(mx, my, button);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    private DjWidgets() {}
}
