package org.ecnumc.runaway_items.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 灯笼方块
 *
 * @author liudongyu
 */
public class LanternBlock extends Block {
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(5.5D, 0.0D, 5.5D, 10.5D, 6.0D, 10.5D),
			Block.box(1.5D, 6.0D, 1.5D, 14.5D, 15.0D, 14.5D),
			Block.box(5.5D, 15.0D, 5.5D, 10.5D, 16.0D, 10.5D)
	);

	public LanternBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
