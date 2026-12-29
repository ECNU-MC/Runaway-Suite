package org.ecnumc.runaway_items.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FireworkBlock extends Block {
    // Matches the supplied model: x/z 4..11, y 0..16.
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 11.0D, 16.0D, 11.0D);

    public FireworkBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.BlockGetter level,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.BlockGetter level,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        return SHAPE;
    }
}
