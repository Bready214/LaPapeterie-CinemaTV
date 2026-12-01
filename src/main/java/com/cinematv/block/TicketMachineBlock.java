package com.cinematv.block;

import com.cinematv.CinemaTV;
import com.cinematv.item.TicketItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.time.LocalDate;

/**
 * Distributeur de tickets : on paie en pépites d'or (prix réglable) et on reçoit un ticket à son nom,
 * valable à partir d'aujourd'hui pour le nombre de jours choisi. Réglages avec l'outil de réglage
 * (nom de la soirée, prix, durée, et impression de tickets personnalisés).
 */
public class TicketMachineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public TicketMachineBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TicketMachineBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof com.cinematv.item.ConfigToolItem) {
            if (level.isClientSide) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.cinematv.client.ClientHooks.openTicketMachine(pos));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof TicketMachineBlockEntity m)) return InteractionResult.PASS;
        int price = m.price;
        int have = player.getInventory().countItem(Items.GOLD_NUGGET);
        if (!player.getAbilities().instabuild && have < price) {
            player.displayClientMessage(Component.literal("§eTicket " + (m.event.isEmpty() ? "" : "« " + m.event + " » ")
                    + ": " + price + " pépite(s) d'or, valable " + m.days + " jour(s). Il te manque " + (price - have) + " pépite(s)."), true);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 1f, 0.6f);
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild) {
            int left = price;
            var inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
                ItemStack s = inv.getItem(i);
                if (s.is(Items.GOLD_NUGGET)) {
                    int take = Math.min(left, s.getCount());
                    s.shrink(take);
                    left -= take;
                }
            }
        }
        LocalDate today = LocalDate.now();
        ItemStack ticket = TicketItem.make(CinemaTV.ENTRY_TICKET.get(), player.getName().getString(), m.event, today,
                today.plusDays(Math.max(1, m.days) - 1));
        if (!player.addItem(ticket)) player.drop(ticket, false);
        level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1f, 1.2f);
        player.displayClientMessage(Component.literal("§aTicket imprimé : valable jusqu'au "
                + today.plusDays(Math.max(1, m.days) - 1).format(TicketItem.FR)), true);
        return InteractionResult.CONSUME;
    }
}
