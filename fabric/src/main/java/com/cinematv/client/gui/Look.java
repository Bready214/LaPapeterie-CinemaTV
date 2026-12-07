package com.cinematv.client.gui;

import net.minecraft.client.gui.GuiGraphics;

/** Petits outils de dessin partagés par les interfaces : coins arrondis, reliefs, ombres douces, lueurs. */
public final class Look {
    private Look() {}

    public static int mix(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int r = 0;
        for (int s = 0; s <= 24; s += 8) {
            int ca = a >>> s & 0xFF, cb = b >>> s & 0xFF;
            r |= Math.round(ca + (cb - ca) * t) << s;
        }
        return r;
    }

    public static int alpha(int c, int a) {
        return (c & 0xFFFFFF) | (a << 24);
    }

    /** Rectangle à coins arrondis, plein. */
    public static void round(GuiGraphics g, int x0, int y0, int x1, int y1, int r, int c) {
        roundV(g, x0, y0, x1, y1, r, c, c);
    }

    /** Rectangle à coins arrondis, dégradé vertical. */
    public static void roundV(GuiGraphics g, int x0, int y0, int x1, int y1, int r, int top, int bottom) {
        int h = y1 - y0;
        r = Math.max(0, Math.min(r, Math.min(x1 - x0, h) / 2));
        for (int y = y0; y < y1; y++) {
            int dy = y < y0 + r ? y0 + r - y : y >= y1 - r ? y - (y1 - r - 1) : 0;
            int in = dy == 0 ? 0 : r - (int) Math.round(Math.sqrt(Math.max(0, r * r - (dy - 0.5) * (dy - 0.5))));
            g.fill(x0 + in, y, x1 - in, y + 1, mix(top, bottom, h <= 1 ? 0 : (y - y0) / (float) (h - 1)));
        }
    }

    /** Ombre douce autour d'un bloc. */
    public static void shadow(GuiGraphics g, int x0, int y0, int x1, int y1, int r, int size) {
        for (int i = size; i > 0; i--) round(g, x0 - i, y0 - i + size / 2, x1 + i, y1 + i + size / 2, r + i, alpha(0, 34 / size + 6));
    }

    /** Panneau en relief : ombre, bord clair en haut, dégradé, filet intérieur. */
    public static void panel(GuiGraphics g, int x0, int y0, int x1, int y1, int r, int base) {
        shadow(g, x0, y0, x1, y1, r, 3);
        round(g, x0, y0, x1, y1, r, mix(base, 0xFF000000, 0.55f));
        roundV(g, x0 + 1, y0 + 1, x1 - 1, y1 - 1, r - 1, mix(base, 0xFFFFFFFF, 0.10f), mix(base, 0xFF000000, 0.18f));
        g.fill(x0 + r, y0 + 1, x1 - r, y0 + 2, mix(base, 0xFFFFFFFF, 0.22f));
    }

    /** Creux (fente, écran encastré). */
    public static void inset(GuiGraphics g, int x0, int y0, int x1, int y1, int r, int base) {
        round(g, x0, y0, x1, y1, r, mix(base, 0xFF000000, 0.6f));
        roundV(g, x0 + 1, y0 + 1, x1 - 1, y1 - 1, r - 1, mix(base, 0xFF000000, 0.35f), base);
        g.fill(x0 + r, y1 - 1, x1 - r, y1, mix(base, 0xFFFFFFFF, 0.12f));
    }

    /** Lueur colorée (LED, pad allumé). */
    public static void glow(GuiGraphics g, int x0, int y0, int x1, int y1, int r, int c, int size) {
        for (int i = size; i > 0; i--) round(g, x0 - i, y0 - i, x1 + i, y1 + i, r + i, alpha(c, 70 / size));
    }

    /** Disque avec éclairage venant d'en haut à gauche (bouton métal). */
    public static void sphereDisc(GuiGraphics g, int cx, int cy, int r, int base) {
        for (int dy = -r; dy <= r; dy++) {
            int w = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            for (int dx = -w; dx <= w; dx += 1) {
                int x0 = dx;
                // regroupe par bandes de 2 px pour limiter le nombre de remplissages
                int x1 = Math.min(w, dx + 1);
                float l = 0.5f - (dx * 0.35f + dy * 0.6f) / (r * 2f);
                g.fill(cx + x0, cy + dy, cx + x1 + 1, cy + dy + 1, l > 0.5f ? mix(base, 0xFFFFFFFF, (l - 0.5f) * 0.9f) : mix(base, 0xFF000000, (0.5f - l) * 0.9f));
                dx = x1;
            }
        }
    }

    /** Fond de châssis brossé (lignes fines horizontales). */
    public static void brushed(GuiGraphics g, int x0, int y0, int x1, int y1, int top, int bottom) {
        g.fillGradient(x0, y0, x1, y1, top, bottom);
        for (int y = y0; y < y1; y += 2) {
            int n = (y * 73 ^ y * 151) & 7;
            g.fill(x0, y, x1, y + 1, alpha(n > 4 ? 0xFFFFFF : 0x000000, 6 + n));
        }
    }
}
