package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.common.data.DinoSpecies;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.SwimmerPathNavigator;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class PlesiosaurEntity extends BaseDinoEntity {
    public PlesiosaurEntity(EntityType<? extends TameableEntity> entityType, World level) {
        super(entityType, level);
        this.setPathfindingMalus(PathNodeType.WATER, 0.0F);
        this.moveControl = new PlesiosaurMoveController(this);
    }

    @Override
    protected PathNavigator createNavigation(World level) {
        return new SwimmerPathNavigator(this, level);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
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
        Entity controller = getControllingPassenger();
        if (controller instanceof PlayerEntity && isInWater()) {
            PlayerEntity rider = (PlayerEntity) controller;
            rider.addEffect(new EffectInstance(Effects.WATER_BREATHING, 80, 0, true, false, false));
            if (tickCount % 5 == 0 && level instanceof ServerWorld) {
                ((ServerWorld) level).sendParticles(ParticleTypes.BUBBLE, rider.getX(), rider.getEyeY(), rider.getZ(),
                        3, 0.25D, 0.25D, 0.25D, 0.03D);
            }
        }
    }

    @Override
    protected void performSpecialSkill() {
        Entity controller = getControllingPassenger();
        if (!(controller instanceof PlayerEntity) || level.isClientSide) {
            return;
        }
        PlayerEntity rider = (PlayerEntity) controller;
        if (isInWater()) {
            Vector3d surge = rider.getLookAngle().scale(1.6D);
            setDeltaMovement(surge);
            playSound(SoundEvents.DOLPHIN_SWIM, 1.2F, 0.85F);
            setSkillCooldown(50);
            setHunger(Math.max(0.0F, getHunger() - 2.0F));
            if (level instanceof ServerWorld) {
                ((ServerWorld) level).sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, getX(), getY() + 0.5D, getZ(),
                        16, 0.5D, 0.4D, 0.5D, 0.1D);
            }
        }
    }

    private static class PlesiosaurMoveController extends MovementController {
        private final PlesiosaurEntity dino;

        PlesiosaurMoveController(PlesiosaurEntity dino) {
            super(dino);
            this.dino = dino;
        }

        @Override
        public void tick() {
            if (!dino.isInWater()) {
                super.tick();
                return;
            }
            if (this.operation == Action.MOVE_TO && !dino.getNavigation().isDone()) {
                double dx = this.wantedX - dino.getX();
                double dy = this.wantedY - dino.getY();
                double dz = this.wantedZ - dino.getZ();
                double distSq = dx * dx + dy * dy + dz * dz;
                if (distSq < 2.5E-7D) {
                    dino.setZza(0.0F);
                    return;
                }
                float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                dino.yRot = this.rotlerp(dino.yRot, targetYaw, 10.0F);
                dino.yBodyRot = dino.yRot;
                dino.yHeadRot = dino.yRot;
                float speed = (float) (this.speedModifier * dino.getAttributeValue(Attributes.MOVEMENT_SPEED));
                dino.setSpeed(speed * 0.75F);
                double horizDist = MathHelper.sqrt(dx * dx + dz * dz);
                if (horizDist > 0.001D) {
                    dino.setDeltaMovement(dino.getDeltaMovement().add(0.0D, speed * (dy / horizDist) * 0.15D, 0.0D));
                }
            } else {
                dino.setSpeed(0.0F);
            }
        }
    }
}
