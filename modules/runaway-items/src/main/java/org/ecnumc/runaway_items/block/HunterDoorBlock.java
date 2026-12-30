package org.ecnumc.runaway_items.block;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class HunterDoorBlock extends DoorBlock {
    public HunterDoorBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }
}
