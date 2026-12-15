package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class IgnisWyvernEntity extends BaseDinoEntity {
    public IgnisWyvernEntity(EntityType<? extends TameableEntity> entityType, World level) {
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
        Entity controller = getControllingPassenger();
        if (controller instanceof PlayerEntity) {
            ((PlayerEntity) controller).addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 60, 0, true, false, false));
        }
    }

    @Override
    protected void performSpecialSkill() {
        Entity controller = getControllingPassenger();
        if (!(controller instanceof PlayerEntity) || level.isClientSide) {
            return;
        }
        PlayerEntity rider = (PlayerEntity) controller;
        Vector3d look = rider.getLookAngle();
        double forwardOffset = Math.max(2.0D, getBbWidth() * 0.75D + 0.6D);
        Vector3d spawnPos = position().add(look.scale(forwardOffset)).add(0.0D, getBbHeight() * 0.65D, 0.0D);
        SmallFireballEntity fireball = new SmallFireballEntity(level, this, look.x * 1.8D, look.y * 1.8D, look.z * 1.8D);
        fireball.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        level.addFreshEntity(fireball);

        playSound(SoundEvents.ENDER_DRAGON_SHOOT, 1.2F, 0.9F);
        triggerActionAnimation(16);
        setSkillCooldown(40);
        setHunger(Math.max(0.0F, getHunger() - 2.5F));

        if (level instanceof ServerWorld) {
            ((ServerWorld) level).sendParticles(ParticleTypes.FLAME, spawnPos.x, spawnPos.y, spawnPos.z,
                    12, 0.2D, 0.2D, 0.2D, 0.08D);
        }
    }
}
