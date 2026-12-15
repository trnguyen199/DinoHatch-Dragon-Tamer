package com.dinohatch.mod.common.block;

import com.dinohatch.mod.DinoHatchConfig;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.common.menu.IncubatorMenu;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.IIntArray;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import javax.annotation.Nullable;

public class IncubatorBlockEntity extends TileEntity implements INamedContainerProvider, ISidedInventory, ITickableTileEntity {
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

    protected final IIntArray data = new IIntArray() {
        @Override
        public int get(int index) {
            int progressTicks = progressScaled / 100;
            int maxProgressTicks = getMaxProgressTicks();
            switch (index) {
                case 0:
                    return progressTicks & 0xFFFF;
                case 1:
                    return (progressTicks >>> 16) & 0xFFFF;
                case 2:
                    return maxProgressTicks & 0xFFFF;
                case 3:
                    return (maxProgressTicks >>> 16) & 0xFFFF;
                case 4:
                    return burnTime;
                case 5:
                    return maxBurnTime;
                case 6:
                    return amberActive ? 1 : 0;
                default:
                    return 0;
            }
        }

        @Override
        public void set(int index, int value) {
            int masked = value & 0xFFFF;
            switch (index) {
                case 0: {
                    int high = (progressScaled / 100) & 0xFFFF0000;
                    progressScaled = (high | masked) * 100;
                    break;
                }
                case 1: {
                    int low = (progressScaled / 100) & 0xFFFF;
                    progressScaled = ((masked << 16) | low) * 100;
                    break;
                }
                case 4:
                    burnTime = value;
                    break;
                case 5:
                    maxBurnTime = value;
                    break;
                case 6:
                    amberActive = value != 0;
                    break;
                default:
                    break;
            }
        }

        @Override
        public int getCount() {
            return 7;
        }
    };

    public IncubatorBlockEntity() {
        super(ModBlockEntities.INCUBATOR.get());
    }

    public IIntArray getContainerData() {
        return data;
    }

    public void setProgressTicks(int ticks) {
        this.progressScaled = Math.max(0, ticks) * 100;
        setChanged();
    }

    public static boolean isValidFuel(ItemStack stack) {
        return stack.getItem() == ModItems.AMBER_SHARD.get()
                || stack.getItem() == Items.COAL
                || stack.getItem() == Items.CHARCOAL
                || stack.getItem() == Items.BLAZE_POWDER;
    }

    private int getFuelDuration(ItemStack stack) {
        if (stack.getItem() == ModItems.AMBER_SHARD.get()) return 3200;
        if (stack.getItem() == Items.BLAZE_POWDER) return 2400;
        if (stack.getItem() == Items.COAL || stack.getItem() == Items.CHARCOAL) return 1600;
        return 0;
    }

    public int getMaxProgressTicks() {
        int base = DinoHatchConfig.INCUBATION_TICKS.get();
        ItemStack egg = getItem(SLOT_EGG);
        if (!egg.isEmpty() && egg.getItem() == ModItems.DORMANT_DRAGON_EGG.get()) {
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
        return !egg.isEmpty() && egg.getItem() == ModItems.DORMANT_DRAGON_EGG.get() && output.isEmpty();
    }

    @Override
    public void tick() {
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        if (level.isClientSide) {
            clientTick(level, worldPosition, state, this);
        } else {
            serverTick(level, worldPosition, state, this);
        }
    }

    public static void serverTick(World level, BlockPos pos, BlockState state, IncubatorBlockEntity be) {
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
                    be.amberActive = fuel.getItem() == ModItems.AMBER_SHARD.get();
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
                    DinoEggData.writeToStack(hatching, eggData);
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
            level.setBlock(pos, state.setValue(IncubatorBlock.LIT, shouldBeLit), 3);
            dirty = true;
        }

        if (dirty) {
            be.setChanged();
        }
    }

    public static void clientTick(World level, BlockPos pos, BlockState state, IncubatorBlockEntity be) {
        if (!state.getValue(IncubatorBlock.LIT)) {
            return;
        }
        ItemStack displayed = be.getDisplayedEgg();
        if (displayed.isEmpty()) {
            return;
        }
        if (level.random.nextInt(5) == 0) {
            DinoEggData data = displayed.getItem() == ModItems.HATCHING_DRAGON_EGG.get()
                    ? HatchingEggItem.getEggData(displayed)
                    : DormantEggItem.getEggData(displayed);
            double x = pos.getX() + 0.5D + (level.random.nextDouble() - 0.5D) * 0.45D;
            double y = pos.getY() + 0.72D + level.random.nextDouble() * 0.2D;
            double z = pos.getZ() + 0.5D + (level.random.nextDouble() - 0.5D) * 0.45D;
            level.addParticle(data.species().getIncubationParticle(), x, y, z, 0.0D, 0.02D, 0.0D);
        }
    }

    public void drops() {
        if (level == null) return;
        InventoryHelper.dropContents(level, worldPosition, this);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        ItemStackHelper.saveAllItems(tag, items);
        tag.putInt("progressScaled", progressScaled);
        tag.putInt("burnTime", burnTime);
        tag.putInt("maxBurnTime", maxBurnTime);
        tag.putBoolean("amberActive", amberActive);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, items);
        progressScaled = tag.getInt("progressScaled");
        burnTime = tag.getInt("burnTime");
        maxBurnTime = tag.getInt("maxBurnTime");
        amberActive = tag.getBoolean("amberActive");
    }

    @Override
    public CompoundNBT getUpdateTag() {
        return save(new CompoundNBT());
    }

    @Nullable
    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(worldPosition, -1, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket pkt) {
        load(getBlockState(), pkt.getTag());
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TranslationTextComponent("block.dinohatch.incubator");
    }

    @Nullable
    @Override
    public Container createMenu(int containerId, PlayerInventory playerInventory, PlayerEntity player) {
        return new IncubatorMenu(containerId, playerInventory, this, data);
    }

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
        ItemStack result = ItemStackHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            syncAndSave();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStackHelper.takeItem(items, slot);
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
        switch (slot) {
            case SLOT_EGG:
                return stack.getItem() == ModItems.DORMANT_DRAGON_EGG.get();
            case SLOT_FUEL:
                return isValidFuel(stack);
            default:
                return false;
        }
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void clearContent() {
        items.clear();
        syncAndSave();
    }

    private void syncAndSave() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }
}
