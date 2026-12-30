package org.ecnumc.runaway_items.register;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ecnumc.runaway_items.RunawayItems;
import org.ecnumc.runaway_items.common.block.entity.LockerBlockEntity;

/**
 * 模组所有方块实体
 *
 * @author liudongyu
 */
public final class ModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RunawayItems.MODID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LockerBlockEntity>> LOCKER_BLOCK_ENTITY =
			BLOCK_ENTITIES.register("locker", () -> new BlockEntityType<>(
					LockerBlockEntity::new,
					ModBlocks.PICKUP_LOCKER_BLOCK.get(),
					ModBlocks.DELIVERY_LOCKER_BLOCK.get()
			));

	private ModBlockEntities() {
	}
}
