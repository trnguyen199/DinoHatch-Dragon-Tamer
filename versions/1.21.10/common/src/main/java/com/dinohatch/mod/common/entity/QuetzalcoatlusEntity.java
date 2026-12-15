package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class QuetzalcoatlusEntity extends BaseDinoEntity {
    public QuetzalcoatlusEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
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
        if (!(getControllingPassenger() instanceof Player rider) || level().isClientSide()) {
            return;
        }
        if (!isFlying()) {
            setFlying(true);
        }
        Vec3 boost = rider.getLookAngle().scale(1.35D).add(0.0D, 0.25D, 0.0D);
        setDeltaMovement(boost);
        playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.1F, 1.15F);
        triggerActionAnimation(16);
        setSkillCooldown(60);
        setHunger(Math.max(0.0F, getHunger() - 2.0F));
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.5D, getZ(),
                    12, 0.5D, 0.2D, 0.5D, 0.06D);
        }
    }
}
