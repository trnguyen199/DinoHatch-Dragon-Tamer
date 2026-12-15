package com.dinohatch.mod.common.block;

import com.dinohatch.mod.DinoHatchConfig;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModEntities;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import javax.annotation.Nullable;

import java.util.UUID;

public class HatchingEggBlockEntity extends TileEntity implements ITickableTileEntity {
    private DinoEggData eggData = DinoEggData.of(DinoSpecies.VELOCIRAPTOR);
    @Nullable
    private UUID ownerUuid;
    private int ticksElapsed = 0;

    public HatchingEggBlockEntity() {
        super(ModBlockEntities.HATCHING_EGG.get());
    }

    public void initialize(DinoEggData data, @Nullable UUID ownerUuid) {
        this.eggData = data;
        this.ownerUuid = ownerUuid;
        this.ticksElapsed = 0;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public DinoEggData getEggData() {
        return eggData;
    }

    public int getTicksElapsed() {
        return ticksElapsed;
    }

    @Override
    public void tick() {
        if (level == null) {
            return;
        }
        if (level.isClientSide) {
            clientTick(level, worldPosition, this);
        } else {
            serverTick(level, worldPosition, this);
        }
    }

    public static void serverTick(World level, BlockPos pos, HatchingEggBlockEntity be) {
        be.ticksElapsed++;
        int targetTicks = DinoHatchConfig.HATCHING_GROUND_TICKS.get();

        if (be.ticksElapsed % 30 == 0) {
            level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundCategory.BLOCKS, 0.9F, 0.9F + level.random.nextFloat() * 0.2F);
        }

        if (be.ticksElapsed >= targetTicks && level instanceof ServerWorld) {
            ServerWorld serverLevel = (ServerWorld) level;
            be.spawnHatchling(serverLevel, pos);
            serverLevel.removeBlock(pos, false);
        } else {
            be.setChanged();
        }
    }

    public static void clientTick(World level, BlockPos pos, HatchingEggBlockEntity be) {
        if (level.random.nextInt(4) == 0) {
            double x = pos.getX() + 0.5D + (level.random.nextDouble() - 0.5D) * 0.4D;
            double y = pos.getY() + 0.35D + level.random.nextDouble() * 0.25D;
            double z = pos.getZ() + 0.5D + (level.random.nextDouble() - 0.5D) * 0.4D;
            level.addParticle(be.eggData.species().getIncubationParticle(), x, y, z, 0.0D, 0.03D, 0.0D);
        }
    }

    private void spawnHatchling(ServerWorld level, BlockPos pos) {
        EntityType<? extends BaseDinoEntity> entityType = ModEntities.getEntityType(eggData.species());
        BaseDinoEntity dino = entityType.create(level);
        if (dino == null) {
            return;
        }
        dino.moveTo(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        dino.initializeHatchling(ownerUuid);
        level.addFreshEntity(dino);
        if (ownerUuid != null) {
            PlayerEntity player = level.getPlayerByUUID(ownerUuid);
            if (player instanceof ServerPlayerEntity) {
                CriteriaTriggers.TAME_ANIMAL.trigger((ServerPlayerEntity) player, dino);
            }
        }

        level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundCategory.BLOCKS, 1.2F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                16, 0.4D, 0.4D, 0.4D, 0.1D);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putString("species", eggData.species().getId());
        tag.putInt("primaryColor", eggData.primaryColor());
        tag.putInt("secondaryColor", eggData.secondaryColor());
        tag.putInt("ticksElapsed", ticksElapsed);
        if (ownerUuid != null) {
            tag.putUUID("owner", ownerUuid);
        }
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        DinoSpecies species = DinoSpecies.byId(tag.getString("species"));
        int primary = tag.contains("primaryColor") ? tag.getInt("primaryColor") : species.getPrimaryEggColor();
        int secondary = tag.contains("secondaryColor") ? tag.getInt("secondaryColor") : species.getSecondaryEggColor();
        eggData = new DinoEggData(species, primary, secondary);
        ticksElapsed = tag.getInt("ticksElapsed");
        ownerUuid = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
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
}
