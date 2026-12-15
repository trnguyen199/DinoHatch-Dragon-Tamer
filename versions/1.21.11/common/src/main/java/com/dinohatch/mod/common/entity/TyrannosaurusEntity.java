package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModMobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TyrannosaurusEntity extends BaseDinoEntity {
    public TyrannosaurusEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public DinoSpecies getSpecies() {
        return DinoSpecies.TYRANNOSAURUS;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_ROAR;
    }

    @Override
    public float getVoicePitch() {
        return getGrowthStage().canMount() ? 0.65F : 1.15F;
    }

    @Override
    protected void performSpecialSkill() {
        if (!(getControllingPassenger() instanceof Player rider) || level().isClientSide()) {
            return;
        }
        List<LivingEntity> targets = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10.0D),
                e -> e != this && e != rider && !isAlliedTo(e) && e instanceof Enemy);

        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(ModMobEffects.PREHISTORIC_FEAR.get(), 200, 0));
            Vec3 push = target.position().subtract(position()).normalize().scale(1.1D);
            target.push(push.x, 0.35D, push.z);
        }

        playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.5F, 0.7F);
        triggerActionAnimation(20);
        setSkillCooldown(140);
        setHunger(Math.max(0.0F, getHunger() - 4.0F));

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + getBbHeight() * 0.8D, getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }
}
