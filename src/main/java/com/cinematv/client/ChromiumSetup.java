package com.cinematv.client;

import com.cinematv.CinemaTV;
import org.cef.CefApp;
import org.cef.callback.CefCommandLine;
import org.cef.handler.CefAppHandlerAdapter;

/**
 * Réglages de Chromium, appliqués avant que MCEF ne le démarre.
 * Sans ça, Chromium bloque le son et la lecture automatique tant que le joueur n'a pas cliqué
 * dans la page : en multijoueur, les autres joueurs n'entendaient rien et les vidéos ne démarraient pas.
 */
public final class ChromiumSetup {
    private static boolean done;

    public static void apply() {
        if (done) return;
        done = true;
        try {
            CefApp.addAppHandler(new CefAppHandlerAdapter(null) {
                @Override
                public void onBeforeCommandLineProcessing(String processType, CefCommandLine commandLine) {
                    commandLine.appendSwitchWithValue("autoplay-policy", "no-user-gesture-required");
                }
            });
        } catch (Throwable t) {
            CinemaTV.LOGGER.warn("Impossible de régler la lecture automatique de Chromium : {}", t.toString());
        }
    }

    private ChromiumSetup() {}
}
