package com.dinohatch.mod.common.block;

import com.dinohatch.mod.DinoHatchConfig;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModEntities;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class HatchingEggBlockEntity extends BlockEntity {
    private DinoEggData eggData = DinoEggData.of(DinoSpecies.VELOCIRAPTOR);
    @Nullable
    private UUID ownerUuid;
    private int ticksElapsed = 0;

    public HatchingEggBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HATCHING_EGG.get(), pos, state);
    }

    public void initialize(DinoEggData data, @Nullable UUID ownerUuid) {
        this.eggData = data;
        this.ownerUuid = ownerUuid;
        this.ticksElapsed = 0;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public DinoEggData getEggData() {
        return eggData;
    }

    public int getTicksElapsed() {
        return ticksElapsed;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HatchingEggBlockEntity be) {
        be.ticksElapsed++;
        int targetTicks = DinoHatchConfig.HATCHING_GROUND_TICKS.get();

        if (be.ticksElapsed % 30 == 0) {
            level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.9F, 0.9F + level.getRandom().nextFloat() * 0.2F);
        }

        if (be.ticksElapsed >= targetTicks && level instanceof ServerLevel serverLevel) {
            be.spawnHatchling(serverLevel, pos);
            serverLevel.removeBlock(pos, false);
        } else {
            be.setChanged();
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, HatchingEggBlockEntity be) {
        if (level.getRandom().nextInt(4) == 0) {
            double x = pos.getX() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.4D;
            double y = pos.getY() + 0.35D + level.getRandom().nextDouble() * 0.25D;
            double z = pos.getZ() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.4D;
            level.addParticle(be.eggData.species().getIncubationParticle(), x, y, z, 0.0D, 0.03D, 0.0D);
        }
    }

    private void spawnHatchling(ServerLevel level, BlockPos pos) {
        EntityType<? extends BaseDinoEntity> entityType = ModEntities.getEntityType(eggData.species());
        BaseDinoEntity dino = entityType.create(level, EntitySpawnReason.BREEDING);
        if (dino == null) {
            return;
        }
        dino.snapTo(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
        dino.initializeHatchling(ownerUuid);
        level.addFreshEntity(dino);
        if (ownerUuid != null && level.getPlayerByUUID(ownerUuid) instanceof ServerPlayer owner) {
            CriteriaTriggers.TAME_ANIMAL.trigger(owner, dino);
        }

        level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 1.2F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                16, 0.4D, 0.4D, 0.4D, 0.1D);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("species", eggData.species().getId());
        output.putInt("primaryColor", eggData.primaryColor());
        output.putInt("secondaryColor", eggData.secondaryColor());
        output.putInt("ticksElapsed", ticksElapsed);
        output.storeNullable("owner", UUIDUtil.CODEC, ownerUuid);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        DinoSpecies species = DinoSpecies.byId(input.getStringOr("species", ""));
        int primary = input.getIntOr("primaryColor", species.getPrimaryEggColor());
        int secondary = input.getIntOr("secondaryColor", species.getSecondaryEggColor());
        eggData = new DinoEggData(species, primary, secondary);
        ticksElapsed = input.getIntOr("ticksElapsed", 0);
        ownerUuid = input.read("owner", UUIDUtil.CODEC).orElse(null);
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
}
