package org.ecnumc.runaway_items.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlagBlock extends HorizontalFacingBlock {
    /**
     * One block wide/deep and three blocks tall: x/z 0..16, y 0..48 in model pixels.
     */
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 48.0D, 16.0D);

    public FlagBlock(Properties properties) {
        super(properties);
    }

    public static BlockBehaviour.Properties flagProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASS)
                // Vanilla banners call noCollision(), which also disables occlusion.
                // A collision box is required here, so disable occlusion explicitly instead.
                .noOcclusion()
                .strength(1.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava()
                // A vanilla banner is blocked by its block entity. This block has no block entity,
                // so set BLOCK explicitly to keep the same piston behaviour.
                .pushReaction(PushReaction.IMMOVEABLE);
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
