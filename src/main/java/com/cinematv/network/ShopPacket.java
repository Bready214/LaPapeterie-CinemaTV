package com.cinematv.network;

import com.cinematv.block.ShopBlockEntity;
import com.cinematv.shop.Sales;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client -> serveur. op 0 : nouveaux réglages (gérant, depuis l'ordinateur de gestion ou l'outil de réglage) ;
 * op 1 : achat de l'article {@code index}, payé par carte ({@code card}, avec le code) ou en espèces.
 */
public record ShopPacket(BlockPos pos, int op, CompoundTag settings, int index, boolean card, String pin) {
    public static ShopPacket settings(BlockPos pos, CompoundTag t) {
        return new ShopPacket(pos, 0, t, 0, false, "");
    }

    public static ShopPacket buy(BlockPos pos, int index, boolean card, String pin) {
        return new ShopPacket(pos, 1, new CompoundTag(), index, card, pin);
    }

    public static void encode(ShopPacket p, FriendlyByteBuf buf) {
        buf.writeBlockPos(p.pos);
        buf.writeByte(p.op);
        buf.writeNbt(p.settings);
        buf.writeVarInt(p.index);
        buf.writeBoolean(p.card);
        buf.writeUtf(p.pin, 8);
    }

    public static ShopPacket decode(FriendlyByteBuf buf) {
        return new ShopPacket(buf.readBlockPos(), buf.readByte(), buf.readNbt(), buf.readVarInt(), buf.readBoolean(), buf.readUtf(8));
    }

    public static void handle(ShopPacket p, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player == null) return;
        var level = player.level();
        if (!level.isLoaded(p.pos) || !(level.getBlockEntity(p.pos) instanceof ShopBlockEntity shop)) return;
        double d = player.distanceToSqr(p.pos.getCenter());
        if (p.op == 0) {
            // Ordinateur de gestion : jusqu'à 64 blocs
            if (d > 64 * 64 || p.settings == null || !shop.canManage(player)) return;
            shop.applySettings(p.settings);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§aRéglages enregistrés"), true);
        } else if (d <= 8 * 8) {
            Sales.buy(player, shop, p.index, p.card, p.pin);
        }
    }
}
