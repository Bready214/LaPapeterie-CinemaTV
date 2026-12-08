import java.nio.file.*;
import java.util.regex.*;

/**
 * Fixe les UV des faces qui portent une texture « dessinée pour une face » (écran, table DJ, clavier…),
 * sinon l'UV automatique (from/to) n'en montre qu'un morceau.
 * Usage : java tools/ModelUv.java <racine du repo>
 */
public class ModelUv {
    static final String[][] FIX = {
            {"dj_booth", "dj_top", "5.6, 0, 10.4, 16"},
            {"computer", "keyboard", "0, 4.8, 16, 11.2"},
            {"computer", "pc_screen", "0, 0, 16, 16"},
            {"monitor", "monitor_screen", "0, 0, 16, 16"},
            {"speaker", "speaker_front", "0, 0, 16, 16"},
            {"ticket_machine", "ticket_front", "0, 0, 16, 16"},
            {"smoke_machine", "smoke_body", "0, 4, 16, 12"},
            {"stage_light", "lens", "0, 0, 16, 16"},
            {"ceiling_laser", "fixture_lens", "0, 0, 16, 16"},
            {"laser", "fixture_lens", "0, 0, 16, 16"},
            {"co2_jet", "fx_nozzle", "0, 0, 16, 16"},
            {"flame_machine", "fx_nozzle", "0, 0, 16, 16"},
            {"pyro_fountain", "fx_nozzle", "0, 0, 16, 16"},
            {"ticket_scanner", "scanner_off", "0, 0, 16, 16"},
            {"ticket_scanner_on", "scanner_on", "0, 0, 16, 16"},
    };

    public static void main(String[] a) throws Exception {
        for (String res : new String[]{"src/main/resources", "fabric/src/main/resources"}) {
            for (String[] f : FIX) {
                Path p = Paths.get(a[0], res, "assets/cinematv/models/block", f[0] + ".json");
                if (!Files.exists(p)) { System.out.println("absent " + p); continue; }
                String s = Files.readString(p);
                Matcher vm = Pattern.compile("\"(\\w+)\"\\s*:\\s*\"cinematv:block/" + f[1] + "\"").matcher(s);
                int n = 0;
                while (vm.find()) {
                    String var = vm.group(1);
                    // faces : { ... "texture": "#var" ... } sans "uv" → on ajoute l'uv
                    Matcher fm = Pattern.compile("\\{([^{}]*?)\"texture\"\\s*:\\s*\"#" + var + "\"([^{}]*?)\\}").matcher(s);
                    StringBuilder out = new StringBuilder();
                    while (fm.find()) {
                        String whole = fm.group();
                        String rep = whole.contains("\"uv\"") ? whole.replaceAll("\"uv\"\\s*:\\s*\\[[^\\]]*\\]", "\"uv\": [" + f[2] + "]")
                                : "{\"uv\": [" + f[2] + "], " + whole.substring(1);
                        fm.appendReplacement(out, Matcher.quoteReplacement(rep)); n++;
                    }
                    fm.appendTail(out); s = out.toString();
                }
                Files.writeString(p, s);
                System.out.println(res + " " + f[0] + "/" + f[1] + " : " + n + " faces");
            }
        }
    }
}
