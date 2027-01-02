package org.ecnumc.runaway_items.register;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ecnumc.runaway_items.RunawayItems;
import org.ecnumc.runaway_items.common.block.*;

/**
 * 模组所有方块
 *
 * @author liudongyu
 */
public final class ModBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RunawayItems.MODID);

	public static final DeferredBlock<AdvertisementBoardBlock> ADBOARD_AMETHYST_BLOCK =
			BLOCKS.registerBlock("adboard_amethyst", AdvertisementBoardBlock::new, RunawayItemsBlockProperties::advertisementBoard);
	public static final DeferredBlock<AdvertisementBoardBlock> ADBOARD_HUHAYOU_BLOCK =
			BLOCKS.registerBlock("adboard_huhayou", AdvertisementBoardBlock::new, RunawayItemsBlockProperties::advertisementBoard);
	public static final DeferredBlock<PointMarkerBlock> EVACUATION_POINT_BLOCK =
			BLOCKS.registerBlock("evacuation_point", PointMarkerBlock::new, RunawayItemsBlockProperties::pointMarker);
	public static final DeferredBlock<PointMarkerBlock> TASK_POINT_BLOCK =
			BLOCKS.registerBlock("task_point", PointMarkerBlock::new, RunawayItemsBlockProperties::pointMarker);
	public static final DeferredBlock<HunterDoorBlock> HUNTER_DOOR_BLOCK =
			BLOCKS.registerBlock("hunter_door", HunterDoorBlock::new, RunawayItemsBlockProperties::hunterDoor);
	public static final DeferredBlock<SmallLanternBlock> SMALL_LANTERN_BLOCK =
			BLOCKS.registerBlock("small_lantern", SmallLanternBlock::new, RunawayItemsBlockProperties::lantern);
	public static final DeferredBlock<HangingDecorativeBlock> CHINAKNOT_BLOCK =
			BLOCKS.registerBlock("chinaknot", HangingDecorativeBlock::new, RunawayItemsBlockProperties::hangingDecoration);
	public static final DeferredBlock<HangingDecorativeBlock> BIANPAO_BLOCK =
			BLOCKS.registerBlock("bianpao", HangingDecorativeBlock::new, RunawayItemsBlockProperties::hangingDecoration);
	public static final DeferredBlock<MetalSignBlock> SIGN_RIGHT_BLOCK =
			BLOCKS.registerBlock("sign_right", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> SIGN_LEFT_BLOCK =
			BLOCKS.registerBlock("sign_left", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> SIGN_BACK_BLOCK =
			BLOCKS.registerBlock("sign_back", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> SIGN_FRONT_BLOCK =
			BLOCKS.registerBlock("sign_front", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<GiveupDeskBlock> GIVEUPDESK_BLOCK =
			BLOCKS.registerBlock("giveupdesk", GiveupDeskBlock::new, RunawayItemsBlockProperties::giveupDesk);
	public static final DeferredBlock<Block> LANTERN_BLOCK =
			BLOCKS.registerBlock("lantern", LanternBlock::new, RunawayItemsBlockProperties::lantern);
	public static final DeferredBlock<FireworkBlock> FIREWORK_BLOCK =
			BLOCKS.registerBlock("firework", FireworkBlock::new, RunawayItemsBlockProperties::firework);
	public static final DeferredBlock<SpringCoupletBlock> CHUNLIAN_BLOCK =
			BLOCKS.registerBlock("chunlian", SpringCoupletBlock::new, RunawayItemsBlockProperties::springCouplet);
	public static final DeferredBlock<RoadblockBlock> ROADBLOCK_BLOCK =
			BLOCKS.registerBlock("roadblock", RoadblockBlock::new, RunawayItemsBlockProperties::roadblock);
	public static final DeferredBlock<PackageBlock> PACKAGE_BLOCK =
			BLOCKS.registerBlock("package", PackageBlock::new, RunawayItemsBlockProperties::packageBlock);
	public static final DeferredBlock<LockerGateModelBlock> LOCKER_GATE_MODEL_BLOCK =
			BLOCKS.registerBlock("locker_gate_model", LockerGateModelBlock::new, RunawayItemsBlockProperties::lockerGateModel);
	public static final DeferredBlock<ParcelLockerBlock> DELIVERY_LOCKER_BLOCK =
			BLOCKS.registerBlock("delivery_locker", properties -> new ParcelLockerBlock(properties, true), RunawayItemsBlockProperties::locker);
	public static final DeferredBlock<ParcelLockerBlock> PICKUP_LOCKER_BLOCK =
			BLOCKS.registerBlock("pickup_locker", properties -> new ParcelLockerBlock(properties, false), RunawayItemsBlockProperties::locker);
	public static final DeferredBlock<MetalSignBlock> MYSTERY_SIGN_BLOCK =
			BLOCKS.registerBlock("mystery_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> TASK_SIGN_BLOCK =
			BLOCKS.registerBlock("task_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> ORIGIN_SIGN_BLOCK =
			BLOCKS.registerBlock("origin_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> HUNTER_SIGN_BLOCK =
			BLOCKS.registerBlock("hunter_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> GIVEUP_SIGN_BLOCK =
			BLOCKS.registerBlock("giveup_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<MetalSignBlock> EVACUATION_SIGN_BLOCK =
			BLOCKS.registerBlock("evacuation_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
	public static final DeferredBlock<Block> HUNTER_BLOCK =
			BLOCKS.registerSimpleBlock("hunter_block", RunawayItemsBlockProperties::hunterBlock);

	public static final DeferredBlock<FlagBlock> FLAG_BLOCK =
			ModBlocks.BLOCKS.registerBlock("flag", FlagBlock::new, FlagBlock::flagProperties);

	private ModBlocks() {
	}
}
