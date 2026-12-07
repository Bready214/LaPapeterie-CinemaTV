package com.cinematv.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Micro oreillette (micro serre-tête) : se porte sur la tête. Tant qu'il est équipé, la voix du joueur
 * sort par les enceintes de la table DJ la plus proche, sans rien tenir ni appuyer.
 */
public class HeadsetItem extends Item implements Equipable {
    public HeadsetItem(Properties props) {
        super(props);
    }

    public static boolean worn(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof HeadsetItem;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx) {
        return MicLink.tryLink(ctx);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Clic droit : le mettre sur l'oreille").withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("Équipé : ta voix sort par les enceintes, sans rien appuyer").withStyle(ChatFormatting.DARK_GRAY));
        var b = MicLink.booth(stack);
        tip.add(b == null ? Component.literal("Non lié : accroupi + clic droit sur une table DJ").withStyle(ChatFormatting.RED)
                : Component.literal("Lié à la table DJ " + b.toShortString()).withStyle(ChatFormatting.AQUA));
    }
}
