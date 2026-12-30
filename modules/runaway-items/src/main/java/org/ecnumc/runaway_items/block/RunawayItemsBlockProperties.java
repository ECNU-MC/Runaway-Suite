package org.ecnumc.runaway_items.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class RunawayItemsBlockProperties {
    private RunawayItemsBlockProperties() {
    }

    public static BlockBehaviour.Properties metalSign() {
        // Vanilla iron bars, minus their collision handling.
        return BlockBehaviour.Properties.of()
                .requiresCorrectToolForDrops()
                .strength(5.0F, 6.0F)
                .sound(SoundType.IRON)
                .noOcclusion();
    }

    public static BlockBehaviour.Properties locker() {
        // Vanilla barrel. Barrels are immovable because of their block entity;
        // lockers have no block entity, so the reaction is set explicitly.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.5F)
                .sound(SoundType.WOOD)
                .ignitedByLava()
                // The locker artwork is not a full cube even though its
                // collision box is. Do not let it cull neighbouring faces.
                .noOcclusion()
                .pushReaction(PushReaction.IMMOVEABLE);
    }

    public static BlockBehaviour.Properties packageBlock() {
        // Fixed-axis equivalent of vanilla oak log properties.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PODZOL)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .ignitedByLava();
    }

    public static BlockBehaviour.Properties roadblock() {
        // Vanilla oak fence.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    public static BlockBehaviour.Properties springCouplet() {
        // Vanilla oak standing sign properties, without its block entity.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASS)
                .noOcclusion()
                .strength(1.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava()
                .pushReaction(PushReaction.IMMOVEABLE);
    }

    public static BlockBehaviour.Properties firework() {
        // Vanilla TNT properties. The block is decorative and does not ignite.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.FIRE)
                .instabreak()
                .sound(SoundType.GRASS)
                .noOcclusion()
                .ignitedByLava()
                .isRedstoneConductor(RunawayItemsBlockProperties::never);
    }

    public static BlockBehaviour.Properties lantern() {
        // Vanilla glowstone properties with light level 10 and redstone-lamp sound.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND)
                .instrument(NoteBlockInstrument.PLING)
                .strength(0.3F)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .lightLevel(state -> 10)
                .isRedstoneConductor(RunawayItemsBlockProperties::never);
    }

    public static BlockBehaviour.Properties giveupDesk() {
        // Vanilla lectern properties. It has no block entity here, so the
        // immovable piston reaction is set explicitly.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.5F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .ignitedByLava()
                .pushReaction(PushReaction.IMMOVEABLE);
    }

    public static BlockBehaviour.Properties hangingDecoration() {
        // Vanilla end-rod material properties, but intentionally unlit and
        // without any collision shape.
        return BlockBehaviour.Properties.of()
                .forceSolidOff()
                .instabreak()
                .sound(SoundType.WOOD)
                .noCollision()
                .noOcclusion();
    }

    public static BlockBehaviour.Properties pointMarker() {
        // Redstone-lamp hardness/resistance/sound; non-solid visual marker.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.TERRACOTTA_ORANGE)
                .strength(0.3F)
                .sound(SoundType.GLASS)
                .noCollision()
                .noOcclusion();
    }

    public static BlockBehaviour.Properties hunterDoor() {
        // Vanilla iron door properties. DoorBlock supplies the iron sound set.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED);
    }

    public static BlockBehaviour.Properties advertisementBoard() {
        // Vanilla oak planks.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    public static BlockBehaviour.Properties lockerGateModel() {
        // Internal, item-less model holder used only by LockerRenderer.
        return BlockBehaviour.Properties.of()
                .noCollision()
                .noOcclusion()
                .strength(-1.0F, 3600000.0F)
                .pushReaction(PushReaction.IMMOVEABLE);
    }

    private static boolean never(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }
}
