import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Texture du micro (item/microphone, atlas 32x128 du modèle Blockbench) dessinée face par face :
 * poignée noire mate, bagues chromées, grille en maille, interrupteur.
 * Écrit toutes les qualités (512x2048 → 32x128) dans les deux arbres de ressources.
 * Usage : java tools/ItemMicHD.java <racine du repo>
 */
public class ItemMicHD {
    // cube → { matière, faces [dir, u1, v1, u2, v2] } (UV en pixels de l'atlas 32x128)
    static final String UV = "0:H|n,0,0,2,5|e,4,0,5,5|s,2,0,4,5|w,5,0,6,5|u,6,0,8,1|d,8,0,10,1;1:H|n,11,0,13,5|e,15,0,16,5|s,13,0,15,5|w,16,0,17,5|u,17,0,19,1|d,19,0,21,1;"
            + "2:H|n,22,0,23,5|e,24,0,26,5|s,23,0,24,5|w,26,0,28,5|u,28,0,29,2|d,29,0,30,2;3:H|n,0,6,1,11|e,2,6,4,11|s,1,6,2,11|w,4,6,6,11|u,6,6,7,8|d,7,6,8,8;"
            + "4:G|n,19,12,21,16|e,23,12,24,16|s,21,12,23,16|w,24,12,25,16|u,25,12,27,13|d,27,12,29,13;5:G|n,0,18,2,22|e,4,18,5,22|s,2,18,4,22|w,5,18,6,22|u,6,18,8,19|d,8,18,10,19;"
            + "6:G|n,11,18,12,22|e,13,18,15,22|s,12,18,13,22|w,15,18,17,22|u,17,18,18,20|d,18,18,19,20;7:G|n,20,18,21,22|e,22,18,24,22|s,21,18,22,22|w,24,18,26,22|u,26,18,27,20|d,27,18,28,20;"
            + "8:C|n,0,55,3,56|e,6,55,8,56|s,3,55,6,56|w,8,55,10,56|u,10,55,13,57|d,13,55,16,57;9:C|n,0,58,3,59|e,6,58,8,59|s,3,58,6,59|w,8,58,10,59|u,10,58,13,60|d,13,58,16,60;"
            + "10:C|n,17,38,19,39|e,21,38,24,39|s,19,38,21,39|w,24,38,27,39|u,27,38,29,41|d,29,38,31,41;11:C|n,0,43,2,44|e,4,43,7,44|s,2,43,4,44|w,7,43,10,44|u,10,43,12,46|d,12,43,14,46;"
            + "12:M|n,0,47,5,50|e,10,47,12,50|s,5,47,10,50|w,12,47,14,50|u,14,47,19,49|d,19,47,24,49;13:M|n,0,51,5,54|e,10,51,12,54|s,5,51,10,54|w,12,51,14,54|u,14,51,19,53|d,19,51,24,53;"
            + "14:M|n,9,6,11,9|e,13,6,18,9|s,11,6,13,9|w,18,6,23,9|u,23,6,25,11|d,25,6,27,11;15:M|n,0,12,2,15|e,4,12,9,15|s,2,12,4,15|w,9,12,14,15|u,14,12,16,17|d,16,12,18,17;"
            + "16:C|n,0,61,4,62|e,8,61,10,62|s,4,61,8,62|w,10,61,12,62|u,12,61,16,63|d,16,61,20,63;17:C|n,0,64,4,65|e,8,64,10,65|s,4,64,8,65|w,10,64,12,65|u,12,64,16,66|d,16,64,20,66;"
            + "18:C|n,0,23,2,24|e,4,23,8,24|s,2,23,4,24|w,8,23,12,24|u,12,23,14,27|d,14,23,16,27;19:C|n,0,28,2,29|e,4,28,8,29|s,2,28,4,29|w,8,28,12,29|u,12,28,14,32|d,14,28,16,32;"
            + "20:M|n,0,67,4,68|e,8,67,10,68|s,4,67,8,68|w,10,67,12,68|u,12,67,16,69|d,16,67,20,69;21:M|n,0,70,4,71|e,8,70,10,71|s,4,70,8,71|w,10,70,12,71|u,12,70,16,72|d,16,70,20,72;"
            + "22:M|n,0,33,2,34|e,4,33,8,34|s,2,33,4,34|w,8,33,12,34|u,12,33,14,37|d,14,33,16,37;23:M|n,0,38,2,39|e,4,38,8,39|s,2,38,4,39|w,8,38,12,39|u,12,38,14,42|d,14,38,16,42;"
            + "24:T|n,13,76,15,77|e,17,76,18,77|s,15,76,17,77|w,18,76,19,77|u,19,76,21,77|d,21,76,23,77;25:T|n,0,79,2,80|e,4,79,5,80|s,2,79,4,80|w,5,79,6,80|u,6,79,8,80|d,8,79,10,80;"
            + "26:T|n,21,70,22,71|e,23,70,25,71|s,22,70,23,71|w,25,70,27,71|u,27,70,28,72|d,28,70,29,72;27:T|n,0,73,1,74|e,2,73,4,74|s,1,73,2,74|w,4,73,6,74|u,6,73,7,75|d,7,73,8,75;"
            + "28:P|n,9,73,11,75|e,13,73,14,75|s,11,73,13,75|w,14,73,15,75|u,15,73,17,74|d,17,73,19,74;29:B|n,11,79,12,80|e,13,79,14,80|s,12,79,13,80|w,14,79,15,80|u,15,79,16,80|d,16,79,17,80;"
            + "30:K|n,0,76,2,77|e,4,76,6,77|s,2,76,4,77|w,6,76,8,77|u,8,76,10,78|d,10,76,12,78";

    static final int S = 16, W = 32 * S, H = 128 * S;

    public static void main(String[] a) throws Exception {
        BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (String cube : UV.split(";")) {
            String[] p = cube.split("\\|");
            char mat = p[0].charAt(p[0].length() - 1);
            for (int i = 1; i < p.length; i++) {
                String[] f = p[i].split(",");
                char dir = f[0].charAt(0);
                int x = (int) (Double.parseDouble(f[1]) * S), y = (int) (Double.parseDouble(f[2]) * S);
                int w = (int) (Double.parseDouble(f[3]) * S) - x, h = (int) (Double.parseDouble(f[4]) * S) - y;
                paint(im, g, mat, dir, x, y, w, h);
            }
        }
        g.dispose();
        int[][] lv = {{0, 512}, {1, 512}, {2, 256}, {3, 128}, {4, 64}, {5, 32}};
        String[] dirs = {"lapapeterie_quality/realistic/", "lapapeterie_quality/ultra/", "lapapeterie_quality/very_high/", "lapapeterie_quality/high/", "", "lapapeterie_quality/low/"};
        for (String res : new String[]{"src/main/resources/", "fabric/src/main/resources/"}) {
            for (int[] l : lv) {
                Path out = Paths.get(a[0], res + dirs[l[0]] + "assets/cinematv/textures/item/microphone.png");
                Files.createDirectories(out.getParent());
                ImageIO.write(down(im, 512 / l[1]), "png", out.toFile());
            }
            Files.deleteIfExists(Paths.get(a[0], res + "lapapeterie_quality/very_low/assets/cinematv/textures/item/microphone.png"));
        }
        System.out.println("micro ok");
    }

    /** Une face : cylindre vu de côté (ombrage en largeur) ou disque vu de dessus. */
    static void paint(BufferedImage im, Graphics2D g, char mat, char dir, int x, int y, int w, int h) {
        boolean cap = dir == 'u' || dir == 'd';
        Random R = new Random(x * 31L + y);
        for (int py = y; py < y + h; py++)
            for (int px = x; px < x + w; px++) {
                double u = (px - x + 0.5) / w, v = (py - y + 0.5) / h;
                // ombrage cylindrique : clair au centre de la face, sombre aux arêtes
                double sh = cap ? 1 - 0.35 * Math.hypot(u - 0.5, v - 0.5) : 0.72 + 0.38 * Math.sin(u * Math.PI);
                double hl = cap ? 0 : Math.exp(-Math.pow((u - 0.35) / 0.08, 2));
                int c;
                switch (mat) {
                    case 'H' -> { // poignée basse : caoutchouc noir grainé
                        double n = (R.nextDouble() - 0.5) * 0.10;
                        c = mul(0x1B1C1F, sh + n); c = mix(c, 0x5A5E66, hl * 0.25);
                    }
                    case 'G' -> { // poignée haute : laque noire brillante
                        c = mul(0x202226, sh); c = mix(c, 0xC8CDD4, hl * 0.55);
                    }
                    case 'C' -> { // bague chromée : reflet ciel / sol
                        double t = cap ? v : 0.5 + (v - 0.5) * 0.4 + (u - 0.5) * 0.3;
                        c = t < 0.45 ? mix(0xF2F5F8, 0xA9B0B8, t / 0.45) : mix(0x3A3F46, 0x9AA1A9, (t - 0.45) / 0.55);
                        c = mix(mul(c, sh), 0xFFFFFF, hl * 0.6);
                    }
                    case 'M', 'T' -> { // grille : maille losange sur fond sombre (mousse)
                        int cell = mat == 'T' ? 10 : 14;
                        int gx = (px - x) + (py - y), gy = (px - x) - (py - y) + 4096;
                        boolean wire = gx % cell < 3 || gy % cell < 3;
                        c = wire ? mix(0xB5BBC2, 0x6C727A, (gx + gy) % 7 / 7.0) : mul(0x14151A, 0.8 + R.nextDouble() * 0.25);
                        c = mul(c, sh); if (wire) c = mix(c, 0xFFFFFF, hl * 0.5);
                    }
                    case 'P' -> { c = mul(0x2C2F34, sh); c = mix(c, 0x8A9099, hl * 0.3); } // plaque interrupteur
                    case 'B' -> c = mix(0x2F7BFF, 0xDDE8FF, cap ? 0.3 : hl * 0.6); // bouton (bleu)
                    default -> { c = mul(0x16171A, sh); c = mix(c, 0x7A7F87, hl * 0.2); } // embout
                }
                im.setRGB(px, py, 0xff000000 | c);
            }
        // filets d'arête (lisibilité aux petites tailles)
        if (!cap && w > 6 && h > 6 && mat != 'M' && mat != 'T') {
            g.setColor(new Color(255, 255, 255, 40)); g.fillRect(x, y, w, Math.max(1, h / 24));
            g.setColor(new Color(0, 0, 0, 70)); g.fillRect(x, y + h - Math.max(1, h / 24), w, Math.max(1, h / 24));
        }
        if (mat == 'P' && !cap) { // inscription ON
            g.setColor(new Color(0x40FF7A)); g.fill(new Ellipse2D.Double(x + w * 0.38, y + h * 0.15, w * 0.24, w * 0.24));
        }
    }

    static BufferedImage down(BufferedImage s, int f) {
        if (f == 1) return s;
        BufferedImage d = new BufferedImage(s.getWidth() / f, s.getHeight() / f, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < d.getHeight(); y++)
            for (int x = 0; x < d.getWidth(); x++) {
                long A = 0, R = 0, G = 0, B = 0;
                for (int j = 0; j < f; j++) for (int i = 0; i < f; i++) {
                    int c = s.getRGB(x * f + i, y * f + j), al = c >>> 24;
                    A += al; R += (c >> 16 & 255) * al; G += (c >> 8 & 255) * al; B += (c & 255) * al;
                }
                int n = f * f;
                d.setRGB(x, y, A == 0 ? 0 : (int) (A / n) << 24 | (int) (R / A) << 16 | (int) (G / A) << 8 | (int) (B / A));
            }
        return d;
    }

    static int mul(int c, double k) {
        int r = (int) Math.max(0, Math.min(255, (c >> 16 & 255) * k)), g = (int) Math.max(0, Math.min(255, (c >> 8 & 255) * k)), b = (int) Math.max(0, Math.min(255, (c & 255) * k));
        return r << 16 | g << 8 | b;
    }

    static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) ((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t), g = (int) ((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t), bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return r << 16 | g << 8 | bl;
    }
}
