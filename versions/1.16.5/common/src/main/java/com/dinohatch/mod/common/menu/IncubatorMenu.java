package com.dinohatch.mod.common.menu;

import com.dinohatch.mod.DinoHatchConfig;
import com.dinohatch.mod.common.block.IncubatorBlockEntity;
import com.dinohatch.mod.common.registry.ModBlocks;
import com.dinohatch.mod.common.registry.ModItems;
import com.dinohatch.mod.common.registry.ModMenuTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.IntArray;
import net.minecraft.util.math.BlockPos;

public class IncubatorMenu extends Container {
    private final IInventory container;
    private final IIntArray data;
    private final BlockPos blockPos;

    public IncubatorMenu(int containerId, PlayerInventory playerInventory, BlockPos pos) {
        this(containerId, playerInventory, resolveContainer(playerInventory, pos), new IntArray(7), pos);
    }

    private static IInventory resolveContainer(PlayerInventory playerInventory, BlockPos pos) {
        TileEntity be = playerInventory.player.level.getBlockEntity(pos);
        if (be instanceof IInventory) {
            return (IInventory) be;
        }
        return new Inventory(3);
    }

    public IncubatorMenu(int containerId, PlayerInventory playerInventory, IncubatorBlockEntity entity, IIntArray data) {
        this(containerId, playerInventory, entity, data, entity.getBlockPos());
    }

    private IncubatorMenu(int containerId, PlayerInventory playerInventory, IInventory container, IIntArray data, BlockPos pos) {
        super(ModMenuTypes.INCUBATOR_MENU.get(), containerId);
        checkContainerSize(container, 3);
        checkContainerDataCount(data, 7);
        this.container = container;
        this.data = data;
        this.blockPos = pos;

        this.addSlot(new Slot(container, IncubatorBlockEntity.SLOT_EGG, 56, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() == ModItems.DORMANT_DRAGON_EGG.get();
            }
        });
        this.addSlot(new Slot(container, IncubatorBlockEntity.SLOT_FUEL, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return IncubatorBlockEntity.isValidFuel(stack);
            }
        });
        this.addSlot(new Slot(container, IncubatorBlockEntity.SLOT_OUTPUT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    public int getProgress() {
        return (data.get(0) & 0xFFFF) | ((data.get(1) & 0xFFFF) << 16);
    }

    public int getMaxProgress() {
        int max = (data.get(2) & 0xFFFF) | ((data.get(3) & 0xFFFF) << 16);
        return Math.max(1, max);
    }

    public int getBurnTime() {
        return data.get(4);
    }

    public int getMaxBurnTime() {
        return Math.max(1, data.get(5));
    }

    public boolean isAmberActive() {
        return data.get(6) != 0;
    }

    public int getRemainingSeconds() {
        int remainingTicks = Math.max(0, getMaxProgress() - getProgress());
        double speed = isAmberActive() ? DinoHatchConfig.AMBER_SPEED_MULTIPLIER.get() : 1.0D;
        return (int) Math.ceil(remainingTicks / (20.0D * speed));
    }

    public int getScaledProgress(int width) {
        long progress = getProgress();
        long max = getMaxProgress();
        return progress > 0 ? (int) Math.min(width, (progress * width) / max) : 0;
    }

    public int getScaledFuel(int height) {
        int burn = getBurnTime();
        int max = getMaxBurnTime();
        return burn > 0 ? (int) Math.ceil((double) burn * height / max) : 0;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();
            if (index < 3) {
                if (!this.moveItemStackTo(stackInSlot, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.getSlot(0).mayPlace(stackInSlot)) {
                    if (!this.moveItemStackTo(stackInSlot, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.getSlot(1).mayPlace(stackInSlot)) {
                    if (!this.moveItemStackTo(stackInSlot, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < 30) {
                    if (!this.moveItemStackTo(stackInSlot, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stackInSlot, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return stillValid(IWorldPosCallable.create(player.level, blockPos),
                player, ModBlocks.INCUBATOR.get());
    }

    private void addPlayerInventory(PlayerInventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(PlayerInventory playerInventory) {
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }
}
