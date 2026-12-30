package org.ecnumc.runaway_items.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PointMarkerBlock extends Block {
    // Bottom 3x3 footprint, one model pixel (1/16 block) tall.
    private static final VoxelShape COLLISION = Block.box(-16.0D, 0.0D, -16.0D, 32.0D, 1.0D, 32.0D);

    public PointMarkerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // Ray casting / block selection uses getShape, not getCollisionShape.
        return COLLISION;
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }
}
