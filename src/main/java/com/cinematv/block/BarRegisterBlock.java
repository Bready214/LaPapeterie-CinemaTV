package com.cinematv.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Caisse enregistreuse du bar : clic droit pour commander et payer, outil de réglage pour les prix. */
public class BarRegisterBlock extends TicketMachineBlock {
    private static final VoxelShape SHAPE = Block.box(2, 0, 3, 14, 9, 13);

    public BarRegisterBlock(Properties props) {
        super(props);
    }

    @Override
    protected VoxelShape shape() {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BarRegisterBlockEntity(pos, state);
    }
}
