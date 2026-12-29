package org.ecnumc.runaway_items.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Item-less technical block. Its blockstate maps the delivery flag to the two
 * locker gate models so LockerRenderer can resolve them through Minecraft's
 * normal baked-model pipeline.
 */
public class LockerGateModelBlock extends Block {
    public static final BooleanProperty DELIVERY = BooleanProperty.create("delivery");

    public LockerGateModelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(DELIVERY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DELIVERY);
    }
}
