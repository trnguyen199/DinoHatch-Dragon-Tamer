package com.dinohatch.mod.common.menu;

import com.dinohatch.mod.common.block.FeedingTroughBlockEntity;
import com.dinohatch.mod.common.registry.ModBlocks;
import com.dinohatch.mod.common.registry.ModMenuTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.math.BlockPos;

public class FeedingTroughMenu extends Container {
    private final BlockPos blockPos;

    public FeedingTroughMenu(int containerId, PlayerInventory playerInventory, BlockPos pos) {
        this(containerId, playerInventory, resolveContainer(playerInventory, pos), pos);
    }

    private static IInventory resolveContainer(PlayerInventory playerInventory, BlockPos pos) {
        TileEntity be = playerInventory.player.level.getBlockEntity(pos);
        if (be instanceof IInventory) {
            return (IInventory) be;
        }
        return new Inventory(9);
    }

    public FeedingTroughMenu(int containerId, PlayerInventory playerInventory, FeedingTroughBlockEntity entity) {
        this(containerId, playerInventory, entity, entity.getBlockPos());
    }

    private FeedingTroughMenu(int containerId, PlayerInventory playerInventory, IInventory container, BlockPos pos) {
        super(ModMenuTypes.FEEDING_TROUGH_MENU.get(), containerId);
        checkContainerSize(container, 9);
        this.blockPos = pos;

        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(container, col, 8 + col * 18, 20));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 51 + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 109));
        }
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 9) {
                if (!this.moveItemStackTo(stack, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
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
                player, ModBlocks.FEEDING_TROUGH.get());
    }
}
