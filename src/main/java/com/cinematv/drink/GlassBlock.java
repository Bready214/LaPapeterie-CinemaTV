package com.cinematv.drink;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bloc de verres (1 à 4) posé sur n'importe quel bloc ; sur une table basse (table VIP…), les verres descendent sur
 * le plateau. Clic droit main vide : boire le verre visé. Accroupi main vide : le reprendre.
 */
public class GlassBlock extends BaseEntityBlock {
    public GlassBlock(Properties p) {
        super(p);
    }

    /** Décalage vertical (en blocs, ≤ 0) pour poser les verres sur le dessus du bloc du dessous. */
    public static double drop(BlockGetter level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.getBlock() instanceof GlassBlock) return 0;
        VoxelShape s = below.getShape(level, pos.below());
        if (s.isEmpty()) return 0;
        double top = s.max(net.minecraft.core.Direction.Axis.Y);
        return top > 0.05 && top < 1 ? top - 1 : 0;
    }

    @Override
    public RenderShape getRenderShape(BlockState s) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
        return new GlassBlockEntity(pos, s);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        int n = level.getBlockEntity(pos) instanceof GlassBlockEntity be ? Math.max(1, be.count()) : 1;
        double dy = drop(level, pos) * 16;
        VoxelShape out = Shapes.empty();
        for (int i = 0; i < n; i++) {
            double[] c = GlassBlockEntity.spot(i, n);
            out = Shapes.or(out, box(c[0] * 16 - 2.5, dy, c[1] * 16 - 2.5, c[0] * 16 + 2.5, dy + 7, c[1] * 16 + 2.5).move(0, 0, 0));
        }
        return out.isEmpty() ? box(5, 0, 5, 11, 7, 11) : out;
    }

    @Override
    public boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
        return !level.getBlockState(pos.below()).isAir();
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState s, net.minecraft.core.Direction d, BlockState o, net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos op) {
        if (d == net.minecraft.core.Direction.DOWN && !canSurvive(s, level, pos)) return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        return s;
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState s, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (!p.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof GlassBlockEntity be)) return InteractionResult.PASS;
        int i = be.nearest(hit.getLocation());
        if (i < 0) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        GlassContents c = be.glass(i);
        if (p.isShiftKeyDown()) {
            // Reprendre le verre (avec son contenu)
            ItemStack it = new ItemStack(com.cinematv.CinemaTV.GLASS_ITEM.get());
            GlassItem.setContents(it, c);
            be.remove(i);
            if (!p.getInventory().add(it)) p.drop(it, false);
            level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.6f, 1.6f);
            if (be.count() == 0) level.removeBlock(pos, false);
        } else if (!c.empty()) {
            GlassContents drunk = GlassContents.load(c.save());
            c.doses.clear();
            be.changed();
            if (p instanceof ServerPlayer sp) Drunk.drank(sp, drunk);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState s, Level level, BlockPos pos, BlockState ns, boolean moving) {
        if (!s.is(ns.getBlock()) && level.getBlockEntity(pos) instanceof GlassBlockEntity be && !level.isClientSide) {
            for (int i = 0; i < be.count(); i++) {
                ItemStack it = new ItemStack(com.cinematv.CinemaTV.GLASS_ITEM.get());
                GlassItem.setContents(it, be.glass(i));
                net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, it);
            }
        }
        super.onRemove(s, level, pos, ns, moving);
    }
}
