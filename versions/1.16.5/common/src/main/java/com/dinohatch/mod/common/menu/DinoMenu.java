package com.dinohatch.mod.common.menu;

import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.registry.ModItems;
import com.dinohatch.mod.common.registry.ModMenuTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;

public class DinoMenu extends Container {
    private final BaseDinoEntity dino;
    private final IInventory dinoInventory;

    public DinoMenu(int containerId, PlayerInventory playerInventory, int entityId) {
        this(containerId, playerInventory, resolveDino(playerInventory, entityId));
    }

    private static BaseDinoEntity resolveDino(PlayerInventory playerInventory, int entityId) {
        Entity entity = playerInventory.player.level.getEntity(entityId);
        if (entity instanceof BaseDinoEntity) {
            return (BaseDinoEntity) entity;
        }
        throw new IllegalStateException("Dino entity not found for id: " + entityId);
    }

    public DinoMenu(int containerId, PlayerInventory playerInventory, BaseDinoEntity dino) {
        super(ModMenuTypes.DINO_MENU.get(), containerId);
        this.dino = dino;
        this.dinoInventory = dino.getInventory();
        dinoInventory.startOpen(playerInventory.player);

        // Slot 0: Prehistoric Saddle
        this.addSlot(new Slot(dinoInventory, BaseDinoEntity.SLOT_SADDLE, 198, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() == ModItems.PREHISTORIC_SADDLE.get() && dino.getGrowthStage().canMount();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Slot 1: Prehistoric Armor
        this.addSlot(new Slot(dinoInventory, BaseDinoEntity.SLOT_ARMOR, 220, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() == ModItems.PREHISTORIC_ARMOR.get();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Slots 2..16: Cargo slots (Quetzalcoatlus 5x3)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                int slotIdx = 2 + row * 5 + col;
                this.addSlot(new Slot(dinoInventory, slotIdx, 196 + col * 18, 68 + row * 18) {
                    @Override
                    public boolean isActive() {
                        return dino.getSpecies().hasCargoInventory();
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return dino.getSpecies().hasCargoInventory();
                    }
                });
            }
        }

        // Player Inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 67 + col * 18, 138 + row * 18));
            }
        }

        // Player Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 67 + col * 18, 196));
        }
    }

    public BaseDinoEntity getDino() {
        return dino;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            int containerSize = BaseDinoEntity.TOTAL_SLOTS;
            if (index < containerSize) {
                if (!this.moveItemStackTo(stack, containerSize, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.getSlot(0).mayPlace(stack) && !this.getSlot(0).hasItem()) {
                    if (!this.moveItemStackTo(stack, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.getSlot(1).mayPlace(stack) && !this.getSlot(1).hasItem()) {
                    if (!this.moveItemStackTo(stack, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (dino.getSpecies().hasCargoInventory()) {
                    if (!this.moveItemStackTo(stack, 2, containerSize, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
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
        return dino.isAlive() && dino.distanceTo(player) < 8.0F && dino.isOwnedBy(player);
    }

    @Override
    public void removed(PlayerEntity player) {
        super.removed(player);
        dinoInventory.stopOpen(player);
    }
}
