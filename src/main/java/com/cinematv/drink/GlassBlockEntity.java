package com.cinematv.drink;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Les verres posés dans un bloc (jusqu'à {@link #MAX}), chacun avec son contenu. */
public class GlassBlockEntity extends BlockEntity {
    public static final int MAX = 4;
    private final List<GlassContents> glasses = new ArrayList<>();

    public GlassBlockEntity(BlockPos pos, BlockState s) {
        super(com.cinematv.CinemaTV.GLASS_BE.get(), pos, s);
    }

    public int count() {
        return glasses.size();
    }

    public GlassContents glass(int i) {
        return glasses.get(i);
    }

    public void add(GlassContents c) {
        if (glasses.size() < MAX) glasses.add(c);
        changed();
    }

    public void remove(int i) {
        glasses.remove(i);
        changed();
    }

    public void clear() {
        glasses.clear();
    }

    /** Position (x, z dans le bloc) du verre i quand il y en a n. */
    public static double[] spot(int i, int n) {
        return switch (n) {
            case 1 -> new double[]{0.5, 0.5};
            case 2 -> new double[]{i == 0 ? 0.32 : 0.68, 0.5};
            case 3 -> i == 0 ? new double[]{0.5, 0.3} : new double[]{i == 1 ? 0.3 : 0.7, 0.68};
            default -> new double[]{(i & 1) == 0 ? 0.3 : 0.7, i < 2 ? 0.3 : 0.7};
        };
    }

    /** Verre le plus proche d'un point visé (coordonnées du monde). */
    public int nearest(Vec3 hit) {
        int best = -1;
        double bd = 1e9;
        for (int i = 0; i < glasses.size(); i++) {
            double[] c = spot(i, glasses.size());
            double dx = hit.x - (worldPosition.getX() + c[0]), dz = hit.z - (worldPosition.getZ() + c[1]);
            double d = dx * dx + dz * dz;
            if (d < bd) {
                bd = d;
                best = i;
            }
        }
        return best;
    }

    public void changed() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        ListTag l = new ListTag();
        for (GlassContents c : glasses) l.add(c.save());
        t.put("glasses", l);
    }

    @Override
    public void load(CompoundTag t) {
        super.load(t);
        glasses.clear();
        for (Tag x : t.getList("glasses", Tag.TAG_COMPOUND)) if (glasses.size() < MAX) glasses.add(GlassContents.load((CompoundTag) x));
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
