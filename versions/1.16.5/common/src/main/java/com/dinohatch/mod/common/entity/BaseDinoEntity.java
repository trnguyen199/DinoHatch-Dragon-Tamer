package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.DinoHatchConfig;
import com.dinohatch.mod.common.block.FeedingTroughBlockEntity;
import com.dinohatch.mod.common.data.DinoAiMode;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.menu.DinoMenu;
import com.dinohatch.mod.common.registry.ModItems;
import com.dinohatch.mod.platform.Services;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.IInventoryChangedListener;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import javax.annotation.Nullable;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.UUID;

public abstract class BaseDinoEntity extends TameableEntity implements IAnimatable, IInventoryChangedListener, INamedContainerProvider {
    public static final int SLOT_SADDLE = 0;
    public static final int SLOT_ARMOR = 1;
    public static final int CARGO_SLOTS = 15;
    public static final int TOTAL_SLOTS = 2 + CARGO_SLOTS;

    private static final DataParameter<Integer> DATA_AGE_TICKS =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> DATA_ELDER_ELIGIBLE =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Float> DATA_HUNGER =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Integer> DATA_AI_MODE =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> DATA_SADDLED =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DATA_ARMORED =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> DATA_HEART_BOOSTS =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_SKILL_COOLDOWN =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_ACTION_TICKS =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> DATA_FLYING =
            EntityDataManager.defineId(BaseDinoEntity.class, DataSerializers.BOOLEAN);

    private static final UUID GROWTH_HEALTH_MOD = UUID.nameUUIDFromBytes("dinohatch:growth_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID GROWTH_DAMAGE_MOD = UUID.nameUUIDFromBytes("dinohatch:growth_damage".getBytes(StandardCharsets.UTF_8));
    private static final UUID GROWTH_SPEED_MOD = UUID.nameUUIDFromBytes("dinohatch:growth_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID HEART_HEALTH_MOD = UUID.nameUUIDFromBytes("dinohatch:heart_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID HEART_SPEED_MOD = UUID.nameUUIDFromBytes("dinohatch:heart_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID ARMOR_MOD = UUID.nameUUIDFromBytes("dinohatch:dino_armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID STARVING_SPEED_MOD = UUID.nameUUIDFromBytes("dinohatch:starving_speed".getBytes(StandardCharsets.UTF_8));

    private final AnimationFactory factory = GeckoLibUtil.createFactory(this);
    protected final Inventory inventory = new Inventory(TOTAL_SLOTS);

    @Nullable
    private BlockPos homePos;
    private int hungerAlertTicker = 0;
    private int starvationDamageTicker = 0;
    private int dashTicks = 0;
    private GrowthStage lastSyncedStage = GrowthStage.HATCHLING;

    protected boolean riderJumpInput = false;
    protected boolean riderDescendInput = false;
    protected boolean riderDashInput = false;

    protected BaseDinoEntity(EntityType<? extends TameableEntity> entityType, World level) {
        super(entityType, level);
        this.inventory.addListener(this);
        this.maxUpStep = 1.1F;
    }

    public abstract DinoSpecies getSpecies();

    public static AttributeModifierMap.MutableAttribute createSpeciesAttributes(DinoSpecies species) {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, species.getBaseHealth())
                .add(Attributes.MOVEMENT_SPEED, species.getBaseSpeed())
                .add(Attributes.ATTACK_DAMAGE, species.getBaseAttackDamage())
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_AGE_TICKS, 0);
        this.entityData.define(DATA_ELDER_ELIGIBLE, false);
        this.entityData.define(DATA_HUNGER, 100.0F);
        this.entityData.define(DATA_AI_MODE, DinoAiMode.FOLLOW.ordinal());
        this.entityData.define(DATA_SADDLED, false);
        this.entityData.define(DATA_ARMORED, false);
        this.entityData.define(DATA_HEART_BOOSTS, 0);
        this.entityData.define(DATA_SKILL_COOLDOWN, 0);
        this.entityData.define(DATA_ACTION_TICKS, 0);
        this.entityData.define(DATA_FLYING, false);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_AGE_TICKS.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(getGrowthStage().getScale());
    }

    @Override
    protected void registerGoals() {
        if (getSpecies().getLocomotionType() != DinoSpecies.LocomotionType.AQUATIC) {
            this.goalSelector.addGoal(1, new SwimGoal(this));
        }
        this.goalSelector.addGoal(2, new DinoSeekFeedingTroughGoal(this));
        this.goalSelector.addGoal(3, new DinoMeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(4, new DinoFollowOwnerGoal(this));
        this.goalSelector.addGoal(5, new DinoWanderGoal(this));
        this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(7, new LookRandomlyGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
    }

    public void initializeHatchling(@Nullable UUID ownerUuid) {
        if (ownerUuid != null) {
            this.setTame(true);
            this.setOwnerUUID(ownerUuid);
        }
        this.setAgeTicks(0);
        this.setHunger(100.0F);
        this.setAiMode(DinoAiMode.FOLLOW);
        this.homePos = this.blockPosition();
        this.refreshGrowthAndModifiers();
        this.setHealth(this.getMaxHealth());
    }

    public int getAgeTicks() {
        return entityData.get(DATA_AGE_TICKS);
    }

    public void setAgeTicks(int ticks) {
        entityData.set(DATA_AGE_TICKS, Math.max(0, ticks));
    }

    public boolean isElderEligible() {
        return entityData.get(DATA_ELDER_ELIGIBLE);
    }

    public void setElderEligible(boolean eligible) {
        entityData.set(DATA_ELDER_ELIGIBLE, eligible);
    }

    public GrowthStage getGrowthStage() {
        return GrowthStage.fromAgeTicks(getAgeTicks(), isElderEligible());
    }

    public float getHunger() {
        return entityData.get(DATA_HUNGER);
    }

    public void setHunger(float hunger) {
        entityData.set(DATA_HUNGER, Math.max(0.0F, Math.min(100.0F, hunger)));
    }

    public DinoAiMode getAiMode() {
        return DinoAiMode.byIndex(entityData.get(DATA_AI_MODE));
    }

    public void setAiMode(DinoAiMode mode) {
        entityData.set(DATA_AI_MODE, mode.ordinal());
        if (mode == DinoAiMode.STAY || mode == DinoAiMode.WANDER) {
            this.homePos = this.blockPosition();
        }
        if (mode == DinoAiMode.STAY) {
            this.getNavigation().stop();
        }
    }

    public boolean isSaddled() {
        return entityData.get(DATA_SADDLED);
    }

    public boolean isArmored() {
        return entityData.get(DATA_ARMORED);
    }

    public int getHeartBoosts() {
        return entityData.get(DATA_HEART_BOOSTS);
    }

    public int getSkillCooldown() {
        return entityData.get(DATA_SKILL_COOLDOWN);
    }

    public void setSkillCooldown(int ticks) {
        entityData.set(DATA_SKILL_COOLDOWN, Math.max(0, ticks));
    }

    public int getActionTicks() {
        return entityData.get(DATA_ACTION_TICKS);
    }

    public void triggerActionAnimation(int ticks) {
        entityData.set(DATA_ACTION_TICKS, ticks);
    }

    public boolean isFlying() {
        return entityData.get(DATA_FLYING);
    }

    public void setFlying(boolean flying) {
        entityData.set(DATA_FLYING, flying);
    }

    public Inventory getInventory() {
        return inventory;
    }

    public boolean isStarvingAlert() {
        return getHunger() < 25.0F;
    }

    public boolean canUseSpecialSkill() {
        return getHunger() >= 25.0F && getSkillCooldown() <= 0 && getGrowthStage().canMount();
    }

    @Override
    public void containerChanged(IInventory container) {
        if (!level.isClientSide) {
            boolean saddled = inventory.getItem(SLOT_SADDLE).getItem() == ModItems.PREHISTORIC_SADDLE.get();
            boolean armored = inventory.getItem(SLOT_ARMOR).getItem() == ModItems.PREHISTORIC_ARMOR.get();
            entityData.set(DATA_SADDLED, saddled);
            entityData.set(DATA_ARMORED, armored);
            refreshGrowthAndModifiers();
        }
    }

    public void refreshGrowthAndModifiers() {
        GrowthStage stage = getGrowthStage();
        double mult = stage.getStatMultiplier();

        ModifiableAttributeInstance maxHealth = getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(GROWTH_HEALTH_MOD);
            maxHealth.addPermanentModifier(new AttributeModifier(GROWTH_HEALTH_MOD, "growth_health", mult - 1.0D, AttributeModifier.Operation.MULTIPLY_BASE));
            maxHealth.removeModifier(HEART_HEALTH_MOD);
            if (getHeartBoosts() > 0) {
                maxHealth.addPermanentModifier(new AttributeModifier(HEART_HEALTH_MOD, "heart_health", getHeartBoosts() * 0.10D, AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }

        ModifiableAttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.removeModifier(GROWTH_DAMAGE_MOD);
            damage.addPermanentModifier(new AttributeModifier(GROWTH_DAMAGE_MOD, "growth_damage", mult - 1.0D, AttributeModifier.Operation.MULTIPLY_BASE));
        }

        ModifiableAttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(GROWTH_SPEED_MOD);
            speed.addPermanentModifier(new AttributeModifier(GROWTH_SPEED_MOD, "growth_speed", (mult - 1.0D) * 0.6D, AttributeModifier.Operation.MULTIPLY_BASE));
            speed.removeModifier(HEART_SPEED_MOD);
            if (getHeartBoosts() > 0) {
                speed.addPermanentModifier(new AttributeModifier(HEART_SPEED_MOD, "heart_speed", getHeartBoosts() * 0.05D, AttributeModifier.Operation.MULTIPLY_BASE));
            }
            speed.removeModifier(STARVING_SPEED_MOD);
            if (isStarvingAlert()) {
                speed.addTransientModifier(new AttributeModifier(STARVING_SPEED_MOD, "starving_speed", -0.30D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }

        ModifiableAttributeInstance armor = getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.removeModifier(ARMOR_MOD);
            if (isArmored()) {
                armor.addPermanentModifier(new AttributeModifier(ARMOR_MOD, "dino_armor", 8.0D, AttributeModifier.Operation.ADDITION));
            }
        }

        if (stage != lastSyncedStage) {
            lastSyncedStage = stage;
            refreshDimensions();
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (!level.isClientSide) {
            int age = getAgeTicks();
            if (age < GrowthStage.APEX_ANCIENT.getMinTicks() + 100) {
                setAgeTicks(age + 1);
            }
            if (getHunger() >= 50.0F && getAgeTicks() >= GrowthStage.ELDER.getMinTicks() && !isElderEligible()) {
                setElderEligible(true);
            }
            GrowthStage current = getGrowthStage();
            if (current != lastSyncedStage) {
                refreshGrowthAndModifiers();
                playSound(SoundEvents.PLAYER_LEVELUP, 0.6F, 1.1F);
                LivingEntity ownerEntity = getOwner();
                if (ownerEntity instanceof ServerPlayerEntity && ownerEntity.distanceToSqr(this) < 1024.0D) {
                    ((ServerPlayerEntity) ownerEntity).displayClientMessage(
                            new TranslationTextComponent("message.dinohatch.dino_evolved",
                                    getDisplayName(), current.getDisplayName()), true);
                }
                if (level instanceof ServerWorld) {
                    ((ServerWorld) level).sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + getBbHeight(), getZ(),
                            12, 0.5D, 0.5D, 0.5D, 0.1D);
                }
            }

            if (!isVehicle() && getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AERIAL && !isOnGround()) {
                Vector3d vel = getDeltaMovement();
                if (vel.y < -0.14D) {
                    setDeltaMovement(vel.x, -0.14D, vel.z);
                }
            }

            if (getSkillCooldown() > 0) {
                setSkillCooldown(getSkillCooldown() - 1);
            }
            if (getActionTicks() > 0) {
                entityData.set(DATA_ACTION_TICKS, getActionTicks() - 1);
            }
            if (dashTicks > 0) {
                dashTicks--;
            }

            tickHunger();

            if (tickCount % 20 == 0) {
                refreshGrowthAndModifiers();
            }

            applyRiderPassives();
        }
    }

    private void tickHunger() {
        float drainPerTick = (float) (DinoHatchConfig.HUNGER_DRAIN_PER_SECOND.get() / 20.0D);
        if (isFlying() || dashTicks > 0) {
            drainPerTick *= 2.0F;
        } else if (getTarget() != null) {
            drainPerTick *= 1.5F;
        }

        float newHunger = Math.max(0.0F, getHunger() - drainPerTick);
        setHunger(newHunger);

        if (newHunger < 25.0F) {
            hungerAlertTicker++;
            if (hungerAlertTicker >= 200) {
                hungerAlertTicker = 0;
                playSound(getAmbientSound() != null ? getAmbientSound() : SoundEvents.WOLF_WHINE, 0.9F, 0.85F);
                if (level instanceof ServerWorld) {
                    ((ServerWorld) level).sendParticles(ParticleTypes.SMOKE, getX(), getY() + getBbHeight() + 0.3D, getZ(),
                            6, 0.25D, 0.15D, 0.25D, 0.02D);
                }
            }
        } else {
            hungerAlertTicker = 0;
        }

        if (newHunger <= 0.0F) {
            starvationDamageTicker++;
            if (starvationDamageTicker >= 100) {
                starvationDamageTicker = 0;
                hurt(DamageSource.STARVE, 1.0F);
            }
        } else {
            starvationDamageTicker = 0;
        }
    }

    protected void applyRiderPassives() {
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!isTame()) {
            return super.mobInteract(player, hand);
        }

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && isOwnedBy(player) && player instanceof ServerPlayerEntity) {
                Services.PLATFORM.openEntityMenu((ServerPlayerEntity) player, this, this.getId());
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        if (stack.getItem() == ModItems.ANCIENT_HEART.get() && isOwnedBy(player)) {
            if (!level.isClientSide) {
                GrowthStage stage = getGrowthStage();
                if (!stage.canMount() || (stage == GrowthStage.ADULT && !isElderEligible())) {
                    int target = GrowthStage.ADULT.getMinTicks();
                    if (getAgeTicks() >= target) {
                        target = GrowthStage.ELDER.getMinTicks();
                        setElderEligible(true);
                    }
                    int remaining = Math.max(0, target - getAgeTicks());
                    setAgeTicks(getAgeTicks() + Math.max(2400, (int) (remaining * 0.25F)));
                    setHunger(100.0F);
                    heal(getMaxHealth());
                    refreshGrowthAndModifiers();
                } else {
                    if (getHeartBoosts() < 5) {
                        entityData.set(DATA_HEART_BOOSTS, getHeartBoosts() + 1);
                    }
                    setHunger(100.0F);
                    refreshGrowthAndModifiers();
                    heal(getMaxHealth());
                }
                if (!player.abilities.instabuild) {
                    stack.shrink(1);
                }
                playSound(SoundEvents.TOTEM_USE, 0.8F, 1.2F);
                if (level instanceof ServerWorld) {
                    ((ServerWorld) level).sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(),
                            10, 0.4D, 0.4D, 0.4D, 0.1D);
                }
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        if (getSpecies().isFoodValid(stack) && isOwnedBy(player)) {
            if (!level.isClientSide) {
                boolean fed = getHunger() < 99.0F || getHealth() < getMaxHealth() || !getGrowthStage().canMount();
                if (fed) {
                    setHunger(Math.min(100.0F, getHunger() + 30.0F));
                    heal(6.0F);
                    if (getAgeTicks() < GrowthStage.APEX_ANCIENT.getMinTicks()) {
                        int remaining = GrowthStage.APEX_ANCIENT.getMinTicks() - getAgeTicks();
                        setAgeTicks(getAgeTicks() + Math.min(4800, Math.max(800, (int) (remaining * 0.15F))));
                    }
                    if (getAgeTicks() >= GrowthStage.ELDER.getMinTicks()) {
                        setElderEligible(true);
                    }
                    refreshGrowthAndModifiers();
                    if (!player.abilities.instabuild) {
                        stack.shrink(1);
                    }
                    playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
                    if (level instanceof ServerWorld) {
                        ((ServerWorld) level).sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight() * 0.8D, getZ(),
                                5, 0.3D, 0.3D, 0.3D, 0.05D);
                    }
                }
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        if (stack.getItem() == ModItems.PREHISTORIC_SADDLE.get() && isOwnedBy(player)) {
            if (!getGrowthStage().canMount()) {
                if (!level.isClientSide) {
                    player.displayClientMessage(new TranslationTextComponent("message.dinohatch.too_young_to_saddle"), true);
                }
                return ActionResultType.FAIL;
            }
            if (!isSaddled()) {
                if (!level.isClientSide) {
                    ItemStack single = stack.copy();
                    single.setCount(1);
                    inventory.setItem(SLOT_SADDLE, single);
                    if (!player.abilities.instabuild) {
                        stack.shrink(1);
                    }
                    playSound(SoundEvents.HORSE_SADDLE, 1.0F, 1.0F);
                }
                return ActionResultType.sidedSuccess(level.isClientSide);
            }
        }

        if (isOwnedBy(player) && stack.isEmpty()) {
            if (!getGrowthStage().canMount()) {
                if (!level.isClientSide) {
                    player.displayClientMessage(new TranslationTextComponent("message.dinohatch.too_young_to_ride"), true);
                }
                return ActionResultType.FAIL;
            }
            if (!isSaddled()) {
                if (!level.isClientSide) {
                    player.displayClientMessage(new TranslationTextComponent("message.dinohatch.needs_saddle"), true);
                }
                return ActionResultType.FAIL;
            }
            if (!level.isClientSide) {
                player.startRiding(this);
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canBeControlledByRider() {
        return this.getControllingPassenger() instanceof LivingEntity;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        if (!getPassengers().isEmpty()) {
            Entity first = getPassengers().get(0);
            if (first instanceof PlayerEntity && isOwnedBy((PlayerEntity) first) && isSaddled()) {
                return first;
            }
        }
        return null;
    }

    public void setClientRiderInputs(boolean jump, boolean descend, boolean dash) {
        this.riderJumpInput = jump;
        this.riderDescendInput = descend;
        this.riderDashInput = dash;
    }

    public void handleRiderControls(boolean jump, boolean descend, boolean dash, boolean triggerSkill) {
        this.riderJumpInput = jump;
        this.riderDescendInput = descend;
        this.riderDashInput = dash;
        if (dash && getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.TERRESTRIAL && canUseSpecialSkill() && dashTicks <= 0) {
            this.dashTicks = 40;
            setSkillCooldown(100);
            setHunger(Math.max(0.0F, getHunger() - 3.0F));
            playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.8F, 1.4F);
        }
        if (triggerSkill && canUseSpecialSkill()) {
            performSpecialSkill();
        }
    }

    protected void performSpecialSkill() {
    }

    @Override
    public void travel(Vector3d travelVector) {
        Entity controller = getControllingPassenger();
        if (isAlive() && isVehicle() && controller instanceof PlayerEntity) {
            PlayerEntity rider = (PlayerEntity) controller;
            this.yRot = rider.yRot;
            this.yRotO = this.yRot;
            this.xRot = rider.xRot * 0.5F;
            this.setRot(this.yRot, this.xRot);
            this.yBodyRot = this.yRot;
            this.yHeadRot = this.yBodyRot;

            float strafe = rider.xxa * 0.5F;
            float forward = rider.zza;
            if (forward <= 0.0F) {
                forward *= 0.35F;
            }

            DinoSpecies.LocomotionType loco = getSpecies().getLocomotionType();
            if (loco == DinoSpecies.LocomotionType.AERIAL) {
                travelAerial(rider, strafe, forward);
                return;
            } else if (loco == DinoSpecies.LocomotionType.AQUATIC && isInWater()) {
                travelAquatic(rider, strafe, forward);
                return;
            } else {
                travelTerrestrial(rider, strafe, forward, travelVector);
                return;
            }
        }
        if (isFlying()) {
            setFlying(false);
            setNoGravity(false);
        }
        if (getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AQUATIC && isInWater() && isEffectiveAi()) {
            this.moveRelative(0.03F, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            if (this.getTarget() == null) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.005D, 0.0D));
            }
            this.calculateEntityAnimation(this, false);
            return;
        }
        super.travel(travelVector);
    }

    private void travelTerrestrial(PlayerEntity rider, float strafe, float forward, Vector3d travelVector) {
        float baseSpeed = (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (dashTicks > 0) {
            baseSpeed *= 1.55F;
        }
        setSpeed(baseSpeed);
        if (riderJumpInput && isOnGround()) {
            double jumpBoost = getSpecies() == DinoSpecies.VELOCIRAPTOR ? 0.92D : 0.62D;
            Vector3d vel = getDeltaMovement();
            setDeltaMovement(vel.x, jumpBoost, vel.z);
            this.hasImpulse = true;
        }
        super.travel(new Vector3d(strafe, travelVector.y, forward));
    }

    private void travelAerial(PlayerEntity rider, float strafe, float forward) {
        if (riderJumpInput && !isFlying()) {
            setFlying(true);
        }

        if (isFlying()) {
            setNoGravity(true);
            double flySpeed = getSpecies().getSpecialMoveSpeed() * (isStarvingAlert() ? 0.70D : 1.0D);
            Vector3d look = rider.getLookAngle();
            Vector3d motion = getDeltaMovement();

            double targetVx = 0.0D;
            double targetVy = -0.02D;
            double targetVz = 0.0D;

            if (Math.abs(forward) > 0.01F || Math.abs(strafe) > 0.01F) {
                Vector3d right = look.cross(new Vector3d(0, 1, 0)).normalize();
                Vector3d moveDir = look.scale(forward).add(right.scale(-strafe));
                targetVx = moveDir.x * flySpeed;
                targetVy = moveDir.y * flySpeed;
                targetVz = moveDir.z * flySpeed;
            }
            if (riderJumpInput) {
                targetVy += 0.32D;
            } else if (riderDescendInput) {
                targetVy -= 0.36D;
            }

            Vector3d smoothed = lerpVec(motion, new Vector3d(targetVx, targetVy, targetVz), 0.25D);
            setDeltaMovement(smoothed);
            move(MoverType.SELF, getDeltaMovement());

            if (isOnGround() && riderDescendInput) {
                setFlying(false);
                setNoGravity(false);
            }
            this.calculateEntityAnimation(this, false);
        } else {
            setNoGravity(false);
            setSpeed((float) getAttributeValue(Attributes.MOVEMENT_SPEED));
            super.travel(new Vector3d(strafe, 0.0D, forward));
        }
    }

    private void travelAquatic(PlayerEntity rider, float strafe, float forward) {
        setNoGravity(true);
        double swimSpeed = getSpecies().getSpecialMoveSpeed() * (isStarvingAlert() ? 0.70D : 1.0D);
        Vector3d look = rider.getLookAngle();
        Vector3d right = look.cross(new Vector3d(0, 1, 0)).normalize();
        Vector3d moveDir = look.scale(forward).add(right.scale(-strafe));

        double vy = moveDir.y * swimSpeed;
        if (riderJumpInput) {
            vy += 0.30D;
        } else if (riderDescendInput || riderDashInput) {
            vy -= 0.32D;
        }

        Vector3d targetVel = new Vector3d(moveDir.x * swimSpeed, vy, moveDir.z * swimSpeed);
        setDeltaMovement(lerpVec(getDeltaMovement(), targetVel, 0.35D));
        move(MoverType.SELF, getDeltaMovement());
        this.calculateEntityAnimation(this, false);
    }

    private static Vector3d lerpVec(Vector3d from, Vector3d to, double alpha) {
        return new Vector3d(
                from.x + (to.x - from.x) * alpha,
                from.y + (to.y - from.y) * alpha,
                from.z + (to.z - from.z) * alpha
        );
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level.isClientSide) {
            setNoGravity(false);
            setFlying(false);
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier) {
        if (getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AERIAL) {
            return false;
        }
        if (getSpecies() == DinoSpecies.VELOCIRAPTOR && fallDistance < 8.0F) {
            return false;
        }
        return super.causeFallDamage(fallDistance, multiplier);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return getSpecies().isFoodValid(stack);
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity otherParent) {
        return null;
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (!level.isClientSide) {
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    spawnAtLocation(stack);
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DinoAgeTicks", getAgeTicks());
        tag.putBoolean("ElderEligible", isElderEligible());
        tag.putFloat("Hunger", getHunger());
        tag.putInt("AiMode", getAiMode().ordinal());
        tag.putInt("HeartBoosts", getHeartBoosts());
        if (homePos != null) {
            tag.putInt("HomeX", homePos.getX());
            tag.putInt("HomeY", homePos.getY());
            tag.putInt("HomeZ", homePos.getZ());
        }
        ListNBT items = new ListNBT();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                CompoundNBT itemTag = new CompoundNBT();
                itemTag.putByte("Slot", (byte) i);
                items.add(stack.save(itemTag));
            }
        }
        tag.put("DinoInventory", items);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        setAgeTicks(tag.getInt("DinoAgeTicks"));
        setElderEligible(tag.getBoolean("ElderEligible"));
        setHunger(tag.contains("Hunger") ? tag.getFloat("Hunger") : 100.0F);
        setAiMode(DinoAiMode.byIndex(tag.getInt("AiMode")));
        entityData.set(DATA_HEART_BOOSTS, tag.getInt("HeartBoosts"));
        if (tag.contains("HomeX")) {
            homePos = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
        ListNBT items = tag.getList("DinoInventory", 10);
        for (int i = 0; i < items.size(); i++) {
            CompoundNBT itemTag = items.getCompound(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot < inventory.getContainerSize()) {
                inventory.setItem(slot, ItemStack.of(itemTag));
            }
        }
        containerChanged(inventory);
    }

    @Nullable
    @Override
    public Container createMenu(int containerId, PlayerInventory playerInventory, PlayerEntity player) {
        return new DinoMenu(containerId, playerInventory, this);
    }

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "movement", 4, event -> {
            if (getActionTicks() > 0) {
                event.getController().setAnimation(new AnimationBuilder().addAnimation("animation.dino.attack", ILoopType.EDefaultLoopTypes.PLAY_ONCE));
                return PlayState.CONTINUE;
            }
            if (isFlying()) {
                event.getController().setAnimation(new AnimationBuilder().addAnimation("animation.dino.fly", ILoopType.EDefaultLoopTypes.LOOP));
                return PlayState.CONTINUE;
            }
            if (isInWater() && getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AQUATIC) {
                event.getController().setAnimation(new AnimationBuilder().addAnimation("animation.dino.swim", ILoopType.EDefaultLoopTypes.LOOP));
                return PlayState.CONTINUE;
            }
            if (event.isMoving()) {
                event.getController().setAnimation(new AnimationBuilder().addAnimation("animation.dino.walk", ILoopType.EDefaultLoopTypes.LOOP));
                return PlayState.CONTINUE;
            }
            event.getController().setAnimation(new AnimationBuilder().addAnimation("animation.dino.idle", ILoopType.EDefaultLoopTypes.LOOP));
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimationFactory getFactory() {
        return factory;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    private static class DinoFollowOwnerGoal extends Goal {
        private final BaseDinoEntity dino;
        private int timeToRecalcPath;

        DinoFollowOwnerGoal(BaseDinoEntity dino) {
            this.dino = dino;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity owner = dino.getOwner();
            if (owner == null || owner.isSpectator() || dino.isVehicle()) return false;
            if (dino.getAiMode() != DinoAiMode.FOLLOW) return false;
            return dino.distanceToSqr(owner) > 16.0D;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity owner = dino.getOwner();
            return owner != null && dino.getAiMode() == DinoAiMode.FOLLOW && !dino.isVehicle()
                    && dino.distanceToSqr(owner) > 9.0D;
        }

        @Override
        public void start() {
            timeToRecalcPath = 0;
        }

        @Override
        public void tick() {
            LivingEntity owner = dino.getOwner();
            if (owner == null) return;
            dino.getLookControl().setLookAt(owner, 10.0F, dino.getMaxHeadXRot());
            if (--timeToRecalcPath <= 0) {
                timeToRecalcPath = 10;
                double distSq = dino.distanceToSqr(owner);
                if (distSq > 576.0D) {
                    dino.teleportTo(owner.getX() + 1.5D, owner.getY(), owner.getZ() + 1.5D);
                    dino.getNavigation().stop();
                } else {
                    dino.getNavigation().moveTo(owner, 1.15D);
                }
            }
        }
    }

    private static class DinoWanderGoal extends Goal {
        private final BaseDinoEntity dino;
        private int cooldown = 0;

        DinoWanderGoal(BaseDinoEntity dino) {
            this.dino = dino;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (dino.isVehicle() || dino.getAiMode() != DinoAiMode.WANDER) return false;
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            return dino.getRandom().nextInt(40) == 0;
        }

        @Override
        public void start() {
            BlockPos center = dino.homePos != null ? dino.homePos : dino.blockPosition();
            double tx = center.getX() + (dino.getRandom().nextDouble() - 0.5D) * 26.0D;
            double ty = center.getY();
            double tz = center.getZ() + (dino.getRandom().nextDouble() - 0.5D) * 26.0D;
            if (dino.getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AQUATIC && dino.isInWater()) {
                ty = center.getY() + (dino.getRandom().nextDouble() - 0.5D) * 6.0D;
            }
            dino.getNavigation().moveTo(tx, ty, tz, 0.9D);
            cooldown = 80;
        }

        @Override
        public boolean canContinueToUse() {
            return !dino.getNavigation().isDone() && dino.getAiMode() == DinoAiMode.WANDER && !dino.isVehicle();
        }
    }

    private static class DinoMeleeAttackGoal extends MeleeAttackGoal {
        private final BaseDinoEntity dino;

        DinoMeleeAttackGoal(BaseDinoEntity dino, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            super(dino, speedModifier, followingTargetEvenIfNotSeen);
            this.dino = dino;
        }

        @Override
        public boolean canUse() {
            return dino.getGrowthStage().canAttackSmallMobs() && !dino.isVehicle() && super.canUse();
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distToEnemySqr) {
            if (isTimeToAttack() && dino.getBbWidth() * 2.0F + target.getBbWidth() >= dino.distanceTo(target)) {
                dino.triggerActionAnimation(12);
            }
            super.checkAndPerformAttack(target, distToEnemySqr);
        }
    }

    private static class DinoSeekFeedingTroughGoal extends Goal {
        private final BaseDinoEntity dino;
        @Nullable
        private BlockPos targetTrough;
        private int scanCooldown = 0;

        DinoSeekFeedingTroughGoal(BaseDinoEntity dino) {
            this.dino = dino;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!dino.isTame() || dino.isVehicle() || dino.getHunger() >= 65.0F) return false;
            if (dino.getAiMode() == DinoAiMode.STAY) return false;
            if (scanCooldown > 0) {
                scanCooldown--;
                return false;
            }
            scanCooldown = 40;
            BlockPos origin = dino.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-14, -4, -14), origin.offset(14, 4, 14))) {
                TileEntity te = dino.level.getBlockEntity(pos);
                if (te instanceof FeedingTroughBlockEntity && ((FeedingTroughBlockEntity) te).hasFoodFor(dino.getSpecies())) {
                    targetTrough = pos.immutable();
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            if (targetTrough == null || dino.getHunger() >= 85.0F || dino.isVehicle()) {
                return false;
            }
            TileEntity te = dino.level.getBlockEntity(targetTrough);
            return te instanceof FeedingTroughBlockEntity && ((FeedingTroughBlockEntity) te).hasFoodFor(dino.getSpecies());
        }

        @Override
        public void tick() {
            if (targetTrough == null) return;
            double distSq = dino.distanceToSqr(targetTrough.getX() + 0.5D, targetTrough.getY() + 0.5D, targetTrough.getZ() + 0.5D);
            if (distSq > 6.25D) {
                dino.getNavigation().moveTo(targetTrough.getX() + 0.5D, targetTrough.getY(), targetTrough.getZ() + 0.5D, 1.15D);
            } else {
                TileEntity te = dino.level.getBlockEntity(targetTrough);
                if (te instanceof FeedingTroughBlockEntity) {
                    FeedingTroughBlockEntity trough = (FeedingTroughBlockEntity) te;
                    if (trough.consumeFoodFor(dino.getSpecies())) {
                        dino.setHunger(Math.min(100.0F, dino.getHunger() + 35.0F));
                        dino.heal(5.0F);
                        dino.playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
                        if (dino.level instanceof ServerWorld) {
                            ((ServerWorld) dino.level).sendParticles(ParticleTypes.HEART, dino.getX(), dino.getY() + dino.getBbHeight(), dino.getZ(),
                                    4, 0.3D, 0.3D, 0.3D, 0.05D);
                        }
                    }
                    targetTrough = null;
                }
            }
        }
    }
}
