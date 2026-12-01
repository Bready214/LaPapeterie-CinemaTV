package com.cinematv.block;

import com.cinematv.CinemaTV;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Réglages du distributeur de tickets : nom de la soirée, prix en pépites d'or, durée de validité. */
public class TicketMachineBlockEntity extends BlockEntity {
    public String event = "";
    public int price = 5, days = 1;

    public TicketMachineBlockEntity(BlockPos pos, BlockState state) {
        super(CinemaTV.TICKET_MACHINE_BE.get(), pos, state);
    }

    public void configure(String event, int price, int days) {
        this.event = event == null ? "" : event.length() > 32 ? event.substring(0, 32) : event;
        this.price = Mth.clamp(price, 0, 64 * 9);
        this.days = Mth.clamp(days, 1, 365);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("Event", event);
        tag.putInt("Price", price);
        tag.putInt("Days", days);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        event = tag.getString("Event");
        price = tag.contains("Price") ? Mth.clamp(tag.getInt("Price"), 0, 576) : 5;
        days = tag.contains("Days") ? Mth.clamp(tag.getInt("Days"), 1, 365) : 1;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
