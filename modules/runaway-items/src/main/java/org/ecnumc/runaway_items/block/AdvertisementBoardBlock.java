package org.ecnumc.runaway_items.block;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AdvertisementBoardBlock extends HorizontalFacingBlock {
    // Three blocks wide (one to either side of the origin cell), one deep, one tall.
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(
            net.minecraft.world.level.block.Block.box(-16.0D, 0.0D, 0.0D, 32.0D, 16.0D, 16.0D));

    public AdvertisementBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }
}
