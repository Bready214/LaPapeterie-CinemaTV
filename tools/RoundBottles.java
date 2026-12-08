import java.nio.file.*;
import java.util.*;

/**
 * La Papeterie - CinemaTV : bouteilles rondes (cylindres à 16 pans) dans les modèles d'objet bottle_*.json.
 * Chaque pan est un panneau fin avec sa propre tranche de texture : l'étiquette fait le tour de la bouteille
 * (lue en entier de face, répétée au dos) au lieu d'être recopiée, coupée, sur chaque face d'un octogone.
 * Remplace seulement le tableau "elements" (textures, display et overrides gardés).
 * Usage : java tools/RoundBottles.java <racine du dépôt>   (même logique que cyl() de gen_drinks.py)
 */
public class RoundBottles {
    static final Map<String, String> DRINK_SHAPE = new LinkedHashMap<>();
    static final Map<String, double[]> SHAPES = new HashMap<>();
    static {
        String[][] d = {{"whisky", "square"}, {"vodka", "tall"}, {"rhum", "round"}, {"pastis", "tall"}, {"biere", "beer"},
                {"champagne", "champ"}, {"jus_orange", "pet"}, {"jus_pomme", "pet"}, {"cola", "pet"}, {"soda_orange", "pet"},
                {"limonade", "pet"}, {"grenadine", "round"}};
        for (String[] e : d) DRINK_SHAPE.put(e[0], e[1]);
        // rayon corps, hauteur corps, rayon col, haut du col, hauteur bouchon
        SHAPES.put("square", new double[]{2.5, 8, 0.8, 12, 1.8});
        SHAPES.put("tall", new double[]{2.1, 9, 0.8, 13, 1.4});
        SHAPES.put("round", new double[]{2.4, 8, 0.8, 12, 1.3});
        SHAPES.put("beer", new double[]{1.8, 6.5, 0.7, 11, 0.8});
        SHAPES.put("champ", new double[]{2.4, 8.5, 0.9, 13, 1.8});
        SHAPES.put("pet", new double[]{2.3, 9, 0.9, 11.5, 1.2});
    }

    static String n(double v) {
        double r = Math.round(v * 10000) / 10000.0;
        return r == Math.rint(r) ? String.valueOf((long) r) : String.valueOf(r);
    }

    static void face(StringBuilder sb, String f, double[] uv) {
        sb.append("\"").append(f).append("\":{\"uv\":[").append(n(uv[0])).append(',').append(n(uv[1])).append(',')
                .append(n(uv[2])).append(',').append(n(uv[3])).append("],\"texture\":\"#0\"}");
    }

    static void cyl(List<String> out, String name, double r, double y0, double y1, double[] uv, double[] top) {
        int sides = 16;
        double s = 2 * r * Math.tan(Math.PI / sides) + 0.02, t = 0.05;
        for (int k = 0; k < sides; k++) {
            double phi = k * 360.0 / sides;                 // depuis le nord, vers l'est
            int b = (int) Math.round(phi / 90.0) % 4 * 90;  // face de base N/E/S/O
            double a = phi - b;
            if (a > 180) a -= 360;
            double psi = phi <= 180 ? phi : phi - 360;
            if (psi > 90) psi -= 180; else if (psi < -90) psi += 180;  // dos : même étiquette
            double f = (90 - psi) / 180.0;                  // gauche -> droite vu de face
            double w = (uv[2] - uv[0]) / (sides / 2.0), uc = uv[0] + (uv[2] - uv[0]) * f;
            double ua = Math.max(uv[0], uc - w / 2), ub = Math.min(uv[2], uc + w / 2);
            double[] fr, to; String fc;
            switch (b) {
                case 0 -> { fr = new double[]{8 - s / 2, y0, 8 - r}; to = new double[]{8 + s / 2, y1, 8 - r + t}; fc = "north"; }
                case 90 -> { fr = new double[]{8 + r - t, y0, 8 - s / 2}; to = new double[]{8 + r, y1, 8 + s / 2}; fc = "east"; }
                case 180 -> { fr = new double[]{8 - s / 2, y0, 8 + r - t}; to = new double[]{8 + s / 2, y1, 8 + r}; fc = "south"; }
                default -> { fr = new double[]{8 - r, y0, 8 - s / 2}; to = new double[]{8 - r + t, y1, 8 + s / 2}; fc = "west"; }
            }
            StringBuilder sb = new StringBuilder("{\"name\":\"" + name + "\",\"from\":[" + n(fr[0]) + "," + n(fr[1]) + "," + n(fr[2])
                    + "],\"to\":[" + n(to[0]) + "," + n(to[1]) + "," + n(to[2]) + "],\"faces\":{");
            face(sb, fc, new double[]{ua, uv[1], ub, uv[3]});
            sb.append('}');
            // angle Minecraft autour de Y : positif = sens antihoraire vu du dessus
            if (a != 0) sb.append(",\"rotation\":{\"angle\":").append(n(-a)).append(",\"axis\":\"y\",\"origin\":[8,").append(n(y0)).append(",8]}");
            out.add(sb.append('}').toString());
        }
        // dessus / dessous : disque fait de bandes (coins toujours dans le cercle) à 0 / ±22,5 / 45°, dans les deux sens
        double rr = r - 0.03;
        double[][] bands = {{0.98, 0.2}, {0.9, 0.44}, {0.707, 0.707}};
        for (double[] bd : bands) for (int swap = 0; swap < (bd[0] == bd[1] ? 1 : 2); swap++) for (double rot : new double[]{0, 22.5, 45, -22.5}) {
            double hx = rr * (swap == 0 ? bd[0] : bd[1]), hz = rr * (swap == 0 ? bd[1] : bd[0]);
            StringBuilder sb = new StringBuilder("{\"name\":\"" + name + "\",\"from\":[" + n(8 - hx) + "," + n(y0) + "," + n(8 - hz)
                    + "],\"to\":[" + n(8 + hx) + "," + n(y1) + "," + n(8 + hz) + "],\"faces\":{");
            face(sb, "up", top); sb.append(','); face(sb, "down", top); sb.append('}');
            if (rot != 0) sb.append(",\"rotation\":{\"angle\":").append(n(rot)).append(",\"axis\":\"y\",\"origin\":[8,").append(n(y0)).append(",8]}");
            out.add(sb.append('}').toString());
        }
    }

    public static void main(String[] a) throws Exception {
        for (String root : new String[]{"src/main/resources", "fabric/src/main/resources"}) {
            Path dir = Paths.get(a[0], root, "assets/cinematv/models/item");
            if (!Files.isDirectory(dir)) continue;
            for (var e : DRINK_SHAPE.entrySet()) for (String suf : new String[]{"", "_empty"}) {
                Path p = dir.resolve("bottle_" + e.getKey() + suf + ".json");
                String js = Files.readString(p);
                double[] s = SHAPES.get(e.getValue());
                double r = s[0], h = s[1], nr = s[2], nt = s[3], ch = s[4];
                List<String> els = new ArrayList<>();
                double[] body = {0, 0, 8, 12}, top = {12, 4, 16, 8};
                cyl(els, "corps", r, 0, h, body, top);
                cyl(els, "epaule", (r + nr) / 2 + (e.getValue().equals("pet") ? 0.3 : 0), h, h + 1.2, new double[]{8, 0, 12, 2}, top);
                cyl(els, "col", nr, h + 1.2, nt, new double[]{8, 0, 12, 8}, top);
                cyl(els, "bouchon", nr + 0.25, nt, nt + ch, new double[]{12, 0, 16, 4}, new double[]{12, 0, 16, 4});
                int i = js.indexOf("\"elements\""), st = js.indexOf('[', i), depth = 0, end = st;
                for (; end < js.length(); end++) {
                    char c = js.charAt(end);
                    if (c == '[') depth++;
                    else if (c == ']' && --depth == 0) break;
                }
                String neu = js.substring(0, st) + "[\n  " + String.join(",\n  ", els) + "\n ]" + js.substring(end + 1);
                Files.writeString(p, neu);
            }
        }
        System.out.println("bouteilles rondes : ok");
    }
}
