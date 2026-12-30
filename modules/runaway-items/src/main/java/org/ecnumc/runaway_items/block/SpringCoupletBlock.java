package org.ecnumc.runaway_items.block;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SpringCoupletBlock extends WaterloggedShapeBlock {
    // The source model is y=-16..32 and is translated upward by one block.
    // Its final footprint is 8 px wide, 1 px deep and 48 px tall.
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 0.0D, 12.0D, 48.0D, 1.0D);

    public SpringCoupletBlock(Properties properties) {
        super(properties, SHAPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        // Unlike the other directional blocks, a spring couplet faces in the
        // same horizontal direction as the placing player.
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(WATERLOGGED, fluidState.is(Fluids.WATER));
    }
}
