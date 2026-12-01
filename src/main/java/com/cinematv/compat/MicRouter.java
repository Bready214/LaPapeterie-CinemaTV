package com.cinematv.compat;

import com.cinematv.block.ClubDeviceBlock;
import com.cinematv.block.ClubDeviceBlockEntity;
import com.cinematv.block.ScreenBlockEntity;
import com.cinematv.item.MicrophoneItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Côté serveur : pour chaque joueur qui parle dans un micro, la source sonore qui va diffuser sa voix
 * (table DJ la plus proche, sinon SmartScreen allumé le plus proche, à 48 blocs max). Recalculé sur le fil
 * principal (toutes les 10 ticks) ; lu par le fil de Simple Voice Chat.
 */
public final class MicRouter {
    public static final int MIC_SLOT = 4;
    private static final double RANGE = 48;
    public static final Map<UUID, BlockPos> TARGET = new ConcurrentHashMap<>();
    /** Position du joueur (pour envoyer sa voix aux joueurs proches de la source). */
    public static final Map<UUID, ServerPlayer> PLAYERS = new ConcurrentHashMap<>();
    private static int tick;

    public static void tick(MinecraftServer server) {
        if (++tick % 10 != 0) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!MicrophoneItem.talking(p)) {
                TARGET.remove(p.getUUID());
                continue;
            }
            BlockPos t = find(p);
            if (t == null) TARGET.remove(p.getUUID());
            else TARGET.put(p.getUUID(), t);
            PLAYERS.put(p.getUUID(), p);
        }
        TARGET.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
        PLAYERS.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
    }

    private static BlockPos find(ServerPlayer p) {
        var level = p.serverLevel();
        BlockPos at = p.blockPosition();
        BlockPos booth = null, screen = null;
        double bd = RANGE * RANGE, sd = RANGE * RANGE;
        int cx = at.getX() >> 4, cz = at.getZ() >> 4, r = (int) (RANGE / 16) + 1;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                LevelChunk ch = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (ch == null) continue;
                for (BlockEntity be : ch.getBlockEntities().values()) {
                    double d = be.getBlockPos().distSqr(at);
                    if (be instanceof ClubDeviceBlockEntity c && c.kind() == ClubDeviceBlock.Kind.DJ_BOOTH && d < bd) {
                        bd = d;
                        booth = be.getBlockPos();
                    } else if (be instanceof ScreenBlockEntity s && s.isPowered() && d < sd) {
                        sd = d;
                        screen = be.getBlockPos();
                    }
                }
            }
        }
        return booth != null ? booth : screen;
    }

    private MicRouter() {}
}
