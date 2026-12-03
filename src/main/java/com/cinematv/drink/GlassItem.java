package com.cinematv.drink;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Verre : se pose sur un bloc (jusqu'à 4 par bloc), se remplit avec une bouteille, se boit (clic droit maintenu). */
public class GlassItem extends BlockItem {
    public GlassItem(Block b, Properties p) {
        super(b, p);
    }

    public static GlassContents contents(ItemStack s) {
        return GlassContents.load(s.getTag() == null ? null : s.getTag().getCompound("drink"));
    }

    public static void setContents(ItemStack s, GlassContents c) {
        if (c.empty()) {
            if (s.getTag() != null) s.getTag().remove("drink");
            if (s.getTag() != null && s.getTag().isEmpty()) s.setTag(null);
        } else s.getOrCreateTag().put("drink", c.save());
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        // Sur un bloc de verres : on ajoute ce verre au groupe
        Level level = ctx.getLevel();
        var pos = ctx.getClickedPos();
        if (level.getBlockEntity(pos) instanceof GlassBlockEntity be) {
            if (be.count() >= GlassBlockEntity.MAX) return InteractionResult.FAIL;
            if (!level.isClientSide) {
                be.add(contents(ctx.getItemInHand()));
                if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.GLASS_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, 1.6f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(ctx);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        ItemStack copy = ctx.getItemInHand().copy();
        InteractionResult r = super.place(ctx);
        if (r.consumesAction() && ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof GlassBlockEntity be && !ctx.getLevel().isClientSide) {
            be.clear();
            be.add(contents(copy));
        }
        return r;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (contents(s).empty()) return InteractionResultHolder.pass(s);
        p.startUsingItem(hand);
        return InteractionResultHolder.consume(s);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level level, LivingEntity e) {
        GlassContents c = contents(s);
        if (!level.isClientSide && e instanceof ServerPlayer p && !c.empty()) {
            if (s.getCount() > 1) {
                s.shrink(1);
                ItemStack emptyGlass = new ItemStack(this);
                if (!p.getInventory().add(emptyGlass)) p.drop(emptyGlass, false);
            } else setContents(s, new GlassContents());
            Drunk.drank(p, c);
        }
        return s;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack s) {
        return 32;
    }

    @Override
    public Component getName(ItemStack s) {
        GlassContents c = contents(s);
        return c.empty() ? super.getName(s) : Component.literal("Verre de " + c.label());
    }

    @Override
    public void appendHoverText(ItemStack s, Level level, List<Component> tip, net.minecraft.world.item.TooltipFlag flag) {
        GlassContents c = contents(s);
        if (c.empty()) tip.add(Component.literal("Vide · sers-le avec une bouteille").withStyle(ChatFormatting.GRAY));
        else tip.add(Component.literal(c.doses.size() + "/" + GlassContents.MAX + " doses" + (c.alcohol() > 0 ? " · alcoolisé" : "")).withStyle(ChatFormatting.GRAY));
    }
}
