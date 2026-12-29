package org.ecnumc.runaway_items;

import org.ecnumc.runaway_items.block.AdvertisementBoardBlock;
import org.ecnumc.runaway_items.block.FlagBlock;
import org.ecnumc.runaway_items.block.FireworkBlock;
import org.ecnumc.runaway_items.block.GiveupDeskBlock;
import org.ecnumc.runaway_items.block.HangingDecorativeBlock;
import org.ecnumc.runaway_items.block.HunterDoorBlock;
import org.ecnumc.runaway_items.block.LockerGateModelBlock;
import org.ecnumc.runaway_items.block.MetalSignBlock;
import org.ecnumc.runaway_items.block.ParcelLockerBlock;
import org.ecnumc.runaway_items.block.PointMarkerBlock;
import org.ecnumc.runaway_items.block.RoadblockBlock;
import org.ecnumc.runaway_items.block.RunawayItemsBlockProperties;
import org.ecnumc.runaway_items.block.SmallLanternBlock;
import org.ecnumc.runaway_items.block.SpringCoupletBlock;
import org.ecnumc.runaway_items.blockentity.LockerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(RunawayItems.MODID)
public class RunawayItems {
    public static final String MODID = "runaway_items";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<FlagBlock> FLAG_BLOCK =
            BLOCKS.registerBlock("flag", FlagBlock::new, FlagBlock::flagProperties);
    public static final DeferredItem<BlockItem> FLAG_ITEM =
            ITEMS.registerSimpleBlockItem("flag", FLAG_BLOCK);

    public static final DeferredBlock<MetalSignBlock> EVACUATION_SIGN_BLOCK =
            BLOCKS.registerBlock("evacuation_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> GIVEUP_SIGN_BLOCK =
            BLOCKS.registerBlock("giveup_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> HUNTER_SIGN_BLOCK =
            BLOCKS.registerBlock("hunter_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> ORIGIN_SIGN_BLOCK =
            BLOCKS.registerBlock("origin_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> TASK_SIGN_BLOCK =
            BLOCKS.registerBlock("task_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> MYSTERY_SIGN_BLOCK =
            BLOCKS.registerBlock("mystery_sign", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<ParcelLockerBlock> PICKUP_LOCKER_BLOCK =
            BLOCKS.registerBlock("pickup_locker", properties -> new ParcelLockerBlock(properties, false), RunawayItemsBlockProperties::locker);
    public static final DeferredBlock<ParcelLockerBlock> DELIVERY_LOCKER_BLOCK =
            BLOCKS.registerBlock("delivery_locker", properties -> new ParcelLockerBlock(properties, true), RunawayItemsBlockProperties::locker);
    public static final DeferredBlock<LockerGateModelBlock> LOCKER_GATE_MODEL_BLOCK =
            BLOCKS.registerBlock("locker_gate_model", LockerGateModelBlock::new, RunawayItemsBlockProperties::lockerGateModel);
    public static final DeferredBlock<Block> PACKAGE_BLOCK =
            BLOCKS.registerSimpleBlock("package", RunawayItemsBlockProperties::packageBlock);
    public static final DeferredBlock<RoadblockBlock> ROADBLOCK_BLOCK =
            BLOCKS.registerBlock("roadblock", RoadblockBlock::new, RunawayItemsBlockProperties::roadblock);
    public static final DeferredBlock<SpringCoupletBlock> CHUNLIAN_BLOCK =
            BLOCKS.registerBlock("chunlian", SpringCoupletBlock::new, RunawayItemsBlockProperties::springCouplet);
    public static final DeferredBlock<FireworkBlock> FIREWORK_BLOCK =
            BLOCKS.registerBlock("firework", FireworkBlock::new, RunawayItemsBlockProperties::firework);
    public static final DeferredBlock<Block> LANTERN_BLOCK =
            BLOCKS.registerSimpleBlock("lantern", RunawayItemsBlockProperties::lantern);
    public static final DeferredBlock<GiveupDeskBlock> GIVEUPDESK_BLOCK =
            BLOCKS.registerBlock("giveupdesk", GiveupDeskBlock::new, RunawayItemsBlockProperties::giveupDesk);
    public static final DeferredBlock<MetalSignBlock> SIGN_FRONT_BLOCK =
            BLOCKS.registerBlock("sign_front", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> SIGN_BACK_BLOCK =
            BLOCKS.registerBlock("sign_back", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> SIGN_LEFT_BLOCK =
            BLOCKS.registerBlock("sign_left", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<MetalSignBlock> SIGN_RIGHT_BLOCK =
            BLOCKS.registerBlock("sign_right", MetalSignBlock::new, RunawayItemsBlockProperties::metalSign);
    public static final DeferredBlock<HangingDecorativeBlock> BIANPAO_BLOCK =
            BLOCKS.registerBlock("bianpao", HangingDecorativeBlock::new, RunawayItemsBlockProperties::hangingDecoration);
    public static final DeferredBlock<HangingDecorativeBlock> CHINAKNOT_BLOCK =
            BLOCKS.registerBlock("chinaknot", HangingDecorativeBlock::new, RunawayItemsBlockProperties::hangingDecoration);
    public static final DeferredBlock<SmallLanternBlock> SMALL_LANTERN_BLOCK =
            BLOCKS.registerBlock("small_lantern", SmallLanternBlock::new, RunawayItemsBlockProperties::lantern);
    public static final DeferredBlock<HunterDoorBlock> HUNTER_DOOR_BLOCK =
            BLOCKS.registerBlock("hunter_door", HunterDoorBlock::new, RunawayItemsBlockProperties::hunterDoor);
    public static final DeferredBlock<PointMarkerBlock> TASK_POINT_BLOCK =
            BLOCKS.registerBlock("task_point", PointMarkerBlock::new, RunawayItemsBlockProperties::pointMarker);
    public static final DeferredBlock<PointMarkerBlock> EVACUATION_POINT_BLOCK =
            BLOCKS.registerBlock("evacuation_point", PointMarkerBlock::new, RunawayItemsBlockProperties::pointMarker);
    public static final DeferredBlock<AdvertisementBoardBlock> ADBOARD_HUHAYOU_BLOCK =
            BLOCKS.registerBlock("adboard_huhayou", AdvertisementBoardBlock::new, RunawayItemsBlockProperties::advertisementBoard);
    public static final DeferredBlock<AdvertisementBoardBlock> ADBOARD_AMETHYST_BLOCK =
            BLOCKS.registerBlock("adboard_amethyst", AdvertisementBoardBlock::new, RunawayItemsBlockProperties::advertisementBoard);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LockerBlockEntity>> LOCKER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register(
                    "locker",
                    () -> new BlockEntityType<>(
                            LockerBlockEntity::new,
                            PICKUP_LOCKER_BLOCK.get(),
                            DELIVERY_LOCKER_BLOCK.get()));

    public static final DeferredItem<BlockItem> EVACUATION_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("evacuation_sign", EVACUATION_SIGN_BLOCK);
    public static final DeferredItem<BlockItem> GIVEUP_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("giveup_sign", GIVEUP_SIGN_BLOCK);
    public static final DeferredItem<BlockItem> HUNTER_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("hunter_sign", HUNTER_SIGN_BLOCK);
    public static final DeferredItem<BlockItem> ORIGIN_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("origin_sign", ORIGIN_SIGN_BLOCK);
    public static final DeferredItem<BlockItem> TASK_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("task_sign", TASK_SIGN_BLOCK);
    public static final DeferredItem<BlockItem> MYSTERY_SIGN_ITEM =
            ITEMS.registerSimpleBlockItem("mystery_sign", MYSTERY_SIGN_BLOCK);
    public static final DeferredItem<BlockItem> PICKUP_LOCKER_ITEM =
            ITEMS.registerSimpleBlockItem("pickup_locker", PICKUP_LOCKER_BLOCK);
    public static final DeferredItem<BlockItem> DELIVERY_LOCKER_ITEM =
            ITEMS.registerSimpleBlockItem("delivery_locker", DELIVERY_LOCKER_BLOCK);
    public static final DeferredItem<BlockItem> PACKAGE_ITEM =
            ITEMS.registerSimpleBlockItem("package", PACKAGE_BLOCK);
    public static final DeferredItem<BlockItem> ROADBLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("roadblock", ROADBLOCK_BLOCK);
    public static final DeferredItem<BlockItem> CHUNLIAN_ITEM =
            ITEMS.registerSimpleBlockItem("chunlian", CHUNLIAN_BLOCK);
    public static final DeferredItem<BlockItem> FIREWORK_ITEM =
            ITEMS.registerSimpleBlockItem("firework", FIREWORK_BLOCK);
    public static final DeferredItem<BlockItem> LANTERN_ITEM =
            ITEMS.registerSimpleBlockItem("lantern", LANTERN_BLOCK);
    public static final DeferredItem<BlockItem> GIVEUPDESK_ITEM =
            ITEMS.registerSimpleBlockItem("giveupdesk", GIVEUPDESK_BLOCK);
    public static final DeferredItem<BlockItem> SIGN_FRONT_ITEM =
            ITEMS.registerSimpleBlockItem("sign_front", SIGN_FRONT_BLOCK);
    public static final DeferredItem<BlockItem> SIGN_BACK_ITEM =
            ITEMS.registerSimpleBlockItem("sign_back", SIGN_BACK_BLOCK);
    public static final DeferredItem<BlockItem> SIGN_LEFT_ITEM =
            ITEMS.registerSimpleBlockItem("sign_left", SIGN_LEFT_BLOCK);
    public static final DeferredItem<BlockItem> SIGN_RIGHT_ITEM =
            ITEMS.registerSimpleBlockItem("sign_right", SIGN_RIGHT_BLOCK);
    public static final DeferredItem<BlockItem> BIANPAO_ITEM =
            ITEMS.registerSimpleBlockItem("bianpao", BIANPAO_BLOCK);
    public static final DeferredItem<BlockItem> CHINAKNOT_ITEM =
            ITEMS.registerSimpleBlockItem("chinaknot", CHINAKNOT_BLOCK);
    public static final DeferredItem<BlockItem> SMALL_LANTERN_ITEM =
            ITEMS.registerSimpleBlockItem("small_lantern", SMALL_LANTERN_BLOCK);
    public static final DeferredItem<BlockItem> HUNTER_DOOR_ITEM =
            ITEMS.registerSimpleBlockItem("hunter_door", HUNTER_DOOR_BLOCK);
    public static final DeferredItem<BlockItem> TASK_POINT_ITEM =
            ITEMS.registerSimpleBlockItem("task_point", TASK_POINT_BLOCK);
    public static final DeferredItem<BlockItem> EVACUATION_POINT_ITEM =
            ITEMS.registerSimpleBlockItem("evacuation_point", EVACUATION_POINT_BLOCK);
    public static final DeferredItem<BlockItem> ADBOARD_HUHAYOU_ITEM =
            ITEMS.registerSimpleBlockItem("adboard_huhayou", ADBOARD_HUHAYOU_BLOCK);
    public static final DeferredItem<BlockItem> ADBOARD_AMETHYST_ITEM =
            ITEMS.registerSimpleBlockItem("adboard_amethyst", ADBOARD_AMETHYST_BLOCK);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RUNAWAY_ITEMS_TAB =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.runaway_items"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> FLAG_ITEM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(FLAG_ITEM.get());
                        output.accept(EVACUATION_SIGN_ITEM.get());
                        output.accept(GIVEUP_SIGN_ITEM.get());
                        output.accept(HUNTER_SIGN_ITEM.get());
                        output.accept(ORIGIN_SIGN_ITEM.get());
                        output.accept(TASK_SIGN_ITEM.get());
                        output.accept(MYSTERY_SIGN_ITEM.get());
                        output.accept(PICKUP_LOCKER_ITEM.get());
                        output.accept(DELIVERY_LOCKER_ITEM.get());
                        output.accept(PACKAGE_ITEM.get());
                        output.accept(ROADBLOCK_ITEM.get());
                        output.accept(CHUNLIAN_ITEM.get());
                        output.accept(FIREWORK_ITEM.get());
                        output.accept(LANTERN_ITEM.get());
                        output.accept(GIVEUPDESK_ITEM.get());
                        output.accept(SIGN_FRONT_ITEM.get());
                        output.accept(SIGN_BACK_ITEM.get());
                        output.accept(SIGN_LEFT_ITEM.get());
                        output.accept(SIGN_RIGHT_ITEM.get());
                        output.accept(BIANPAO_ITEM.get());
                        output.accept(CHINAKNOT_ITEM.get());
                        output.accept(SMALL_LANTERN_ITEM.get());
                        output.accept(HUNTER_DOOR_ITEM.get());
                        output.accept(TASK_POINT_ITEM.get());
                        output.accept(EVACUATION_POINT_ITEM.get());
                        output.accept(ADBOARD_HUHAYOU_ITEM.get());
                        output.accept(ADBOARD_AMETHYST_ITEM.get());
                    })
                    .build());

    public RunawayItems(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
