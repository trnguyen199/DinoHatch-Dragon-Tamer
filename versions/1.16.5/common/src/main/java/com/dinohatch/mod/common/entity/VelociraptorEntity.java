package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

public class VelociraptorEntity extends BaseDinoEntity {
    public VelociraptorEntity(EntityType<? extends TameableEntity> entityType, World level) {
        super(entityType, level);
    }

    @Override
    public DinoSpecies getSpecies() {
        return DinoSpecies.VELOCIRAPTOR;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AGGRO;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    @Override
    protected void performSpecialSkill() {
        Entity controller = getControllingPassenger();
        if (!(controller instanceof PlayerEntity) || level.isClientSide) {
            return;
        }
        PlayerEntity rider = (PlayerEntity) controller;
        Vector3d horiz = rider.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        if (horiz.lengthSqr() < 1.0E-4D) {
            horiz = getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        }
        Vector3d forward = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vector3d(0.0D, 0.0D, 1.0D);
        setDeltaMovement(forward.x * 1.35D, 0.48D, forward.z * 1.35D);
        this.hasImpulse = true;

        int packCount = level.getEntitiesOfClass(VelociraptorEntity.class, getBoundingBox().inflate(12.0D)).size();
        float dmg = (float) getSpecies().getBaseAttackDamage() * (1.25F + Math.min(packCount - 1, 3) * 0.20F);

        AxisAlignedBB hitBox = getBoundingBox().inflate(2.5D).move(forward.scale(1.5D));
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, hitBox,
                e -> e != this && e != rider && !isAlliedTo(e));

        for (LivingEntity target : targets) {
            target.hurt(DamageSource.mobAttack(this), dmg);
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 2));
        }

        playSound(SoundEvents.WOLF_GROWL, 1.0F, 1.4F);
        triggerActionAnimation(14);
        setSkillCooldown(70);
        setHunger(Math.max(0.0F, getHunger() - 3.0F));

        if (level instanceof ServerWorld) {
            ((ServerWorld) level).sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.6D, getZ(),
                    10, 0.4D, 0.3D, 0.4D, 0.1D);
        }
    }
}
