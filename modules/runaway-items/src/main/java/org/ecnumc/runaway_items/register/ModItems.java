package org.ecnumc.runaway_items.register;

import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ecnumc.runaway_items.RunawayItems;

/**
 * 模组所有物品
 *
 * @author liudongyu
 */
public final class ModItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RunawayItems.MODID);

	public static final DeferredItem<BlockItem> FLAG_ITEM =
			ITEMS.registerSimpleBlockItem("flag", ModBlocks.FLAG_BLOCK);
	public static final DeferredItem<BlockItem> ADBOARD_AMETHYST_ITEM =
            ITEMS.registerSimpleBlockItem("adboard_amethyst", ModBlocks.ADBOARD_AMETHYST_BLOCK);
	public static final DeferredItem<BlockItem> ADBOARD_HUHAYOU_ITEM =
            ITEMS.registerSimpleBlockItem("adboard_huhayou", ModBlocks.ADBOARD_HUHAYOU_BLOCK);
	public static final DeferredItem<BlockItem> EVACUATION_POINT_ITEM =
            ITEMS.registerSimpleBlockItem("evacuation_point", ModBlocks.EVACUATION_POINT_BLOCK);
	public static final DeferredItem<BlockItem> TASK_POINT_ITEM =
            ITEMS.registerSimpleBlockItem("task_point", ModBlocks.TASK_POINT_BLOCK);
	public static final DeferredItem<BlockItem> HUNTER_DOOR_ITEM =
            ITEMS.registerSimpleBlockItem("hunter_door", ModBlocks.HUNTER_DOOR_BLOCK);
	public static final DeferredItem<BlockItem> SMALL_LANTERN_ITEM =
            ITEMS.registerSimpleBlockItem("small_lantern", ModBlocks.SMALL_LANTERN_BLOCK);
	public static final DeferredItem<BlockItem> CHINAKNOT_ITEM =
            ITEMS.registerSimpleBlockItem("chinaknot", ModBlocks.CHINAKNOT_BLOCK);
	public static final DeferredItem<BlockItem> BIANPAO_ITEM =
            ITEMS.registerSimpleBlockItem("bianpao", ModBlocks.BIANPAO_BLOCK);
	public static final DeferredItem<BlockItem> SIGN_RIGHT_ITEM =
            ITEMS.registerSimpleBlockItem("sign_right", ModBlocks.SIGN_RIGHT_BLOCK);
	public static final DeferredItem<BlockItem> SIGN_LEFT_ITEM =
            ITEMS.registerSimpleBlockItem("sign_left", ModBlocks.SIGN_LEFT_BLOCK);
	public static final DeferredItem<BlockItem> SIGN_BACK_ITEM =
            ITEMS.registerSimpleBlockItem("sign_back", ModBlocks.SIGN_BACK_BLOCK);
	public static final DeferredItem<BlockItem> SIGN_FRONT_ITEM =
            ITEMS.registerSimpleBlockItem("sign_front", ModBlocks.SIGN_FRONT_BLOCK);
	public static final DeferredItem<BlockItem> GIVEUPDESK_ITEM =
            ITEMS.registerSimpleBlockItem("giveupdesk", ModBlocks.GIVEUPDESK_BLOCK);
	public static final DeferredItem<BlockItem> LANTERN_ITEM =
            ITEMS.registerSimpleBlockItem("lantern", ModBlocks.LANTERN_BLOCK);
	public static final DeferredItem<BlockItem> FIREWORK_ITEM =
            ITEMS.registerSimpleBlockItem("firework", ModBlocks.FIREWORK_BLOCK);
	public static final DeferredItem<BlockItem> CHUNLIAN_ITEM =
            ITEMS.registerSimpleBlockItem("chunlian", ModBlocks.CHUNLIAN_BLOCK);
	public static final DeferredItem<BlockItem> ROADBLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("roadblock", ModBlocks.ROADBLOCK_BLOCK);
	public static final DeferredItem<BlockItem> PACKAGE_ITEM =
            ITEMS.registerSimpleBlockItem("package", ModBlocks.PACKAGE_BLOCK);
	public static final DeferredItem<BlockItem> DELIVERY_LOCKER_ITEM =
            ITEMS.registerSimpleBlockItem("delivery_locker", ModBlocks.DELIVERY_LOCKER_BLOCK);
	public static final DeferredItem<BlockItem> PICKUP_LOCKER_ITEM =
            ITEMS.registerSimpleBlockItem("pickup_locker", ModBlocks.PICKUP_LOCKER_BLOCK);
	public static final DeferredItem<BlockItem> MYSTERY_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("mystery_sign", ModBlocks.MYSTERY_SIGN_BLOCK);
	public static final DeferredItem<BlockItem> TASK_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("task_sign", ModBlocks.TASK_SIGN_BLOCK);
	public static final DeferredItem<BlockItem> ORIGIN_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("origin_sign", ModBlocks.ORIGIN_SIGN_BLOCK);
	public static final DeferredItem<BlockItem> HUNTER_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("hunter_sign", ModBlocks.HUNTER_SIGN_BLOCK);
	public static final DeferredItem<BlockItem> GIVEUP_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("giveup_sign", ModBlocks.GIVEUP_SIGN_BLOCK);
	public static final DeferredItem<BlockItem> EVACUATION_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("evacuation_sign", ModBlocks.EVACUATION_SIGN_BLOCK);
	public static final DeferredItem<BlockItem> HUNTER_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("hunter_block", ModBlocks.HUNTER_BLOCK);

	private ModItems() {
	}
}
