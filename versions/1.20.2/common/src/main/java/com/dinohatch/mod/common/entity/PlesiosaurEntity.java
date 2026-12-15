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
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

public class PlesiosaurEntity extends BaseDinoEntity {
    public PlesiosaurEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.08F, 0.5F, true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public DinoSpecies getSpecies() {
        return DinoSpecies.PLESIOSAUR;
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (this.isInWater()) {
            this.setAirSupply(this.getMaxAirSupply());
        }
    }

    @Override
    public int getMaxAirSupply() {
        return 4800;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isInWater() ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.DOLPHIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    protected void applyRiderPassives() {
        if (getControllingPassenger() instanceof Player rider && isInWater()) {
            rider.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 80, 0, true, false, false));
            if (tickCount % 5 == 0 && level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.BUBBLE, rider.getX(), rider.getEyeY(), rider.getZ(),
                        3, 0.25D, 0.25D, 0.25D, 0.03D);
            }
        }
    }

    @Override
    protected void performSpecialSkill() {
        if (!(getControllingPassenger() instanceof Player rider) || level().isClientSide) {
            return;
        }
        if (isInWater()) {
            Vec3 surge = rider.getLookAngle().scale(1.6D);
            setDeltaMovement(surge);
            playSound(SoundEvents.DOLPHIN_SWIM, 1.2F, 0.85F);
            setSkillCooldown(50);
            setHunger(Math.max(0.0F, getHunger() - 2.0F));
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, getX(), getY() + 0.5D, getZ(),
                        16, 0.5D, 0.4D, 0.5D, 0.1D);
            }
        }
    }
}
