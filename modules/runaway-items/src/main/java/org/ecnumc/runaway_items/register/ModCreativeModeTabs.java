package org.ecnumc.runaway_items.register;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ecnumc.runaway_items.RunawayItems;

/**
 * 模组所有创造模式物品栏
 *
 * @author liudongyu
 */
public final class ModCreativeModeTabs {
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RunawayItems.MODID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RUNAWAY_ITEMS_TAB =
			CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.runaway_items"))
					.withTabsBefore(CreativeModeTabs.COMBAT)
					.icon(() -> ModItems.FLAG_ITEM.get().getDefaultInstance())
					.displayItems((_, output) -> ModItems.ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
					.build());
}
