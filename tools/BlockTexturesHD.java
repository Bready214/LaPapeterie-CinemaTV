import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * La Papeterie - CinemaTV : textures de blocs dessin\u00e9es en 512x512 (niveau R\u00e9aliste),
 * puis r\u00e9duites par moyenne de zone pour les autres niveaux de La Papeterie - Qualit\u00e9 :
 * realistic/ultra 512, very_high 256, high 128, assets (moyenne) 64, low 32. Plus de 16x16.
 * Usage : java tools/BlockTexturesHD.java <racine du d\u00e9p\u00f4t>
 */
public class BlockTexturesHD {
    static final int N = 512;
    static final Map<String, Consumer<BufferedImage>> T = new LinkedHashMap<>();

    // ---------- bruit tuilable ----------
    static double hash(int x, int y, int s) {
        long h = x * 374761393L + y * 668265263L + s * 1442695040888963407L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        return ((h ^ (h >>> 16)) & 0xffffff) / (double) 0xffffff;
    }
    static double vnoise(double x, double y, int per, int s) {
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
        double fx = x - x0, fy = y - y0;
        fx = fx * fx * (3 - 2 * fx); fy = fy * fy * (3 - 2 * fy);
        int a = Math.floorMod(x0, per), b = Math.floorMod(x0 + 1, per), c = Math.floorMod(y0, per), d = Math.floorMod(y0 + 1, per);
        double v00 = hash(a, c, s), v10 = hash(b, c, s), v01 = hash(a, d, s), v11 = hash(b, d, s);
        return (v00 + (v10 - v00) * fx) * (1 - fy) + (v01 + (v11 - v01) * fx) * fy;
    }
    /** fbm tuilable sur 512 px ; f = nombre de cellules sur la largeur. */
    static double fbm(int px, int py, int f, int oct, int s) {
        double v = 0, amp = 0.5, tot = 0;
        for (int o = 0; o < oct; o++) {
            int cells = f << o;
            v += amp * vnoise(px * cells / (double) N, py * cells / (double) N, cells, s + o * 31);
            tot += amp; amp *= 0.5;
        }
        return v / tot;
    }
    static double fbmXY(int px, int py, int fx, int fy, int oct, int s) {
        double v = 0, amp = 0.5, tot = 0;
        for (int o = 0; o < oct; o++) {
            int cx = fx << o, cy = fy << o;
            double x = px * cx / (double) N, y = py * cy / (double) N;
            int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
            double ax = x - x0, ay = y - y0; ax = ax * ax * (3 - 2 * ax); ay = ay * ay * (3 - 2 * ay);
            int a = Math.floorMod(x0, cx), b = Math.floorMod(x0 + 1, cx), c = Math.floorMod(y0, cy), d = Math.floorMod(y0 + 1, cy);
            int ss = s + o * 31;
            double n = (hash(a, c, ss) + (hash(b, c, ss) - hash(a, c, ss)) * ax) * (1 - ay) + (hash(a, d, ss) + (hash(b, d, ss) - hash(a, d, ss)) * ax) * ay;
            v += amp * n; tot += amp; amp *= 0.5;
        }
        return v / tot;
    }

    // ---------- couleurs ----------
    static int cl(double v) { return (int) Math.max(0, Math.min(255, Math.round(v))); }
    static int rgb(double r, double g, double b) { return 0xff000000 | cl(r) << 16 | cl(g) << 8 | cl(b); }
    static int mul(int c, double k) { return rgb((c >> 16 & 255) * k, (c >> 8 & 255) * k, (c & 255) * k); }
    static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        return rgb((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t, (a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t, (a & 255) * (1 - t) + (b & 255) * t);
    }
    static Color C(int c) { return new Color((c >>> 24) == 0 ? c | 0xff000000 : c, true); }
    static Color C(int c, int alpha) { return new Color((c & 0xffffff) | (alpha << 24), true); }
    interface Px { int at(int x, int y); }
    static void fill(BufferedImage im, Px p) { for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) im.setRGB(x, y, p.at(x, y)); }
    static void shade(BufferedImage im, int x0, int y0, int w, int h, java.util.function.BiFunction<Integer, Integer, Double> k) {
        for (int y = Math.max(0, y0); y < Math.min(N, y0 + h); y++) for (int x = Math.max(0, x0); x < Math.min(N, x0 + w); x++)
            im.setRGB(x, y, mul(im.getRGB(x, y), k.apply(x, y)));
    }
    static Graphics2D g(BufferedImage im) {
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }

    // ---------- mat\u00e9riaux ----------
    static void noisy(BufferedImage im, int c, int f, double amp, int s) {
        fill(im, (x, y) -> mul(c, 1 + (fbm(x, y, f, 5, s) - 0.5) * amp + (hash(x, y, s + 9) - 0.5) * amp * 0.25));
    }
    static void brushed(BufferedImage im, int c, boolean horiz, double amp, int s) {
        fill(im, (x, y) -> {
            int a = horiz ? x : y, b = horiz ? y : x;
            double streak = fbmXY(horiz ? a : b, horiz ? b : a, horiz ? 2 : 128, horiz ? 128 : 2, 4, s);
            double fine = hash(horiz ? 0 : x, horiz ? y : 0, s + 3);
            double broad = fbm(x, y, 3, 3, s + 7);
            return mul(c, 1 + (streak - 0.5) * amp + (fine - 0.5) * amp * 0.5 + (broad - 0.5) * 0.12);
        });
    }
    static void leather(BufferedImage im, int c, int s) {
        fill(im, (x, y) -> {
            double pores = fbm(x, y, 48, 3, s);
            double crease = Math.abs(fbm(x, y, 6, 4, s + 5) - 0.5) * 2;
            double k = 0.9 + (pores - 0.5) * 0.35 - (crease < 0.06 ? (0.06 - crease) * 3 : 0) + (fbm(x, y, 2, 3, s + 9) - 0.5) * 0.18;
            if (hash(x, y, s + 1) > 0.995) k -= 0.12;
            return mul(c, k);
        });
    }
    static void velvet(BufferedImage im, int c, int s) {
        fill(im, (x, y) -> {
            double pile = fbmXY(x, y, 64, 24, 2, s);
            double crush = fbm(x, y, 4, 4, s + 2);
            double sheen = Math.pow(crush, 2.2);
            int base = mul(c, 0.72 + (pile - 0.5) * 0.12 + (hash(x, y, s + 4) - 0.5) * 0.07);
            return mix(base, mix(c, 0xffffffff, 0.25), sheen * 0.75);
        });
    }
    static void wood(BufferedImage im, int c, int s, double ringF, boolean vertical) {
        fill(im, (x, y) -> {
            int u = vertical ? x : y, v = vertical ? y : x;
            double warp = fbmXY(vertical ? u : v, vertical ? v : u, vertical ? 6 : 2, vertical ? 2 : 6, 4, s) * 6;
            double ring = (u / (double) N * ringF + warp) % 1.0;
            double r = Math.pow(Math.abs(Math.sin(ring * Math.PI)), 0.35);
            double fib = fbmXY(vertical ? u : v, vertical ? v : u, vertical ? 128 : 3, vertical ? 3 : 128, 2, s + 4);
            double k = 0.72 + r * 0.26 + (fib - 0.5) * 0.18;
            return mul(c, k);
        });
        Random R = new Random(s);
        for (int i = 0; i < 2; i++) {
            int kx = 60 + R.nextInt(N - 120), ky = 60 + R.nextInt(N - 120), rr = 10 + R.nextInt(10);
            shade(im, kx - rr * 4, ky - rr * 4, rr * 8, rr * 8, (x, y) -> {
                double dx = (vertical ? (x - kx) : (x - kx) / 2.6) , dy = (vertical ? (y - ky) / 2.6 : (y - ky));
                double d = Math.sqrt(dx * dx + dy * dy) / rr;
                if (d > 3) return 1.0;
                double ringK = 0.82 + 0.18 * Math.abs(Math.sin(d * 5));
                return d < 1 ? 0.55 + 0.25 * d : ringK + (1 - ringK) * (d - 1) / 2;
            });
        }
    }
    static void glassTube(BufferedImage im, int c, boolean vertical, double gloss) {
        fill(im, (x, y) -> {
            double u = (vertical ? x : y) / (double) (N - 1);
            double prof = Math.sin(u * Math.PI);
            double edge = Math.pow(1 - prof, 3);
            int base = mix(mul(c, 0.45 + prof * 0.65), mul(c, 0.25), edge * 0.6);
            double hl = Math.exp(-Math.pow((u - 0.28) / 0.045, 2)) * gloss + Math.exp(-Math.pow((u - 0.78) / 0.02, 2)) * gloss * 0.35;
            double n = (fbm(x, y, 3, 3, 77) - 0.5) * 0.06;
            return mix(mul(base, 1 + n), 0xffffffff, hl);
        });
    }

    // ---------- \u00e9l\u00e9ments dessin\u00e9s ----------
    static void bevel(Graphics2D g, double x, double y, double w, double h, double r, int base, double depth, boolean raised) {
        RoundRectangle2D s = new RoundRectangle2D.Double(x, y, w, h, r, r);
        g.setPaint(new GradientPaint((float) x, (float) y, C(mul(base, raised ? 1 + depth : 1 - depth)), (float) x, (float) (y + h), C(mul(base, raised ? 1 - depth : 1 + depth))));
        g.fill(s);
        double in = Math.max(2, Math.min(w, h) * 0.05);
        g.setColor(C(base));
        g.fill(new RoundRectangle2D.Double(x + in, y + in, w - in * 2, h - in * 2, Math.max(0, r - in), Math.max(0, r - in)));
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(C(0x000000, 120));
        g.draw(s);
    }
    static void screw(Graphics2D g, double cx, double cy, double r, double ang) {
        g.setColor(C(0x000000, 110));
        g.fill(new Ellipse2D.Double(cx - r - 1.5, cy - r - 0.5, r * 2 + 3, r * 2 + 3));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.35, cy - r * 0.4), (float) (r * 1.4), new float[]{0f, 0.6f, 1f},
                new Color[]{new Color(0xEEF1F4), new Color(0x9AA1A8), new Color(0x4B5056)}));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setStroke(new BasicStroke((float) (r * 0.28), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x2A2D31));
        double dx = Math.cos(ang) * r * 0.62, dy = Math.sin(ang) * r * 0.62;
        g.draw(new Line2D.Double(cx - dx, cy - dy, cx + dx, cy + dy));
        g.draw(new Line2D.Double(cx + dy, cy - dx, cx - dy, cy + dx));
    }
    static void corners(Graphics2D g, double m, double r) {
        screw(g, m, m, r, 0.3); screw(g, N - m, m, r, 1.1); screw(g, m, N - m, r, 0.7); screw(g, N - m, N - m, r, 1.9);
    }
    static void edgeAO(BufferedImage im, int w, double k) {
        shade(im, 0, 0, N, N, (x, y) -> {
            int d = Math.min(Math.min(x, y), Math.min(N - 1 - x, N - 1 - y));
            return d >= w ? 1.0 : 1 - k * Math.pow(1 - d / (double) w, 2);
        });
    }
    static void scratches(BufferedImage im, int n, int s, int alpha) {
        Graphics2D g = g(im); Random R = new Random(s);
        for (int i = 0; i < n; i++) {
            double x = R.nextDouble() * N, y = R.nextDouble() * N, a = R.nextDouble() * Math.PI, l = 8 + R.nextDouble() * 40;
            g.setStroke(new BasicStroke(0.6f + R.nextFloat() * 0.8f));
            g.setColor(new Color(255, 255, 255, alpha / 2 + R.nextInt(alpha)));
            g.draw(new Line2D.Double(x, y, x + Math.cos(a) * l, y + Math.sin(a) * l));
        }
        g.dispose();
    }
    static void dust(BufferedImage im, int n, int s, int c, int alpha) {
        Graphics2D g = g(im); Random R = new Random(s);
        for (int i = 0; i < n; i++) { double r = 0.6 + R.nextDouble() * 1.6; g.setColor(C(c, R.nextInt(alpha))); g.fill(new Ellipse2D.Double(R.nextDouble() * N, R.nextDouble() * N, r, r)); }
        g.dispose();
    }
    static void slots(Graphics2D g, double x, double y, double w, double h, int n, double gap, int dark) {
        double sh = (h - gap * (n - 1)) / n;
        for (int i = 0; i < n; i++) {
            double yy = y + i * (sh + gap);
            g.setColor(C(0xffffff, 28)); g.fill(new RoundRectangle2D.Double(x, yy + 1.5, w, sh, sh, sh));
            g.setPaint(new GradientPaint(0, (float) yy, C(mul(dark, 0.4)), 0, (float) (yy + sh), C(mul(dark, 1.3))));
            g.fill(new RoundRectangle2D.Double(x, yy, w, sh, sh, sh));
        }
    }
    static void holeGrid(BufferedImage im, int base, double pitch, double r, boolean stagger, int hole) {
        Graphics2D g = g(im);
        for (double yy = pitch / 2, row = 0; yy < N; yy += pitch * (stagger ? 0.866 : 1), row++)
            for (double xx = pitch / 2 + (stagger && row % 2 == 1 ? pitch / 2 : 0); xx < N + pitch; xx += pitch) {
                double cx = xx % N;
                g.setColor(C(0xffffff, 40)); g.fill(new Ellipse2D.Double(cx - r, yy - r + 1.2, r * 2, r * 2));
                g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, yy - r * 0.4), (float) (r * 1.3), new float[]{0, 1}, new Color[]{C(hole), C(mul(hole, 0.3))}));
                g.fill(new Ellipse2D.Double(cx - r, yy - r, r * 2, r * 2));
            }
        g.dispose();
    }
    static void text(Graphics2D g, String s, Font f, int c, double cx, double base) {
        g.setFont(f); FontMetrics m = g.getFontMetrics();
        g.setColor(C(c)); g.drawString(s, (float) (cx - m.stringWidth(s) / 2.0), (float) base);
    }
    static void glow(Graphics2D g, double cx, double cy, double r, int c, int alpha) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) r, new float[]{0, 0.35f, 1}, new Color[]{C(c, alpha), C(c, alpha / 3), C(c, 0)}));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }
    static void led(Graphics2D g, double cx, double cy, double r, int c) {
        glow(g, cx, cy, r * 2.6, c, 150);
        g.setColor(C(mul(c, 0.35))); g.fill(new Ellipse2D.Double(cx - r * 1.18, cy - r * 1.18, r * 2.36, r * 2.36));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.3, cy - r * 0.35), (float) (r * 1.3), new float[]{0, 0.3f, 1},
                new Color[]{Color.WHITE, C(mix(c, 0xffffffff, 0.5)), C(c)}));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }
    static void screen(BufferedImage im, double x, double y, double w, double h, int bezel) {
        Graphics2D g = g(im);
        bevel(g, x - 14, y - 14, w + 28, h + 28, 18, bezel, 0.18, true);
        g.setColor(new Color(0x05070A)); g.fill(new RoundRectangle2D.Double(x - 2, y - 2, w + 4, h + 4, 6, 6));
        g.dispose();
    }
    static void reflect(BufferedImage im, double x, double y, double w, double h, int alpha) {
        Graphics2D g = g(im); g.setClip(new Rectangle2D.Double(x, y, w, h));
        Path2D p = new Path2D.Double();
        p.moveTo(x, y + h * 0.55); p.lineTo(x + w * 0.45, y); p.lineTo(x + w * 0.7, y); p.lineTo(x, y + h * 0.95); p.closePath();
        g.setPaint(new GradientPaint((float) x, (float) y, C(0xffffff, alpha), (float) (x + w * 0.5), (float) (y + h * 0.5), C(0xffffff, 0)));
        g.fill(p); g.dispose();
    }

    static {
        // --- bouteilles & liquides ---
        T.put("bottle_blue", im -> bottle(im, 0x1D4FB8, 0.55));
        T.put("bottle_brown", im -> bottle(im, 0x6B3A12, 0.5));
        T.put("bottle_green", im -> bottle(im, 0x1F6B2A, 0.5));
        T.put("bottle_clear", im -> bottle(im, 0xC9DCE0, 0.65));
        T.put("liquid_amber", im -> liquid(im, 0xC07A18, 1));
        T.put("liquid_blue", im -> liquid(im, 0x1E7FD0, 2));
        T.put("champagne_glass", im -> {
            fill(im, (x, y) -> {
                double u = x / (double) N;
                int glass = mix(0xffB9C7CC, 0xffEEF4F6, Math.sin(u * Math.PI));
                if (y > N * 0.42) {
                    int liq = mix(0xffD9B44A, 0xffF3DE8A, Math.sin(u * Math.PI) * 0.8 + (fbm(x, y, 8, 3, 5) - 0.5) * 0.3);
                    if (y < N * 0.42 + 14) liq = mix(liq, 0xffFFF6D8, 1 - (y - N * 0.42) / 14.0);
                    return liq;
                }
                return glass;
            });
            Graphics2D g = g(im); Random R = new Random(4);
            for (int i = 0; i < 140; i++) {
                double x = 30 + R.nextDouble() * (N - 60), y = N * 0.45 + R.nextDouble() * N * 0.53, r = 1.5 + R.nextDouble() * 4;
                g.setColor(C(0xFFFBEA, 120 + R.nextInt(120))); g.draw(new Ellipse2D.Double(x, y, r, r));
                g.setColor(C(0xffffff, 200)); g.fill(new Ellipse2D.Double(x + r * 0.2, y + r * 0.15, r * 0.35, r * 0.35));
            }
            g.dispose(); reflect(im, 60, 0, 90, N, 90);
        });
        T.put("ice", im -> {
            fill(im, (x, y) -> {
                double n = fbm(x, y, 5, 5, 31), cr = Math.abs(fbm(x, y, 7, 4, 32) - 0.5);
                int c = mix(0xff9FC7DA, 0xffEAF6FB, n);
                if (cr < 0.025) c = mix(c, 0xffffffff, 0.8 - cr * 20);
                return mix(c, 0xff7FAFC8, Math.pow(fbm(x, y, 2, 3, 33), 3) * 0.6);
            });
            dust(im, 600, 5, 0xffffff, 200);
        });
        T.put("wine_end", im -> {
            wood(im, 0x7A5130, 12, 9, true);
            Graphics2D g = g(im);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(256, 256), 190, new float[]{0, 0.85f, 1}, new Color[]{C(0x000000, 0), C(0x000000, 0), C(0x000000, 150)}));
            g.fill(new Ellipse2D.Double(66, 66, 380, 380));
            g.setPaint(new RadialGradientPaint(new Point2D.Double(220, 210), 190, new float[]{0, 0.5f, 1}, new Color[]{new Color(0x4F9A4A), new Color(0x1E5A22), new Color(0x0A2A0E)}));
            g.fill(new Ellipse2D.Double(86, 86, 340, 340));
            g.setStroke(new BasicStroke(10)); g.setColor(C(0x041A06, 200)); g.draw(new Ellipse2D.Double(118, 118, 276, 276));
            g.setColor(new Color(0x050805)); g.fill(new Ellipse2D.Double(186, 186, 140, 140));
            g.setPaint(new RadialGradientPaint(new Point2D.Double(256, 256), 70, new float[]{0, 1}, new Color[]{new Color(0x6E1622), new Color(0x2A060B)}));
            g.fill(new Ellipse2D.Double(196, 196, 120, 120));
            g.setColor(C(0xffffff, 120)); g.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, 0));
            g.draw(new Arc2D.Double(120, 120, 272, 272, 110, 55, Arc2D.OPEN));
            g.dispose();
        });
        T.put("label_vodka", im -> label(im, 0xF4F1EA, 0x1E3F94, "VODKA", "PREMIUM", "DISTILL\u00c9E 5 FOIS", 21));
        T.put("label_whisky", im -> label(im, 0xE9D7A9, 0x6A2A10, "WHISKY", "PREMIUM", "VIEILLI 12 ANS", 22));

        // --- m\u00e9taux ---
        T.put("chrome", im -> chrome(im, 0));
        T.put("mirror", im -> chrome(im, 1));
        T.put("device_metal", im -> { brushed(im, 0x6A6E73, true, 0.22, 41); scratches(im, 60, 41, 18); });
        T.put("fixture_metal", im -> { brushed(im, 0x8A8F95, true, 0.2, 42); scratches(im, 50, 42, 22); edgeAO(im, 10, 0.3); });
        T.put("truss_alu", im -> {
            brushed(im, 0xC4C9CE, false, 0.16, 43);
            shade(im, 0, 0, N, N, (x, y) -> {
                double u = (x % 128) / 127.0;
                return 0.7 + 0.45 * Math.sin(u * Math.PI) + Math.exp(-Math.pow((u - 0.33) / 0.05, 2)) * 0.25;
            });
            Graphics2D g = g(im);
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                g.setColor(C(0x000000, 60)); g.fill(new RoundRectangle2D.Double(i * 128 + 54, j * 128 + 30, 20, 6, 6, 6));
            }
            g.dispose(); dust(im, 300, 43, 0x555555, 60);
        });
        T.put("cannon_band", im -> {
            brushed(im, 0x9CA2A8, true, 0.2, 44);
            Graphics2D g = g(im);
            for (int b : new int[]{20, 430}) {
                g.setPaint(new GradientPaint(0, b, new Color(0x1E2023), 0, b + 62, new Color(0x34383C)));
                g.fillRect(0, b, N, 62);
                g.setColor(C(0xffffff, 50)); g.fillRect(0, b, N, 3);
                for (int x = 32; x < N; x += 64) screw(g, x, b + 31, 9, x * 0.1);
            }
            g.dispose(); scratches(im, 40, 44, 20);
        });
        T.put("duct", im -> {
            fill(im, (x, y) -> {
                double ph = ((x + y) % 64) / 64.0;
                double rib = 0.62 + 0.5 * Math.pow(Math.sin(ph * Math.PI), 0.6);
                double hl = Math.exp(-Math.pow((ph - 0.35) / 0.07, 2)) * 0.5;
                return mix(mul(0xffA9AEB3, rib + (fbm(x, y, 4, 3, 45) - 0.5) * 0.15), 0xffffffff, hl);
            });
            dust(im, 500, 45, 0x40372E, 80);
        });
        T.put("gold_foil", im -> {
            fill(im, (x, y) -> {
                double cr = fbm(x, y, 10, 5, 46), ed = Math.abs(fbm(x, y, 14, 3, 47) - 0.5);
                int c = mix(0xff7A5410, 0xffFFE27A, Math.pow(cr, 1.3) * 1.3);
                if (ed < 0.03) c = mix(c, 0xff4A300A, 0.6);
                if (ed > 0.03 && ed < 0.045) c = mix(c, 0xffFFF6C8, 0.5);
                return c;
            });
            dust(im, 500, 46, 0xFFFBE0, 230);
        });
        T.put("metal_grille", im -> grille(im, 0x2B2E32, 0x777C82, true));
        T.put("mic_grille", im -> grille(im, 0x1C1D1F, 0xA9AEB5, false));

        // --- coques / carrosseries ---
        // Matières unies : ces textures couvrent des faces de toutes tailles (UV auto), donc aucun motif centré
        T.put("device_body", im -> { mat(im, 0x2A2C30, 47); scratches(im, 30, 47, 12); });
        T.put("fixture_body", im -> {
            mat(im, 0x232528, 48); scratches(im, 30, 48, 12);
        });
        T.put("fx_body", im -> {
            mat(im, 0x262729, 49);
            Graphics2D g = g(im);
            Shape band = new Rectangle2D.Double(0, 438, N, 56);
            g.setClip(band);
            for (int x = -80; x < N + 80; x += 48) {
                Path2D p = new Path2D.Double(); p.moveTo(x, 494); p.lineTo(x + 24, 494); p.lineTo(x + 80, 438); p.lineTo(x + 56, 438); p.closePath();
                g.setColor(new Color(0xF2B705)); g.fill(new Rectangle2D.Double(x, 438, 48, 56));
                g.setColor(new Color(0x151515)); g.fill(p);
            }
            g.setClip(null); g.setColor(C(0x000000, 150)); g.drawRect(0, 438, N, 56);
            g.dispose(); scratches(im, 30, 49, 14);
        });
        T.put("smoke_body", im -> {
            // faces 12x6 avec uv [0,4,16,12] : on dessine dans la bande y 128..384
            mat(im, 0x3A3C40, 50);
            Graphics2D g = g(im);
            bevel(g, 20, 146, 472, 220, 22, 0x2B2D30, 0.15, false);
            slots(g, 44, 166, 300, 180, 6, 10, 0x060606);
            bevel(g, 372, 168, 96, 64, 10, 0x1A1B1D, 0.2, false);
            g.setColor(new Color(0x0E3B22)); g.fill(new Rectangle2D.Double(380, 176, 80, 48));
            text(g, "DMX", new Font("Monospaced", Font.BOLD, 22), 0x40FF7A, 420, 208);
            led(g, 392, 300, 7, 0x40FF7A); led(g, 420, 300, 7, 0xFF3B30);
            screw(g, 34, 160, 6, 0.4); screw(g, 478, 160, 6, 1.2); screw(g, 34, 352, 6, 0.9); screw(g, 478, 352, 6, 1.7);
            g.dispose();
        });
        T.put("cabinet", im -> { mat(im, 0x202124, 51); scratches(im, 30, 51, 12); dust(im, 200, 51, 0x777777, 40); });
        T.put("counter_front", im -> {
            leather(im, 0x1A1A1C, 52);
            Graphics2D g = g(im);
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                double cx = 64 + i * 128, cy = 64 + j * 128;
                g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), 64, new float[]{0, 1}, new Color[]{C(0xffffff, 30), C(0x000000, 60)}));
                g.fill(new Rectangle2D.Double(cx - 64, cy - 64, 128, 128));
                g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - 1.5, cy - 1.5), 6, new float[]{0, 1}, new Color[]{new Color(0xF6E7A9), new Color(0x8C6A1E)}));
                g.fill(new Ellipse2D.Double(cx - 5, cy - 5, 10, 10));
            }
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{7, 5}, 0));
            g.setColor(C(0x3C3C40, 200));
            for (int k = 0; k <= 4; k++) { g.drawLine(k * 128, 0, k * 128, N); g.drawLine(0, k * 128, N, k * 128); }
            g.dispose();
        });
        T.put("felt_black", im -> fill(im, (x, y) -> mul(0xff1B1C1E, 0.9 + (fbm(x, y, 64, 2, 53) - 0.5) * 0.3 + (hash(x, y, 54) - 0.5) * 0.2 + (fbm(x, y, 3, 3, 55) - 0.5) * 0.15)));
        T.put("leather_black", im -> leather(im, 0x26262A, 56));
        T.put("leather_red", im -> leather(im, 0xA0161D, 57));
        T.put("velvet_red", im -> velvet(im, 0xB0141E, 58));
        T.put("velvet_purple", im -> velvet(im, 0x6A1F9A, 59));
        T.put("porcelain", im -> {
            fill(im, (x, y) -> mix(0xffF2F3F1, 0xffFFFFFF, fbm(x, y, 2, 3, 60)));
            Graphics2D g = g(im);
            g.setPaint(new GradientPaint(0, 0, C(0xffffff, 0), 512, 512, C(0xBFC6CC, 90))); g.fillRect(0, 0, N, N);
            g.setPaint(new GradientPaint(80, 0, C(0xffffff, 200), 200, 0, C(0xffffff, 0))); g.fill(new Rectangle2D.Double(80, 0, 120, N));
            g.dispose();
        });
        T.put("polished_concrete", im -> concrete(im, 0));
        // variantes Réaliste (Qualite les mélange sur les grandes surfaces de béton) : même dessin, autre tirage
        for (int v = 1; v <= 7; v++) { int vv = v; T.put("polished_concrete__rv" + v, im -> concrete(im, vv * 101)); }
        T.put("wood_dark", im -> wood(im, 0x4A2E1C, 64, 7, false));
    }

    static void concrete(BufferedImage im, int k) {
        {
            fill(im, (x, y) -> {
                double n = fbm(x, y, 4, 6, 61 + k), sp = hash(x, y, 62 + k);
                int c = mix(0xff8F9193, 0xffC5C7C8, n);
                if (sp > 0.992) c = mix(c, 0xff4D4F52, 0.7);
                else if (sp < 0.006) c = mix(c, 0xffEDEDED, 0.6);
                return c;
            });
            Graphics2D g = g(im); Random R = new Random(63 + k);
            for (int i = 0; i < 40; i++) {
                double x = R.nextDouble() * N, y = R.nextDouble() * N, r = 2 + R.nextDouble() * 5;
                g.setColor(C(mix(0xff6C6A66, 0xffA49C8E, R.nextDouble()), 200)); g.fill(new Ellipse2D.Double(x, y, r * 1.4, r));
            }
            g.setPaint(new GradientPaint(0, 0, C(0xffffff, 40), 300, 300, C(0xffffff, 0))); g.fillRect(0, 0, N, N);
            g.dispose();
        }
    }

    static {
        T.put("wood_slat_dark", im -> slats(im, 0x4A2E1A, 65));
        T.put("wood_slat_light", im -> slats(im, 0xB98950, 66));
        T.put("speaker_side", im -> { wood(im, 0x2E2620, 67, 6, false); fill2(im, (x, y, c) -> mix(c, 0xff141414, 0.45)); scratches(im, 30, 67, 12); });

        // --- \u00e9crans & \u00e9lectronique ---
        T.put("display", im -> {
            panel(im, 0x1C1D20, 70);
            screen(im, 48, 64, 416, 300, 0x2A2C30);
            Graphics2D g = g(im);
            g.setPaint(new GradientPaint(0, 64, new Color(0x0B2E7A), 0, 364, new Color(0x06153D))); g.fill(new Rectangle2D.Double(48, 64, 416, 300));
            g.setColor(new Color(0x2F7BFF)); g.fill(new RoundRectangle2D.Double(72, 88, 180, 34, 10, 10));
            text(g, "CINEMA", new Font("SansSerif", Font.BOLD, 24), 0xFFFFFF, 162, 114);
            int[] w = {300, 250, 330, 200};
            for (int i = 0; i < 4; i++) { g.setColor(C(0x8FB6FF, 200 - i * 30)); g.fill(new RoundRectangle2D.Double(72, 150 + i * 44, w[i], 14, 8, 8)); }
            g.setColor(new Color(0x20D070)); g.fill(new Ellipse2D.Double(420, 330, 16, 16));
            for (int i = 0; i < 5; i++) bevel(g, 70 + i * 76, 400, 60, 60, 14, 0x34363A, 0.2, true);
            led(g, 440, 430, 7, 0x40FF7A);
            g.dispose(); reflect(im, 48, 64, 416, 300, 45);
        });
        T.put("monitor_screen", im -> {
            fill(im, (x, y) -> mix(0xff0A1018, 0xff111A26, y / (double) N));
            Graphics2D g = g(im);
            g.setColor(new Color(0x162231)); g.fillRect(0, 0, N, 36);
            led(g, 22, 18, 6, 0xFF5F57); led(g, 46, 18, 6, 0xFEBC2E); led(g, 70, 18, 6, 0x28C840);
            Random R = new Random(71);
            int[] cols = {0x4EC9B0, 0xDCDCAA, 0x9CDCFE, 0xC586C0, 0xCE9178, 0x6A9955};
            for (int l = 0; l < 22; l++) {
                double y = 56 + l * 20, x = 46 + (l % 5 == 0 ? 0 : (R.nextInt(3) + 1) * 22);
                g.setColor(C(0x5A6A7E)); g.setFont(new Font("Monospaced", Font.PLAIN, 12)); g.drawString(String.valueOf(l + 1), 8, (float) y + 10);
                int parts = 1 + R.nextInt(4);
                for (int p = 0; p < parts && x < 480; p++) {
                    double w = 20 + R.nextInt(90);
                    g.setColor(C(cols[R.nextInt(cols.length)])); g.fill(new RoundRectangle2D.Double(x, y, Math.min(w, 490 - x), 10, 4, 4));
                    x += w + 10;
                }
            }
            g.setColor(C(0xffffff, 180)); g.fillRect(150, 56 + 13 * 20, 3, 12);
            g.dispose(); scan(im, 0.05);
        });
        T.put("pc_screen", im -> {
            fill(im, (x, y) -> {
                double n = fbm(x, y, 3, 4, 72);
                int a = mix(0xff2A1460, 0xff7A2C8E, y / (double) N + (n - 0.5) * 0.6);
                return mix(a, 0xffF07AB0, Math.pow(Math.max(0, n - 0.45) * 1.8, 2));
            });
            Graphics2D g = g(im);
            int[] c = {0xF59E0B, 0x0EA5E9, 0x22C55E, 0xA855F7, 0xEF4444, 0xF8FAFC, 0x14B8A6, 0xF97316};
            for (int i = 0; i < 8; i++) {
                double x = 40 + (i % 4) * 118, y = 40 + (i / 4) * 130;
                g.setColor(C(0x000000, 70)); g.fill(new RoundRectangle2D.Double(x + 3, y + 6, 82, 82, 24, 24));
                g.setPaint(new GradientPaint((float) x, (float) y, C(mix(c[i] | 0xff000000, 0xffffffff, 0.25)), (float) x, (float) y + 82, C(c[i])));
                g.fill(new RoundRectangle2D.Double(x, y, 82, 82, 24, 24));
                g.setColor(C(0xffffff, 230)); g.fill(new RoundRectangle2D.Double(x + 26, y + 26, 30, 30, 8, 8));
            }
            g.setColor(C(0xffffff, 45)); g.fill(new RoundRectangle2D.Double(60, 452, 392, 46, 22, 22));
            for (int i = 0; i < 6; i++) { g.setColor(C(c[i], 230)); g.fill(new RoundRectangle2D.Double(80 + i * 60, 460, 30, 30, 9, 9)); }
            g.dispose();
        });
        T.put("keyboard", im -> {
            // face 10x3.5 avec uv [0,4.8,16,11.2] : touches dans la bande y 154..358
            mat(im, 0x1E1F22, 73);
            Graphics2D g = g(im);
            bevel(g, 4, 156, 504, 200, 12, 0x17181A, 0.2, false);
            double kw = 26, gap = 4, kh = 32;
            for (int r = 0; r < 5; r++) {
                double x = 14 + (r % 3) * 7, y = 166 + r * 37;
                int n = r == 4 ? 3 : 17;
                for (int k = 0; k < n; k++) {
                    double w = r == 4 ? (k == 1 ? 300 : 70) : (k == n - 1 ? 40 : kw);
                    if (x + w > N - 12) break;
                    keycap(g, x, y, w, kh);
                    x += w + gap;
                }
            }
            led(g, 492, 172, 3, 0x40FF7A);
            g.dispose();
        });
        T.put("dj_top", im -> {
            // dessus de table 3x10 avec uv [5.6,0,10.4,16] : colonne x 179..333 (154 x 512 px, rapport 3:10)
            brushed(im, 0x2A2C30, true, 0.18, 74);
            Graphics2D g = g(im);
            double x0 = 179, w = 154, cx = x0 + w / 2;
            bevel(g, x0 + 4, 4, w - 8, N - 8, 12, 0x222427, 0.2, true);
            // gains / égaliseurs : 2 voies x 4 boutons
            for (int j = 0; j < 4; j++) { knob(g, x0 + 42, 40 + j * 46, 15, j * 0.8); knob(g, x0 + w - 42, 40 + j * 46, 15, 2 + j * 0.7); }
            // vu-mètres au centre
            int[] vu = {0xEF4444, 0xF97316, 0xEAB308, 0x84CC16, 0x22C55E, 0x22C55E, 0x22C55E, 0x22C55E};
            for (int i = 0; i < 8; i++) { led(g, cx - 7, 30 + i * 22, 4, i < 3 ? mul(vu[i] | 0xff000000, 0.35) : vu[i]); led(g, cx + 7, 30 + i * 22, 4, i < 2 ? mul(vu[i] | 0xff000000, 0.35) : vu[i]); }
            // faders de voie
            for (int k = 0; k < 2; k++) {
                double fx = k == 0 ? x0 + 42 : x0 + w - 42;
                g.setColor(new Color(0x08090A)); g.fill(new RoundRectangle2D.Double(fx - 3, 230, 6, 150, 4, 4));
                for (int t = 0; t < 7; t++) { g.setColor(C(0xffffff, 90)); g.fillRect((int) fx - 15, 234 + t * 23, 6, 2); }
                double fy = k == 0 ? 270 : 300;
                g.setPaint(new GradientPaint(0, (float) fy, new Color(0xE2E5E8), 0, (float) fy + 24, new Color(0x6A6F75)));
                g.fill(new RoundRectangle2D.Double(fx - 12, fy, 24, 24, 5, 5));
                g.setColor(Color.BLACK); g.fillRect((int) fx - 10, (int) fy + 11, 20, 2);
            }
            knob(g, cx, 300, 18, 1.4);
            // boutons cue
            bevel(g, x0 + 28, 396, 28, 22, 6, 0x1F7A3A, 0.25, true); glow(g, x0 + 42, 407, 18, 0x40FF7A, 90);
            bevel(g, x0 + w - 56, 396, 28, 22, 6, 0x3A3C40, 0.25, true);
            // crossfader
            g.setColor(new Color(0x08090A)); g.fill(new RoundRectangle2D.Double(x0 + 22, 450, w - 44, 8, 4, 4));
            g.setPaint(new GradientPaint((float) cx - 14, 0, new Color(0xE2E5E8), (float) cx + 14, 0, new Color(0x7A7F85)));
            g.fill(new RoundRectangle2D.Double(cx - 14, 438, 28, 32, 6, 6));
            g.setColor(Color.BLACK); g.fillRect((int) cx - 1, 440, 2, 28);
            screw(g, x0 + 14, 14, 4, 0.3); screw(g, x0 + w - 14, 14, 4, 1.1); screw(g, x0 + 14, N - 14, 4, 0.7); screw(g, x0 + w - 14, N - 14, 4, 1.9);
            g.dispose();
        });
        T.put("scanner_off", im -> scanner(im, false));
        T.put("scanner_on", im -> scanner(im, true));
        T.put("ticket_body", im -> paint(im, 0xB3121B, 75));
        T.put("ticket_front", im -> {
            paint(im, 0xB3121B, 76);
            screen(im, 120, 70, 272, 140, 0x2A2C30);
            Graphics2D g = g(im);
            g.setPaint(new GradientPaint(0, 70, new Color(0x0B3EA8), 0, 210, new Color(0x062460))); g.fill(new Rectangle2D.Double(120, 70, 272, 140));
            text(g, "TICKET", new Font("SansSerif", Font.BOLD, 44), 0xFFFFFF, 256, 132);
            text(g, "1 ENTR\u00c9E", new Font("SansSerif", Font.PLAIN, 22), 0x9CC2FF, 256, 176);
            g.setColor(new Color(0x0A0A0B)); g.fill(new RoundRectangle2D.Double(132, 290, 248, 18, 9, 9));
            g.setColor(C(0xffffff, 50)); g.fill(new RoundRectangle2D.Double(132, 304, 248, 4, 4, 4));
            g.setColor(new Color(0xF1EEDD)); g.fill(new Rectangle2D.Double(196, 300, 120, 30));
            g.setColor(new Color(0xB3121B)); g.setFont(new Font("SansSerif", Font.BOLD, 13)); g.drawString("ADMIT ONE", 220, 320);
            bevel(g, 340, 392, 56, 56, 10, 0xC8A23A, 0.3, true);
            g.setColor(new Color(0x2A1E05)); g.fill(new RoundRectangle2D.Double(356, 402, 24, 36, 6, 6));
            g.setColor(new Color(0x181818)); g.fill(new RoundRectangle2D.Double(116, 400, 160, 36, 8, 8));
            text(g, "PAYER ICI", new Font("SansSerif", Font.BOLD, 16), 0xF2F2F2, 196, 424);
            corners(g, 16, 6); g.dispose(); reflect(im, 120, 70, 272, 140, 50);
        });

        // --- lumi\u00e8res & effets ---
        T.put("derby_dome", im -> {
            fill(im, (x, y) -> mul(0xff0B0B0D, 0.9 + (fbm(x, y, 8, 3, 80) - 0.5) * 0.3));
            Graphics2D g = g(im); int[] cs = {0xFF2D2D, 0x2DFF6A, 0x2D6BFF, 0xFFE02D, 0xFF2DE0, 0xFFFFFF};
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                double cx = 64 + i * 128, cy = 64 + j * 128;
                g.setColor(new Color(0x26282B)); g.fill(new Ellipse2D.Double(cx - 50, cy - 50, 100, 100));
                g.setColor(new Color(0x050505)); g.fill(new Ellipse2D.Double(cx - 42, cy - 42, 84, 84));
                lensFacets(g, cx, cy, 38, cs[(i * 3 + j * 2) % cs.length]);
            }
            g.dispose();
        });
        T.put("fixture_lens", im -> {
            fill(im, (x, y) -> mul(0xff17181A, 0.9 + (fbm(x, y, 6, 3, 81) - 0.5) * 0.3));
            Graphics2D g = g(im);
            g.setPaint(new GradientPaint(0, 20, new Color(0x9EA3A8), 0, 492, new Color(0x3C3F43))); g.fill(new Ellipse2D.Double(20, 20, 472, 472));
            g.setColor(new Color(0x101113)); g.fill(new Ellipse2D.Double(40, 40, 432, 432));
            g.setPaint(new RadialGradientPaint(new Point2D.Double(210, 200), 260, new float[]{0, 0.6f, 1}, new Color[]{new Color(0x5D7BB0), new Color(0x1D2D55), new Color(0x080C18)}));
            g.fill(new Ellipse2D.Double(58, 58, 396, 396));
            for (double yy = 82; yy < 440; yy += 26 * 0.866) for (double xx = 82 + ((int) (yy / 22) % 2) * 13; xx < 440; xx += 26) {
                double d = Math.hypot(xx - 256, yy - 256); if (d > 180) continue;
                g.setColor(C(0xBFD6FF, (int) (110 - d * 0.4))); g.draw(new Ellipse2D.Double(xx - 9, yy - 9, 18, 18));
                g.setColor(C(0xffffff, (int) (70 - d * 0.3))); g.fill(new Ellipse2D.Double(xx - 4, yy - 6, 5, 5));
            }
            glow(g, 180, 170, 60, 0xffffff, 200);
            g.dispose();
        });
        T.put("lens", im -> {
            fill(im, (x, y) -> mul(0xff121315, 0.9 + (fbm(x, y, 8, 3, 82) - 0.5) * 0.25));
            Graphics2D g = g(im);
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                double cx = 64 + i * 128, cy = 64 + j * 128;
                g.setPaint(new GradientPaint(0, (float) cy - 44, new Color(0x8F949A), 0, (float) cy + 44, new Color(0x2F3236)));
                g.fill(new Ellipse2D.Double(cx - 44, cy - 44, 88, 88));
                g.setColor(new Color(0x08090A)); g.fill(new Ellipse2D.Double(cx - 36, cy - 36, 72, 72));
                led(g, cx, cy, 28, 0xF4F7FF);
                g.setColor(C(0xffffff, 220)); g.fill(new Ellipse2D.Double(cx - 18, cy - 20, 12, 9));
            }
            g.dispose();
        });
        T.put("uv_led", im -> {
            fill(im, (x, y) -> mul(0xff0C0B10, 0.9 + (fbm(x, y, 8, 3, 83) - 0.5) * 0.25));
            Graphics2D g = g(im);
            for (int i = 0; i < 6; i++) for (int j = 0; j < 6; j++) {
                double cx = 43 + i * 85, cy = 43 + j * 85;
                g.setColor(new Color(0x232128)); g.fill(new Ellipse2D.Double(cx - 30, cy - 30, 60, 60));
                led(g, cx, cy, 20, 0x9B3BFF);
            }
            g.dispose();
        });
        T.put("led_floor", im -> {
            // une seule dalle : cadre alu (le rendu lumineux couvre l'intérieur à 0.06 du bord) + diffuseur dépoli et matrice de LED
            fill(im, (x, y) -> mul(0xffB8BDC2, 0.9 + (fbmXY(x, y, 256, 2, 2, 84) - 0.5) * 0.25));
            Graphics2D g = g(im);
            int f = 30;
            g.setColor(C(0x000000, 160)); g.fillRect(f - 2, f - 2, N - 2 * f + 4, N - 2 * f + 4);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(N / 2.0, N / 2.0), N * 0.6f, new float[]{0, 1}, new Color[]{new Color(0x2B2D33), new Color(0x17181C)}));
            g.fillRect(f, f, N - 2 * f, N - 2 * f);
            for (int i = 0; i < 8; i++) for (int j = 0; j < 8; j++) {
                double cx = f + (i + 0.5) * (N - 2 * f) / 8.0, cy = f + (j + 0.5) * (N - 2 * f) / 8.0;
                glow(g, cx, cy, 22, 0x8A8FA0, 40);
                g.setColor(new Color(0x3A3D44)); g.fill(new Ellipse2D.Double(cx - 6, cy - 6, 12, 12));
                g.setColor(C(0xffffff, 70)); g.fill(new Ellipse2D.Double(cx - 3, cy - 4, 4, 3));
            }
            g.setPaint(new GradientPaint(0, 0, C(0xffffff, 34), N, N, C(0xffffff, 0))); g.fillRect(f, f, N - 2 * f, N - 2 * f);
            g.setColor(C(0xffffff, 90)); g.drawLine(f, f, N - f, f); g.drawLine(f, f, f, N - f);
            for (int[] c : new int[][]{{15, 15}, {N - 15, 15}, {15, N - 15}, {N - 15, N - 15}}) screw(g, c[0], c[1], 6, c[0] * 0.01);
            g.dispose(); scratches(im, 30, 84, 14);
        });
        T.put("neon_tube", im -> {
            fill(im, (x, y) -> {
                double u = x / (double) (N - 1), p = Math.sin(u * Math.PI);
                int c = mix(0xffFF2FA8, 0xffFFE3F4, Math.pow(p, 3));
                return mix(mul(0xffB0157A, 0.8), c, Math.pow(p, 0.6));
            });
            Graphics2D g = g(im); g.setColor(C(0xffffff, 120)); g.fill(new Rectangle2D.Double(178, 0, 18, N)); g.dispose();
        });
        T.put("strobe_face", im -> {
            panel(im, 0x101113, 85);
            Graphics2D g = g(im);
            for (int i = 0; i < 4; i++) {
                double y = 34 + i * 116;
                g.setColor(new Color(0x2A2C2F)); g.fill(new RoundRectangle2D.Double(16, y - 6, 480, 96, 40, 40));
                g.setPaint(new GradientPaint(0, (float) y, new Color(0xFFFFFF), 0, (float) y + 84, new Color(0xC9D3DE)));
                g.fill(new RoundRectangle2D.Double(26, y, 460, 84, 40, 40));
                g.setColor(C(0x7FA0C0, 120)); g.setStroke(new BasicStroke(3));
                g.draw(new Line2D.Double(60, y + 42, 452, y + 42));
                g.setColor(C(0xffffff, 255)); g.fill(new RoundRectangle2D.Double(50, y + 12, 410, 14, 14, 14));
                for (int k = 0; k < 18; k++) { g.setColor(C(0x9FB6CC, 80)); g.drawLine(40 + k * 25, (int) y + 4, 40 + k * 25, (int) y + 80); }
            }
            g.dispose();
        });
        T.put("strobe_tube", im -> glassTube(im, 0xE8F0FA, false, 0.9));
        T.put("fixture_vent", im -> {
            panel(im, 0x202225, 86);
            Graphics2D g = g(im); slots(g, 48, 40, 416, 432, 10, 12, 0x050505); corners(g, 16, 6); g.dispose();
        });
        T.put("vent", im -> {
            brushed(im, 0x1D1F22, true, 0.15, 87);
            Graphics2D g = g(im); slots(g, 36, 36, 440, 440, 11, 10, 0x040404); g.dispose(); dust(im, 300, 87, 0x6A635A, 70);
        });
        T.put("fx_nozzle", im -> {
            panel(im, 0x1E1F21, 88);
            Graphics2D g = g(im);
            Path2D oct = new Path2D.Double();
            for (int i = 0; i < 8; i++) { double a = Math.PI / 8 + i * Math.PI / 4; double px = 256 + Math.cos(a) * 220, py = 256 + Math.sin(a) * 220; if (i == 0) oct.moveTo(px, py); else oct.lineTo(px, py); }
            oct.closePath();
            g.setPaint(new GradientPaint(0, 36, new Color(0xD5DADF), 0, 476, new Color(0x5D6268))); g.fill(oct);
            g.setColor(C(0x000000, 140)); g.setStroke(new BasicStroke(3)); g.draw(oct);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(256, 256), 130, new float[]{0, 0.8f, 1}, new Color[]{new Color(0x0B0B0C), new Color(0x1A1B1D), new Color(0x4A4D52)}));
            g.fill(new Ellipse2D.Double(126, 126, 260, 260));
            g.setPaint(new RadialGradientPaint(new Point2D.Double(244, 244), 52, new float[]{0, 0.6f, 1}, new Color[]{new Color(0xFFD08A), new Color(0xF2700F), new Color(0x8A2E04)}));
            g.fill(new Ellipse2D.Double(206, 206, 100, 100));
            glow(g, 256, 256, 90, 0xFF8A2A, 70);
            for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; screw(g, 256 + Math.cos(a) * 180, 256 + Math.sin(a) * 180, 8, a); }
            g.dispose();
        });
        T.put("mic_body", im -> { brushed(im, 0x1B1C1E, false, 0.2, 89); shade(im, 0, 0, N, N, (x, y) -> 0.75 + 0.45 * Math.sin(x / (double) N * Math.PI) + Math.exp(-Math.pow((x / (double) N - 0.3) / 0.05, 2)) * 0.5); });
        T.put("speaker_front", im -> {
            fill(im, (x, y) -> mul(0xff17181A, 0.88 + (fbm(x, y, 96, 2, 90) - 0.5) * 0.35));
            Graphics2D g = g(im);
            cone(g, 256, 320, 170);
            g.setPaint(new GradientPaint(0, 40, new Color(0x9AA0A6), 0, 150, new Color(0x3C4045))); g.fill(new Ellipse2D.Double(196, 40, 120, 120));
            g.setPaint(new RadialGradientPaint(new Point2D.Double(246, 90), 50, new float[]{0, 1}, new Color[]{new Color(0x505459), new Color(0x0B0C0D)}));
            g.fill(new Ellipse2D.Double(212, 56, 88, 88));
            g.setColor(C(0xffffff, 90)); g.fill(new Ellipse2D.Double(236, 76, 14, 10));
            led(g, 470, 480, 6, 0x3BA0FF);
            corners(g, 18, 7); g.dispose();
        });
        T.put("mirror_glass", im -> {
            fill(im, (x, y) -> mix(0xff15181C, 0xff2D333A, fbm(x, y, 2, 3, 91) * 0.8 + (x + y) / 2048.0));
            Graphics2D g = g(im);
            g.setPaint(new GradientPaint(100, 0, C(0xffffff, 0), 230, 130, C(0xffffff, 80)));
            Path2D p = new Path2D.Double(); p.moveTo(140, 0); p.lineTo(260, 0); p.lineTo(0, 300); p.lineTo(0, 160); p.closePath(); g.fill(p);
            Path2D q = new Path2D.Double(); q.moveTo(320, 0); q.lineTo(350, 0); q.lineTo(0, 400); q.lineTo(0, 365); q.closePath();
            g.setColor(C(0xffffff, 40)); g.fill(q);
            g.dispose(); dust(im, 200, 91, 0xffffff, 50);
        });
    }

    // ---------- recettes compos\u00e9es ----------
    interface Px3 { int at(int x, int y, int c); }
    static void fill2(BufferedImage im, Px3 p) { for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) im.setRGB(x, y, p.at(x, y, im.getRGB(x, y))); }
    static void scan(BufferedImage im, double k) { fill2(im, (x, y, c) -> mul(c, y % 3 == 0 ? 1 - k : 1)); }
    static void panel(BufferedImage im, int c, int s) {
        fill(im, (x, y) -> mul(c, 0.94 + (fbm(x, y, 6, 4, s) - 0.5) * 0.18 + (hash(x, y, s + 1) - 0.5) * 0.08));
        edgeAO(im, 12, 0.35);
        Graphics2D g = g(im);
        g.setColor(C(0xffffff, 30)); g.drawLine(2, 2, N - 3, 2); g.drawLine(2, 2, 2, N - 3);
        g.dispose();
    }
    /** Tôle peinte poudrée, uniforme et raccordable (sans ombre de bord). */
    static void mat(BufferedImage im, int c, int s) {
        fill(im, (x, y) -> mul(c, 0.95 + (fbm(x, y, 6, 4, s) - 0.5) * 0.14 + (hash(x, y, s + 1) - 0.5) * 0.07));
    }
    static void paint(BufferedImage im, int c, int s) {
        fill(im, (x, y) -> mix(mul(c, 0.9 + (fbm(x, y, 4, 4, s) - 0.5) * 0.15), 0xffffffff, Math.pow(fbm(x, y, 2, 2, s + 2), 4) * 0.25));
        scratches(im, 40, s, 20);
    }
    static void chrome(BufferedImage im, int variant) {
        fill(im, (x, y) -> {
            // reflet d'environnement : ciel clair en haut, horizon sombre, sol gris, l\u00e9g\u00e8rement d\u00e9form00e9
            double t = y / (double) N + (x / (double) N - 0.5) * 0.25 + (fbm(x, y, 2, 3, 92 + variant) - 0.5) * 0.06;
            int c;
            if (t < 0.42) c = mix(0xffF4F7FA, 0xffB9C2CC, t / 0.42);
            else if (t < 0.5) c = mix(0xff4A5058, 0xff22262B, (t - 0.42) / 0.08);
            else c = mix(0xff6D747C, 0xffA8AFB6, (t - 0.5) / 0.5);
            double streak = (fbmXY(x, y, 256, 2, 2, 93) - 0.5) * (variant == 0 ? 0.08 : 0.02);
            return mul(c, 1 + streak);
        });
        if (variant == 0) scratches(im, 80, 93, 30);
        else dust(im, 120, 94, 0xffffff, 60);
    }
    static void grille(BufferedImage im, int dark, int wire, boolean diagonal) {
        fill(im, (x, y) -> {
            if (diagonal) {
                double p = ((x + y) % 32) / 32.0, q = ((x - y + N * 4) % 32) / 32.0;
                double a = Math.exp(-Math.pow((p - 0.5) / 0.14, 2)), b = Math.exp(-Math.pow((q - 0.5) / 0.08, 2)) * 0.5;
                double w = Math.max(a, b);
                return mix(mul(dark | 0xff000000, 0.6), mul(wire | 0xff000000, 0.6 + 0.6 * (1 - Math.abs(p - 0.42) * 2)), w);
            }
            double p = (x % 12) / 12.0, q = (y % 12) / 12.0;
            double a = Math.exp(-Math.pow((p - 0.5) / 0.15, 2)) * (0.75 + 0.25 * Math.sin((y / 12.0) * Math.PI));
            double b = Math.exp(-Math.pow((q - 0.5) / 0.15, 2)) * (0.75 + 0.25 * Math.cos((x / 12.0) * Math.PI));
            double w = Math.max(a, b);
            return mix(mul(dark | 0xff000000, 0.5), mul(wire | 0xff000000, 0.7 + 0.4 * fbm(x, y, 3, 2, 95)), w);
        });
        edgeAO(im, 10, 0.4);
    }
    static void bottle(BufferedImage im, int c, double gloss) {
        glassTube(im, c, true, gloss);
        fill2(im, (x, y, p) -> mul(p, 0.96 + (fbm(x, y, 2, 3, 96) - 0.5) * 0.12));
        Graphics2D g = g(im);
        g.setColor(C(0xffffff, 40)); g.fill(new Rectangle2D.Double(0, 0, N, 18));
        g.setColor(C(0x000000, 50)); g.fill(new Rectangle2D.Double(0, N - 14, N, 14));
        g.dispose();
    }
    static void liquid(BufferedImage im, int c, int s) {
        fill(im, (x, y) -> {
            double n = fbm(x, y, 3, 5, 97 + s);
            int base = mix(mul(c | 0xff000000, 0.6), mix(c | 0xff000000, 0xffffffff, 0.25), n);
            return mix(base, mul(c | 0xff000000, 0.4), y / (double) N * 0.5);
        });
        Graphics2D g = g(im); Random R = new Random(98 + s);
        for (int i = 0; i < 90; i++) {
            double x = R.nextDouble() * N, y = R.nextDouble() * N, r = 1.5 + R.nextDouble() * 5;
            g.setColor(C(0xffffff, 40 + R.nextInt(90))); g.draw(new Ellipse2D.Double(x, y, r, r));
            g.setColor(C(0xffffff, 120)); g.fill(new Ellipse2D.Double(x + r * 0.25, y + r * 0.2, r * 0.3, r * 0.3));
        }
        g.dispose();
    }
    static void label(BufferedImage im, int paper, int ink, String name, String sub, String small, int s) {
        fill(im, (x, y) -> mul(paper | 0xff000000, 0.93 + (fbm(x, y, 24, 3, s) - 0.5) * 0.12 + (fbm(x, y, 2, 3, s + 1) - 0.5) * 0.08));
        Graphics2D g = g(im);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(256, 256), 380, new float[]{0.6f, 1}, new Color[]{C(0, 0), C(0x3A2A10, 80)}));
        g.fillRect(0, 0, N, N);
        g.setColor(C(ink)); g.setStroke(new BasicStroke(8)); g.draw(new RoundRectangle2D.Double(22, 22, 468, 468, 26, 26));
        g.setStroke(new BasicStroke(2)); g.draw(new RoundRectangle2D.Double(38, 38, 436, 436, 18, 18));
        Font serif = new Font("Serif", Font.BOLD, 96);
        text(g, name, serif, ink, 256, 270);
        g.setStroke(new BasicStroke(3)); g.drawLine(110, 304, 402, 304);
        g.fill(new Ellipse2D.Double(250, 298, 12, 12));
        text(g, sub, new Font("Serif", Font.BOLD, 36), ink, 256, 356);
        text(g, small, new Font("SansSerif", Font.PLAIN, 20), ink, 256, 420);
        // m\u00e9daille
        g.setPaint(new RadialGradientPaint(new Point2D.Double(250, 110), 56, new float[]{0, 0.7f, 1}, new Color[]{new Color(0xFFF1B0), new Color(0xD6A63A), new Color(0x7A5512)}));
        g.fill(new Ellipse2D.Double(206, 70, 100, 100));
        g.setColor(new Color(0x5A3D08)); g.setStroke(new BasicStroke(2)); g.draw(new Ellipse2D.Double(214, 78, 84, 84));
        text(g, "\u2605", new Font("Serif", Font.BOLD, 46), 0x6A4508, 256, 137);
        g.dispose();
    }
    static void slats(BufferedImage im, int c, int s) {
        wood(im, c, s, 4, true);
        fill2(im, (x, y, p) -> {
            int col = x / 64, xi = x % 64;
            double tone = 0.9 + hash(col, 0, s) * 0.2;
            double k = tone * (xi < 3 ? 0.45 : xi < 6 ? 0.8 : xi > 60 ? 1.15 : 1);
            return mul(p, k);
        });
    }
    static void keycap(Graphics2D g, double x, double y, double w, double h) {
        g.setColor(C(0x000000, 160)); g.fill(new RoundRectangle2D.Double(x, y + 3, w, h, 10, 10));
        g.setPaint(new GradientPaint(0, (float) y, new Color(0x3A3C40), 0, (float) (y + h), new Color(0x1C1D20)));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 10, 10));
        g.setPaint(new GradientPaint(0, (float) y, new Color(0x34363A), 0, (float) (y + h), new Color(0x2A2C30)));
        g.fill(new RoundRectangle2D.Double(x + 4, y + 3, w - 8, h - 12, 8, 8));
        g.setColor(C(0xD8DCE0, 170)); g.fill(new RoundRectangle2D.Double(x + 8, y + 9, Math.min(10, w / 3), 4, 2, 2));
    }
    static void knob(Graphics2D g, double cx, double cy, double r, double ang) {
        g.setColor(C(0x000000, 140)); g.fill(new Ellipse2D.Double(cx - r - 2, cy - r + 2, r * 2 + 4, r * 2 + 4));
        g.setPaint(new GradientPaint(0, (float) (cy - r), new Color(0x4A4D52), 0, (float) (cy + r), new Color(0x121315)));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.3, cy - r * 0.3), (float) (r * 0.9), new float[]{0, 1}, new Color[]{new Color(0x8A8F95), new Color(0x2A2C30)}));
        g.fill(new Ellipse2D.Double(cx - r * 0.72, cy - r * 0.72, r * 1.44, r * 1.44));
        g.setStroke(new BasicStroke((float) Math.max(2, r * 0.14), BasicStroke.CAP_ROUND, 0)); g.setColor(Color.WHITE);
        g.draw(new Line2D.Double(cx, cy, cx + Math.cos(ang) * r * 0.66, cy + Math.sin(ang) * r * 0.66));
    }
    static void lensFacets(Graphics2D g, double cx, double cy, double r, int c) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.3, cy - r * 0.3), (float) (r * 1.2), new float[]{0, 0.4f, 1},
                new Color[]{C(mix(c | 0xff000000, 0xffffffff, 0.7)), C(c), C(mul(c | 0xff000000, 0.35))}));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(C(0x000000, 70)); g.setStroke(new BasicStroke(1.4f));
        for (int k = 0; k < 6; k++) { double a = k * Math.PI / 3; g.draw(new Line2D.Double(cx, cy, cx + Math.cos(a) * r, cy + Math.sin(a) * r)); }
        g.draw(new Ellipse2D.Double(cx - r * 0.5, cy - r * 0.5, r, r));
        g.setColor(C(0xffffff, 200)); g.fill(new Ellipse2D.Double(cx - r * 0.5, cy - r * 0.55, r * 0.3, r * 0.22));
    }
    static void cone(Graphics2D g, double cx, double cy, double r) {
        g.setPaint(new GradientPaint(0, (float) (cy - r), new Color(0x6E737A), 0, (float) (cy + r), new Color(0x2A2D31))); g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(new Color(0x0C0D0E)); g.fill(new Ellipse2D.Double(cx - r * 0.92, cy - r * 0.92, r * 1.84, r * 1.84));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) (r * 0.86), new float[]{0, 0.7f, 0.86f, 1}, new Color[]{new Color(0x1E1F22), new Color(0x141517), new Color(0x2A2C30), new Color(0x0E0F10)}));
        g.fill(new Ellipse2D.Double(cx - r * 0.86, cy - r * 0.86, r * 1.72, r * 1.72));
        g.setColor(C(0xffffff, 14)); g.setStroke(new BasicStroke(1.2f));
        for (int i = 1; i < 9; i++) { double rr = r * 0.26 + i * r * 0.065; g.draw(new Ellipse2D.Double(cx - rr, cy - rr, rr * 2, rr * 2)); }
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.08, cy - r * 0.1), (float) (r * 0.3), new float[]{0, 1}, new Color[]{new Color(0x5A5E64), new Color(0x0E0F10)}));
        g.fill(new Ellipse2D.Double(cx - r * 0.26, cy - r * 0.26, r * 0.52, r * 0.52));
        g.setColor(C(0xffffff, 60)); g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, 0));
        g.draw(new Arc2D.Double(cx - r * 0.89, cy - r * 0.89, r * 1.78, r * 1.78, 105, 60, Arc2D.OPEN));
    }
    static void scanner(BufferedImage im, boolean on) {
        panel(im, 0x1A1B1D, 99);
        Graphics2D g = g(im);
        bevel(g, 110, 120, 292, 180, 22, 0x0D0E0F, 0.3, false);
        if (on) {
            g.setPaint(new GradientPaint(0, 140, new Color(0x2CFF7A), 0, 280, new Color(0x0B8A3A))); g.fill(new RoundRectangle2D.Double(132, 140, 248, 140, 10, 10));
            for (int i = 0; i < 10; i++) { g.setColor(C(0x0A5A26, 140)); g.fillRect(132, 146 + i * 14, 248, 4); }
            g.setColor(C(0xEFFFF4, 230)); g.fill(new Rectangle2D.Double(132, 204, 248, 6));
            glow(g, 256, 210, 200, 0x2CFF7A, 80);
        } else {
            g.setPaint(new GradientPaint(0, 140, new Color(0x16201A), 0, 280, new Color(0x0A0E0B))); g.fill(new RoundRectangle2D.Double(132, 140, 248, 140, 10, 10));
        }
        reflect(im, 132, 140, 248, 140, 40);
        bevel(g, 196, 360, 120, 36, 18, on ? 0x1E9E4C : 0x8A1C1C, 0.25, true);
        led(g, 256, 378, 9, on ? 0x2CFF7A : 0x5A1010);
        if (!on) glow(g, 256, 378, 10, 0xFF3030, 60);
        corners(g, 16, 6); g.dispose();
    }

    // ---------- r\u00e9duction ----------
    static BufferedImage down(BufferedImage src, int size) {
        int f = src.getWidth() / size;
        BufferedImage o = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            double a = 0, r = 0, gg = 0, b = 0;
            for (int j = 0; j < f; j++) for (int i = 0; i < f; i++) {
                int c = src.getRGB(x * f + i, y * f + j); double al = (c >>> 24) / 255.0;
                a += al; r += (c >> 16 & 255) * al; gg += (c >> 8 & 255) * al; b += (c & 255) * al;
            }
            int n = f * f;
            o.setRGB(x, y, a == 0 ? 0 : (cl(a / n * 255) << 24) | cl(r / a) << 16 | cl(gg / a) << 8 | cl(b / a));
        }
        return o;
    }
    /** Nettet\u00e9 l\u00e9g\u00e8re apr\u00e8s r\u00e9duction (unsharp mask 3x3) : garde les d\u00e9tails lisibles en petit. */
    static BufferedImage sharpen(BufferedImage s, double k) {
        int w = s.getWidth(); BufferedImage o = new BufferedImage(w, w, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < w; y++) for (int x = 0; x < w; x++) {
            int c = s.getRGB(x, y); double[] sum = new double[3];
            for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) {
                int d = s.getRGB(Math.floorMod(x + i, w), Math.floorMod(y + j, w));
                sum[0] += d >> 16 & 255; sum[1] += d >> 8 & 255; sum[2] += d & 255;
            }
            int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
            o.setRGB(x, y, (c & 0xff000000) | cl(r + (r - sum[0] / 9) * k) << 16 | cl(g + (g - sum[1] / 9) * k) << 8 | cl(b + (b - sum[2] / 9) * k));
        }
        return o;
    }

    public static void main(String[] a) throws Exception {
        String only = a.length > 1 ? a[1] : null;
        // les ressources sont en double : version Forge (src/) et version Fabric (fabric/src/)
        for (String root : new String[]{"src/main/resources", "fabric/src/main/resources"}) {
            Path res = Paths.get(a[0], root);
            if (Files.isDirectory(res)) gen(res, only);
        }
        System.out.println(T.size() + " textures");
    }

    static void gen(Path res, String only) throws Exception {
        String rel = "assets/cinematv/textures/block/";
        Path q = res.resolve("lapapeterie_quality");
        for (var e : T.entrySet()) {
            if (only != null && !e.getKey().matches(only)) continue;
            BufferedImage im = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
            e.getValue().accept(im);
            String f = rel + e.getKey() + ".png";
            write(im, q.resolve("realistic").resolve(f));
            if (e.getKey().contains("__rv")) continue; // variantes : niveau Réaliste seulement
            write(im, q.resolve("ultra").resolve(f));
            write(sharpen(down(im, 256), 0.25), q.resolve("very_high").resolve(f));
            write(sharpen(down(im, 128), 0.35), q.resolve("high").resolve(f));
            write(sharpen(down(im, 64), 0.45), res.resolve(f));
            write(sharpen(down(im, 32), 0.5), q.resolve("low").resolve(f));
            Files.deleteIfExists(q.resolve("very_low").resolve(f));
        }
    }
    static void write(BufferedImage im, Path p) throws Exception { Files.createDirectories(p.getParent()); ImageIO.write(im, "png", p.toFile()); }
}
