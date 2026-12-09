import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/**
 * Icône d'effet « ivre » (textures/mob_effect/drunk.png) dessinée en 512 puis réduite par moyenne :
 * realistic 512, very_high 256, high 128, base 64, low 32 (Forge et copie fabric).
 * Usage : java tools/DrunkIconHD.java <racine du repo>
 */
public class DrunkIconHD {
    public static void main(String[] a) throws Exception {
        int N = 512;
        BufferedImage im = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        // verre légèrement penché : il est ivre
        g.rotate(Math.toRadians(-10), 256, 280);

        // pied et tige
        g.setPaint(new GradientPaint(150, 0, new Color(0xC9D6E3), 362, 0, new Color(0xF4F8FC)));
        g.fill(new Ellipse2D.Double(150, 436, 212, 46));
        g.setColor(new Color(0x8FA3B8)); g.setStroke(new BasicStroke(6)); g.draw(new Ellipse2D.Double(150, 436, 212, 46));
        g.setPaint(new GradientPaint(238, 0, new Color(0xDCE6F0), 274, 0, new Color(0xA9BCCF)));
        g.fill(new RoundRectangle2D.Double(238, 250, 36, 200, 20, 20));
        g.setColor(new Color(255, 255, 255, 170)); g.fill(new RoundRectangle2D.Double(244, 262, 9, 170, 8, 8));

        // coupe (verre) avec liquide violet
        Path2D cup = new Path2D.Double();
        cup.moveTo(48, 92); cup.lineTo(464, 92); cup.lineTo(268, 268); cup.lineTo(244, 268); cup.closePath();
        g.setPaint(new Color(225, 238, 250, 150)); g.fill(cup);
        Path2D liq = new Path2D.Double();
        liq.moveTo(88, 126); liq.lineTo(424, 126); liq.lineTo(264, 258); liq.lineTo(248, 258); liq.closePath();
        g.setPaint(new GradientPaint(0, 126, new Color(0xD45CFF), 0, 258, new Color(0x6B1FB0)));
        g.fill(liq);
        // surface du liquide
        g.setPaint(new GradientPaint(88, 0, new Color(0xF2B8FF), 424, 0, new Color(0xB45AF0)));
        g.fill(new Ellipse2D.Double(88, 116, 336, 22));
        // bulles
        g.setColor(new Color(255, 255, 255, 150));
        double[][] b = {{200, 170, 12}, {236, 205, 9}, {300, 160, 10}, {270, 228, 7}, {330, 186, 6}, {176, 148, 7}};
        for (double[] p : b) g.fill(new Ellipse2D.Double(p[0] - p[2], p[1] - p[2], p[2] * 2, p[2] * 2));
        // reflet et contour du verre
        g.setColor(new Color(255, 255, 255, 200)); g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(92, 104, 222, 222));
        g.setColor(new Color(0x7E93AA)); g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(cup);

        // pique et olive
        g.setColor(new Color(0x8A5A2B)); g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, 0));
        g.draw(new Line2D.Double(300, 196, 410, 40));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(380, 64), 46, new float[]{0, 1}, new Color[]{new Color(0x9BE15D), new Color(0x2F7A1F)}));
        g.fill(new Ellipse2D.Double(342, 34, 84, 74));
        g.setColor(new Color(0xD8343A)); g.fill(new Ellipse2D.Double(374, 58, 20, 18));
        g.setColor(new Color(255, 255, 255, 170)); g.fill(new Ellipse2D.Double(358, 46, 20, 12));
        g.setColor(new Color(0x1F4F14)); g.setStroke(new BasicStroke(5)); g.draw(new Ellipse2D.Double(342, 34, 84, 74));
        g.dispose();

        // petites étoiles qui tournent (tête qui tourne), hors rotation
        g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double[][] st = {{70, 48, 30}, {150, 22, 20}, {470, 170, 22}};
        for (double[] s : st) star(g, s[0], s[1], s[2]);
        g.dispose();

        String[] dirs = {"lapapeterie_quality/realistic/", "lapapeterie_quality/very_high/", "lapapeterie_quality/high/", "", "lapapeterie_quality/low/"};
        int[] f = {1, 2, 4, 8, 16};
        for (String res : new String[]{"src/main/resources/", "fabric/src/main/resources/"}) {
            if (!Files.exists(Paths.get(a[0], res))) continue;
            for (int i = 0; i < dirs.length; i++) {
                Path out = Paths.get(a[0], res + dirs[i] + "assets/cinematv/textures/mob_effect/drunk.png");
                Files.createDirectories(out.getParent());
                ImageIO.write(down(im, f[i]), "png", out.toFile());
            }
        }
        System.out.println("drunk ok");
    }

    static void star(Graphics2D g, double cx, double cy, double r) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5, rr = i % 2 == 0 ? r : r * 0.42;
            double x = cx + Math.cos(ang) * rr, y = cy + Math.sin(ang) * rr;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        g.setColor(new Color(0xFFD23F)); g.fill(p);
        g.setColor(new Color(0xB8860B)); g.setStroke(new BasicStroke((float) Math.max(3, r * 0.14), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(p);
    }

    static BufferedImage down(BufferedImage s, int f) {
        if (f == 1) return s;
        BufferedImage d = new BufferedImage(s.getWidth() / f, s.getHeight() / f, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < d.getHeight(); y++)
            for (int x = 0; x < d.getWidth(); x++) {
                long A = 0, R = 0, G = 0, B = 0;
                for (int j = 0; j < f; j++) for (int i = 0; i < f; i++) {
                    int c = s.getRGB(x * f + i, y * f + j), al = c >>> 24;
                    A += al; R += (long) (c >> 16 & 255) * al; G += (long) (c >> 8 & 255) * al; B += (long) (c & 255) * al;
                }
                int n = f * f;
                d.setRGB(x, y, A == 0 ? 0 : (int) (A / n) << 24 | (int) (R / A) << 16 | (int) (G / A) << 8 | (int) (B / A));
            }
        return d;
    }
}
