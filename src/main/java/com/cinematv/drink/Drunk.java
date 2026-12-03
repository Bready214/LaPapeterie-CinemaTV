package com.cinematv.drink;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Ivresse : chaque verre alcoolisé compte. À partir de 3 verres, effet sur la caméra ; durée selon le nombre
 * de verres (3 → 2 min, 10 → 10 min, au-delà 1 min par verre). Sans nouveau verre, le compteur repart à zéro
 * à la fin de l'effet.
 */
public final class Drunk {
    private static final String KEY = "cinematv_drinks", LAST = "cinematv_lastDrink";

    private Drunk() {}

    public static class Effect extends net.minecraft.world.effect.MobEffect {
        public Effect() {
            super(MobEffectCategory.HARMFUL, 0xC77DFF);
        }
    }

    public static int minutes(int glasses) {
        if (glasses < 3) return 0;
        if (glasses >= 10) return glasses;
        return Math.round(2 + (glasses - 3) * 8f / 7f);
    }

    /** Le joueur vient de boire un verre (contenu déjà retiré). */
    public static void drank(ServerPlayer p, GlassContents c) {
        p.level().playSound(null, p.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1f);
        p.getFoodData().eat(1, 0.2f);
        if (c.alcohol() == 0) return;
        var data = p.getPersistentData();
        var eff = com.cinematv.CinemaTV.DRUNK.get();
        long now = p.level().getGameTime();
        int n = data.getInt(KEY);
        if (!p.hasEffect(eff) && now - data.getLong(LAST) > 20 * 60 * 5) n = 0; // l'ivresse est passée
        n++;
        data.putInt(KEY, n);
        data.putLong(LAST, now);
        int min = minutes(n);
        if (min > 0) {
            int amp = Math.min(3, (n - 3) / 2);
            p.addEffect(new MobEffectInstance(eff, min * 60 * 20, amp, false, false, true));
            if (n == 3) p.displayClientMessage(Component.literal("§d🍸 Tu commences à être éméché…"), true);
            else if (n == 6) p.displayClientMessage(Component.literal("§d🍸 Tu es bien ivre !"), true);
            else if (n >= 10 && n % 2 == 0) p.displayClientMessage(Component.literal("§c🍸 Tu devrais arrêter de boire…"), true);
        }
    }
}
