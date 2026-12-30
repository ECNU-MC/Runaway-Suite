package org.ecnumc.runaway_items;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.ecnumc.runaway_items.register.ModBlockEntities;
import org.ecnumc.runaway_items.register.ModBlocks;
import org.ecnumc.runaway_items.register.ModCreativeModeTabs;
import org.ecnumc.runaway_items.register.ModItems;

/**
 * Runaway Suite 物品模块的模组入口。
 *
 * @author liudongyu
 */
@Mod(RunawayItems.MODID)
public class RunawayItems {
	public static final String MODID = "runaway_items";

	/**
	 * 子模块主入口
	 * @param modEventBus 模组事件总线
	 */
	public RunawayItems(IEventBus modEventBus) {
		ModBlocks.BLOCKS.register(modEventBus);
		ModItems.ITEMS.register(modEventBus);
		ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
		ModCreativeModeTabs.CREATIVE_MODE_TABS.register(modEventBus);
	}
}
