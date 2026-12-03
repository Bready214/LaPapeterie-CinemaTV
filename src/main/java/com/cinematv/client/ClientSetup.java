package com.cinematv.client;

import com.cinematv.CinemaTV;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ClientSetup {
    public static void init(IEventBus modBus) {
        ChromiumSetup.apply(); // avant que MCEF ne démarre Chromium
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
                {
            e.registerBlockEntityRenderer(CinemaTV.SCREEN_BE.get(), ScreenRenderer::new);
            e.registerBlockEntityRenderer(CinemaTV.VIDEO_SCREEN_BE.get(), VideoScreenRenderer::new);
            e.registerBlockEntityRenderer(CinemaTV.STAGE_LIGHT_BE.get(), StageLightRenderer::new);
            e.registerBlockEntityRenderer(CinemaTV.CLUB_BE.get(), ClubDeviceRenderer::new);
            e.registerBlockEntityRenderer(CinemaTV.GLASS_BE.get(), com.cinematv.client.drink.GlassRenderer::new);
            e.registerEntityRenderer(CinemaTV.SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            e.registerEntityRenderer(CinemaTV.CLUB_NPC.get(), com.cinematv.client.npc.NpcRenderer::new);
        });

        // Verre : modèle « rempli » et couleur de la boisson
        modBus.addListener(BladderHud::register);
        modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            for (var it : java.util.List.of(CinemaTV.GLASS_ITEM.get(), CinemaTV.FLUTE_ITEM.get()))
                net.minecraft.client.renderer.item.ItemProperties.register(it,
                        new net.minecraft.resources.ResourceLocation(CinemaTV.MODID, "filled"),
                        (s, l, en, i) -> {
                            // Niveau de la boisson (modèles 3D à 4 hauteurs), synchronisé avec le contenu réel
                            var c = com.cinematv.drink.GlassItem.contents(s);
                            return c.empty() ? 0f : Math.max(0.13f, Math.min(1f, c.doses.size() / (float) com.cinematv.drink.GlassContents.MAX));
                        });
        }));
        modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            for (var b : CinemaTV.BOTTLES.values())
                net.minecraft.client.renderer.item.ItemProperties.register(b.get(),
                        new net.minecraft.resources.ResourceLocation(CinemaTV.MODID, "empty"),
                        (s, l, en, i) -> com.cinematv.drink.BottleItem.empty(s) ? 1f : 0f);
        }));
        modBus.addListener((net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e) ->
                e.register((s, layer) -> layer == 0 && !com.cinematv.drink.GlassItem.contents(s).empty() ? 0xFF000000 | com.cinematv.drink.GlassItem.contents(s).color() : -1, CinemaTV.GLASS_ITEM.get(), CinemaTV.FLUTE_ITEM.get()));

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) {
                BrowserManager.get().tick();
                BroadcastManager.get().tick();
                com.cinematv.client.audio.AudioPlanner.tick();
                MediaCache.get().tick();
                MicClient.tick();
            }
        });
        // La capture d'image de diffusion doit se faire sur le fil de rendu (contexte OpenGL).
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent e) -> {
            if (e.phase == TickEvent.Phase.START) BroadcastManager.get().captureTick();
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.ViewportEvent.ComputeFov e) -> {
            Double fov = com.cinematv.client.gui.CameraViewScreen.activeFov;
            if (fov != null) e.setFOV(fov);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderHandEvent e) -> {
            if (com.cinematv.client.gui.CameraViewScreen.activeFov != null) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre e) -> {
            if (com.cinematv.client.gui.CameraViewScreen.activeFov != null) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.MovementInputUpdateEvent e) -> {
            var p = e.getEntity();
            if (com.cinematv.item.MicrophoneItem.talking(p) && !p.isPassenger()) {
                e.getInput().leftImpulse *= 5f;    // compense le x0,2 appliqué juste après
                e.getInput().forwardImpulse *= 5f;
            }
        });
        // Clic gauche avec le micro : on le tend vers la foule au lieu de frapper / casser
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered e) -> {
            var p = net.minecraft.client.Minecraft.getInstance().player;
            if (e.isAttack() && p != null && p.getMainHandItem().getItem() instanceof com.cinematv.item.MicrophoneItem) {
                e.setCanceled(true);
                e.setSwingHand(false);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            com.cinematv.item.MicrophoneItem.CROWD.clear();
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            BrowserManager.get().closeAll();
            BroadcastManager.get().clear();
        });
    }

    private ClientSetup() {}
}
