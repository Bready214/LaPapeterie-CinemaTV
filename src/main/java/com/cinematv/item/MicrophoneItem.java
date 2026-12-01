package com.cinematv.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.List;
import java.util.function.Consumer;

/**
 * Micro : maintenir le clic droit = le joueur porte le micro à sa bouche et sa voix (Simple Voice Chat)
 * sort par les enceintes de la table DJ (ou du SmartScreen) la plus proche.
 */
public class MicrophoneItem extends Item {
    public MicrophoneItem(Properties props) {
        super(props);
    }

    /** Vrai si ce joueur parle dans un micro en ce moment. */
    public static boolean talking(net.minecraft.world.entity.LivingEntity e) {
        return e.isUsingItem() && e.getUseItem().getItem() instanceof MicrophoneItem;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE; // pose personnalisée (voir le client)
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Maintenir clic droit : parler dans le micro").withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("La voix sort par les enceintes de la table DJ la plus proche").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(com.cinematv.client.MicClient.EXTENSIONS);
    }
}
