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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class VelociraptorEntity extends BaseDinoEntity {
    public VelociraptorEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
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
        if (!(getControllingPassenger() instanceof Player rider) || level().isClientSide()) {
            return;
        }
        Vec3 horiz = rider.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        if (horiz.lengthSqr() < 1.0E-4D) {
            horiz = getForward().multiply(1.0D, 0.0D, 1.0D);
        }
        Vec3 forward = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        setDeltaMovement(forward.x * 1.35D, 0.48D, forward.z * 1.35D);
        this.needsSync = true;

        int packCount = level().getEntitiesOfClass(VelociraptorEntity.class, getBoundingBox().inflate(12.0D)).size();
        float dmg = (float) getSpecies().getBaseAttackDamage() * (1.25F + Math.min(packCount - 1, 3) * 0.20F);

        AABB hitBox = getBoundingBox().inflate(2.5D).move(forward.scale(1.5D));
        List<LivingEntity> targets = level().getEntitiesOfClass(LivingEntity.class, hitBox,
                e -> e != this && e != rider && !isAlliedTo(e));

        for (LivingEntity target : targets) {
            if (level() instanceof ServerLevel sl) {
                target.hurtServer(sl, damageSources().mobAttack(this), dmg);
            }
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
        }

        playSound(SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().growlSound().value(), 1.0F, 1.4F);
        triggerActionAnimation(14);
        setSkillCooldown(70);
        setHunger(Math.max(0.0F, getHunger() - 3.0F));

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.6D, getZ(),
                    10, 0.4D, 0.3D, 0.4D, 0.1D);
        }
    }
}
