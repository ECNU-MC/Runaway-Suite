package org.ecnumc.runaway_items.blockentity;

import org.ecnumc.runaway_items.RunawayItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.ecnumc.runaway_items.block.ParcelLockerBlock;

public class LockerBlockEntity extends BaseContainerBlockEntity {
    public static final int SIZE = 27;
    private static final float OPEN_STEP = 0.1F;

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private float openness;
    private float previousOpenness;

    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            LockerBlockEntity.this.playSound(SoundEvents.IRON_DOOR_OPEN);
            LockerBlockEntity.this.updateBlockState(state, true);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            LockerBlockEntity.this.playSound(SoundEvents.IRON_DOOR_CLOSE);
            LockerBlockEntity.this.updateBlockState(state, false);
        }

        @Override
        protected void openerCountChanged(
                Level level, BlockPos pos, BlockState state, int previous, int current) {
        }

        @Override
        public boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == LockerBlockEntity.this;
        }
    };

    public LockerBlockEntity(BlockPos pos, BlockState state) {
        super(RunawayItems.LOCKER_BLOCK_ENTITY.get(), pos, state);
    }

    public boolean isDelivery() {
        return this.getBlockState().getBlock() instanceof ParcelLockerBlock locker && locker.isDelivery();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(
                this.isDelivery() ? "block.runaway_items.delivery_locker" : "block.runaway_items.pickup_locker");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return ChestMenu.threeRows(containerId, inventory, this);
    }

    @Override
    public void startOpen(ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter.incrementOpeners(
                    containerUser.getLivingEntity(),
                    this.getLevel(),
                    this.getBlockPos(),
                    this.getBlockState(),
                    containerUser.getContainerInteractionRange());
        }
    }

    @Override
    public void stopOpen(ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter.decrementOpeners(
                    containerUser.getLivingEntity(),
                    this.getLevel(),
                    this.getBlockPos(),
                    this.getBlockState());
        }
    }

    @Override
    public List<ContainerUser> getEntitiesWithContainerOpen() {
        return this.openersCounter.getEntitiesWithContainerOpen(this.getLevel(), this.getBlockPos());
    }

    public void recheckOpen() {
        if (!this.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    private void updateBlockState(BlockState state, boolean open) {
        this.getLevel().setBlockAndUpdate(this.getBlockPos(), state.setValue(org.ecnumc.runaway_items.block.ParcelLockerBlock.OPEN, open));
    }

    private void playSound(SoundEvent event) {
        Level level = this.getLevel();
        level.playSound(
                null,
                this.getBlockPos().getX() + 0.5D,
                this.getBlockPos().getY() + 0.5D,
                this.getBlockPos().getZ() + 0.5D,
                event,
                SoundSource.BLOCKS,
                1.0F,
                level.getRandom().nextFloat() * 0.1F + 0.9F);
    }

    public float getOpenness(float partialTick) {
        return Mth.lerp(partialTick, this.previousOpenness, this.openness);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, LockerBlockEntity locker) {
        locker.previousOpenness = locker.openness;
        float target = state.getValue(org.ecnumc.runaway_items.block.ParcelLockerBlock.OPEN) ? 1.0F : 0.0F;
        if (locker.openness < target) {
            locker.openness = Math.min(target, locker.openness + OPEN_STEP);
        } else if (locker.openness > target) {
            locker.openness = Math.max(target, locker.openness - OPEN_STEP);
        }
    }
}
