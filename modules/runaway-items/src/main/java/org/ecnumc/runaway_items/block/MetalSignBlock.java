package org.ecnumc.runaway_items.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MetalSignBlock extends WaterloggedShapeBlock {
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 32.0D, 16.0D);

    public MetalSignBlock(Properties properties) {
        super(properties, SHAPE);
    }
}
