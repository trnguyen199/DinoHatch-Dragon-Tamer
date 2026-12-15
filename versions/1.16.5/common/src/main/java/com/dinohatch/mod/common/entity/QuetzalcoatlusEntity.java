package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class QuetzalcoatlusEntity extends BaseDinoEntity {
    public QuetzalcoatlusEntity(EntityType<? extends TameableEntity> entityType, World level) {
        super(entityType, level);
    }

    @Override
    public DinoSpecies getSpecies() {
        return DinoSpecies.QUETZALCOATLUS;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override
    protected void performSpecialSkill() {
        Entity controller = getControllingPassenger();
        if (!(controller instanceof PlayerEntity) || level.isClientSide) {
            return;
        }
        PlayerEntity rider = (PlayerEntity) controller;
        if (!isFlying()) {
            setFlying(true);
        }
        Vector3d boost = rider.getLookAngle().scale(1.35D).add(0.0D, 0.25D, 0.0D);
        setDeltaMovement(boost);
        playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.1F, 1.15F);
        triggerActionAnimation(16);
        setSkillCooldown(60);
        setHunger(Math.max(0.0F, getHunger() - 2.0F));
        if (level instanceof ServerWorld) {
            ((ServerWorld) level).sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.5D, getZ(),
                    12, 0.5D, 0.2D, 0.5D, 0.06D);
        }
    }
}
