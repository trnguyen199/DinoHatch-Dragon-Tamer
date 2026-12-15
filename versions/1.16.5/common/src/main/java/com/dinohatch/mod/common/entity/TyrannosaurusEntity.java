package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModMobEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

public class TyrannosaurusEntity extends BaseDinoEntity {
    public TyrannosaurusEntity(EntityType<? extends TameableEntity> entityType, World level) {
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
        Entity controller = getControllingPassenger();
        if (!(controller instanceof PlayerEntity) || level.isClientSide) {
            return;
        }
        PlayerEntity rider = (PlayerEntity) controller;
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10.0D),
                e -> e != this && e != rider && !isAlliedTo(e) && e instanceof IMob);

        for (LivingEntity target : targets) {
            target.addEffect(new EffectInstance(ModMobEffects.PREHISTORIC_FEAR.get(), 200, 0));
            Vector3d push = target.position().subtract(position()).normalize().scale(1.1D);
            target.push(push.x, 0.35D, push.z);
        }

        playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.5F, 0.7F);
        triggerActionAnimation(20);
        setSkillCooldown(140);
        setHunger(Math.max(0.0F, getHunger() - 4.0F));

        if (level instanceof ServerWorld) {
            ((ServerWorld) level).sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + getBbHeight() * 0.8D, getZ(),
                    4, 0.6D, 0.4D, 0.6D, 0.05D);
        }
    }
}
