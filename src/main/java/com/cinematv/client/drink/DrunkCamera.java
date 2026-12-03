package com.cinematv.client.drink;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Caméra qui tangue quand le joueur est ivre (plus fort selon le niveau d'ivresse). */
@Mod.EventBusSubscriber(modid = "cinematv", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class DrunkCamera {
    private static float strength;

    private DrunkCamera() {}

    private static float target() {
        var p = Minecraft.getInstance().player;
        if (p == null) return 0;
        var e = p.getEffect(com.cinematv.CinemaTV.DRUNK.get());
        if (e == null) return 0;
        float s = 0.45f + e.getAmplifier() * 0.3f;
        if (e.getDuration() < 400) s *= e.getDuration() / 400f; // dégrisement progressif
        return s;
    }

    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles e) {
        strength += (target() - strength) * 0.02f;
        if (strength < 0.005f) return;
        double t = (Minecraft.getInstance().player.tickCount + e.getPartialTick()) / 20.0;
        e.setRoll((float) (e.getRoll() + Math.sin(t * 0.9) * 7 * strength));
        e.setYaw((float) (e.getYaw() + Math.sin(t * 0.43) * 4 * strength));
        e.setPitch((float) (e.getPitch() + Math.cos(t * 0.61) * 3 * strength));
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov e) {
        if (strength < 0.005f) return;
        double t = (Minecraft.getInstance().player.tickCount + e.getPartialTick()) / 20.0;
        e.setFOV(e.getFOV() * (1 + Math.sin(t * 0.8) * 0.06 * strength));
    }
}
