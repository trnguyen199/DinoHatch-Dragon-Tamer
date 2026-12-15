package com.dinohatch.mod.common.block;

import com.dinohatch.mod.DinoHatchConfig;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.common.menu.IncubatorMenu;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModDataComponents;
import com.dinohatch.mod.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class IncubatorBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    public static final int SLOT_EGG = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUTPUT = 2;

    private static final int[] SLOTS_TOP = new int[]{SLOT_EGG};
    private static final int[] SLOTS_SIDE = new int[]{SLOT_FUEL};
    private static final int[] SLOTS_BOTTOM = new int[]{SLOT_OUTPUT};

    private NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);

    private int progressScaled = 0;
    private int burnTime = 0;
    private int maxBurnTime = 0;
    private boolean amberActive = false;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int progressTicks = progressScaled / 100;
            int maxProgressTicks = getMaxProgressTicks();
            return switch (index) {
                case 0 -> progressTicks & 0xFFFF;
                case 1 -> (progressTicks >>> 16) & 0xFFFF;
                case 2 -> maxProgressTicks & 0xFFFF;
                case 3 -> (maxProgressTicks >>> 16) & 0xFFFF;
                case 4 -> burnTime;
                case 5 -> maxBurnTime;
                case 6 -> amberActive ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            int masked = value & 0xFFFF;
            switch (index) {
                case 0 -> {
                    int high = (progressScaled / 100) & 0xFFFF0000;
                    progressScaled = (high | masked) * 100;
                }
                case 1 -> {
                    int low = (progressScaled / 100) & 0xFFFF;
                    progressScaled = ((masked << 16) | low) * 100;
                }
                case 4 -> burnTime = value;
                case 5 -> maxBurnTime = value;
                case 6 -> amberActive = value != 0;
            }
        }

        @Override
        public int getCount() {
            return 7;
        }
    };

    public IncubatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INCUBATOR.get(), pos, state);
    }

    public ContainerData getContainerData() {
        return data;
    }

    public void setProgressTicks(int ticks) {
        this.progressScaled = Math.max(0, ticks) * 100;
        setChanged();
    }

    public static boolean isValidFuel(ItemStack stack) {
        return stack.is(ModItems.AMBER_SHARD.get())
                || stack.is(Items.COAL)
                || stack.is(Items.CHARCOAL)
                || stack.is(Items.BLAZE_POWDER);
    }

    private int getFuelDuration(ItemStack stack) {
        if (stack.is(ModItems.AMBER_SHARD.get())) return 3200;
        if (stack.is(Items.BLAZE_POWDER)) return 2400;
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
        return 0;
    }

    public int getMaxProgressTicks() {
        int base = DinoHatchConfig.INCUBATION_TICKS.get();
        ItemStack egg = getItem(SLOT_EGG);
        if (!egg.isEmpty() && egg.is(ModItems.DORMANT_DRAGON_EGG.get())) {
            DinoEggData eggData = DormantEggItem.getEggData(egg);
            return Math.max(100, Math.round(base * eggData.species().getIncubationMultiplier()));
        }
        return base;
    }

    public ItemStack getDisplayedEgg() {
        ItemStack input = getItem(SLOT_EGG);
        if (!input.isEmpty()) return input;
        return getItem(SLOT_OUTPUT);
    }

    public boolean isIncubating() {
        return burnTime > 0 && canIncubate();
    }

    private boolean canIncubate() {
        ItemStack egg = getItem(SLOT_EGG);
        ItemStack output = getItem(SLOT_OUTPUT);
        return !egg.isEmpty() && egg.is(ModItems.DORMANT_DRAGON_EGG.get()) && output.isEmpty();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IncubatorBlockEntity be) {
        boolean wasLit = state.getValue(IncubatorBlock.LIT);
        boolean dirty = false;

        if (be.burnTime > 0) {
            be.burnTime--;
            dirty = true;
            if (be.burnTime == 0) {
                be.amberActive = false;
            }
        }

        boolean hasEgg = be.canIncubate();
        if (hasEgg) {
            if (be.burnTime <= 0) {
                ItemStack fuel = be.getItem(SLOT_FUEL);
                int duration = be.getFuelDuration(fuel);
                if (duration > 0) {
                    be.amberActive = fuel.is(ModItems.AMBER_SHARD.get());
                    be.burnTime = duration;
                    be.maxBurnTime = duration;
                    fuel.shrink(1);
                    dirty = true;
                }
            }

            if (be.burnTime > 0) {
                int step = be.amberActive
                        ? (int) Math.round(100.0D * DinoHatchConfig.AMBER_SPEED_MULTIPLIER.get())
                        : 100;
                be.progressScaled += step;
                dirty = true;

                int maxScaled = be.getMaxProgressTicks() * 100;
                if (be.progressScaled >= maxScaled) {
                    ItemStack dormant = be.getItem(SLOT_EGG);
                    DinoEggData eggData = DormantEggItem.getEggData(dormant);
                    ItemStack hatching = new ItemStack(ModItems.HATCHING_DRAGON_EGG.get());
                    hatching.set(ModDataComponents.EGG_DATA.get(), eggData);
                    be.setItem(SLOT_EGG, ItemStack.EMPTY);
                    be.setItem(SLOT_OUTPUT, hatching);
                    be.progressScaled = 0;
                    dirty = true;
                }
            }
        } else if (be.progressScaled > 0) {
            be.progressScaled = 0;
            dirty = true;
        }

        boolean shouldBeLit = be.burnTime > 0 && hasEgg;
        if (wasLit != shouldBeLit) {
            level.setBlock(pos, state.setValue(IncubatorBlock.LIT, shouldBeLit), Block.UPDATE_ALL);
            dirty = true;
        }

        if (dirty) {
            be.setChanged();
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, IncubatorBlockEntity be) {
        if (!state.getValue(IncubatorBlock.LIT)) {
            return;
        }
        ItemStack displayed = be.getDisplayedEgg();
        if (displayed.isEmpty()) {
            return;
        }
        if (level.getRandom().nextInt(5) == 0) {
            DinoEggData data = displayed.is(ModItems.HATCHING_DRAGON_EGG.get())
                    ? HatchingEggItem.getEggData(displayed)
                    : DormantEggItem.getEggData(displayed);
            double x = pos.getX() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.45D;
            double y = pos.getY() + 0.72D + level.getRandom().nextDouble() * 0.2D;
            double z = pos.getZ() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.45D;
            level.addParticle(data.species().getIncubationParticle(), x, y, z, 0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        drops();
        super.preRemoveSideEffects(pos, state);
    }

    public void drops() {
        if (level == null) return;
        Containers.dropContents(level, worldPosition, this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("progressScaled", progressScaled);
        output.putInt("burnTime", burnTime);
        output.putInt("maxBurnTime", maxBurnTime);
        output.putBoolean("amberActive", amberActive);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        progressScaled = input.getIntOr("progressScaled", 0);
        burnTime = input.getIntOr("burnTime", 0);
        maxBurnTime = input.getIntOr("maxBurnTime", 0);
        amberActive = input.getBooleanOr("amberActive", false);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.dinohatch.incubator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new IncubatorMenu(containerId, playerInventory, this, data);
    }

    // --- WorldlyContainer ---
    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) return SLOTS_BOTTOM;
        if (side == Direction.UP) return SLOTS_TOP;
        return SLOTS_SIDE;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return canPlaceItem(index, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return direction == Direction.DOWN && index == SLOT_OUTPUT;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            syncAndSave();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        syncAndSave();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_EGG -> stack.is(ModItems.DORMANT_DRAGON_EGG.get());
            case SLOT_FUEL -> isValidFuel(stack);
            default -> false;
        };
    }

    @Override
    public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getCenter()) <= 64.0D;
    }

    @Override
    public void clearContent() {
        items.clear();
        syncAndSave();
    }

    private void syncAndSave() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }
}
