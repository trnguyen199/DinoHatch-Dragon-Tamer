package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class IgnisWyvernEntity extends BaseDinoEntity {
    public IgnisWyvernEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public DinoSpecies getSpecies() {
        return DinoSpecies.IGNIS_WYVERN;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_GROWL;
    }

    @Override
    protected void applyRiderPassives() {
        if (getControllingPassenger() instanceof Player rider) {
            rider.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, false));
        }
    }

    @Override
    protected void performSpecialSkill() {
        if (!(getControllingPassenger() instanceof Player rider) || level().isClientSide) {
            return;
        }
        Vec3 look = rider.getLookAngle();
        double forwardOffset = Math.max(2.0D, getBbWidth() * 0.75D + 0.6D);
        Vec3 spawnPos = position().add(look.scale(forwardOffset)).add(0.0D, getBbHeight() * 0.65D, 0.0D);
        SmallFireball fireball = new SmallFireball(level(), this, look.x * 1.8D, look.y * 1.8D, look.z * 1.8D);
        fireball.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        level().addFreshEntity(fireball);

        playSound(SoundEvents.ENDER_DRAGON_SHOOT, 1.2F, 0.9F);
        triggerActionAnimation(16);
        setSkillCooldown(40);
        setHunger(Math.max(0.0F, getHunger() - 2.5F));

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLAME, spawnPos.x, spawnPos.y, spawnPos.z,
                    12, 0.2D, 0.2D, 0.2D, 0.08D);
        }
    }
}
