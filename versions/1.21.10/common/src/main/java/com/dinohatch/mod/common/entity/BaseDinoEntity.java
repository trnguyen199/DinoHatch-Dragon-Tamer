package com.dinohatch.mod.common.entity;

import com.dinohatch.mod.DinoHatchConfig;
import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.block.FeedingTroughBlockEntity;
import com.dinohatch.mod.common.data.DinoAiMode;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.menu.DinoMenu;
import com.dinohatch.mod.common.registry.ModItems;
import com.dinohatch.mod.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animatable.processing.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.UUID;

public abstract class BaseDinoEntity extends TamableAnimal implements GeoEntity, ContainerListener, HasCustomInventoryScreen, MenuProvider {
    public static final int SLOT_SADDLE = 0;
    public static final int SLOT_ARMOR = 1;
    public static final int CARGO_SLOTS = 15;
    public static final int TOTAL_SLOTS = 2 + CARGO_SLOTS;

    private static final EntityDataAccessor<Integer> DATA_AGE_TICKS =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ELDER_ELIGIBLE =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_HUNGER =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_AI_MODE =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ARMORED =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_HEART_BOOSTS =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SKILL_COOLDOWN =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ACTION_TICKS =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FLYING =
            SynchedEntityData.defineId(BaseDinoEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation GROWTH_HEALTH_MOD = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "growth_health");
    private static final ResourceLocation GROWTH_DAMAGE_MOD = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "growth_damage");
    private static final ResourceLocation GROWTH_SPEED_MOD = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "growth_speed");
    private static final ResourceLocation HEART_HEALTH_MOD = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "heart_health");
    private static final ResourceLocation HEART_SPEED_MOD = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "heart_speed");
    private static final ResourceLocation ARMOR_MOD = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "dino_armor");
    private static final ResourceLocation STARVING_SPEED_MOD = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "starving_speed");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected final SimpleContainer inventory = new SimpleContainer(TOTAL_SLOTS);

    @Nullable
    private BlockPos homePos;
    private int hungerAlertTicker = 0;
    private int starvationDamageTicker = 0;
    private int dashTicks = 0;
    private GrowthStage lastSyncedStage = GrowthStage.HATCHLING;

    // Rider transient input state (updated via network packet & local prediction)
    protected boolean riderJumpInput = false;
    protected boolean riderDescendInput = false;
    protected boolean riderDashInput = false;

    protected BaseDinoEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.inventory.addListener(this);
    }

    public abstract DinoSpecies getSpecies();

    public static AttributeSupplier.Builder createSpeciesAttributes(DinoSpecies species) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, species.getBaseHealth())
                .add(Attributes.MOVEMENT_SPEED, species.getBaseSpeed())
                .add(Attributes.ATTACK_DAMAGE, species.getBaseAttackDamage())
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SCALE, GrowthStage.HATCHLING.getScale());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AGE_TICKS, 0);
        builder.define(DATA_ELDER_ELIGIBLE, false);
        builder.define(DATA_HUNGER, 100.0F);
        builder.define(DATA_AI_MODE, DinoAiMode.FOLLOW.ordinal());
        builder.define(DATA_SADDLED, false);
        builder.define(DATA_ARMORED, false);
        builder.define(DATA_HEART_BOOSTS, 0);
        builder.define(DATA_SKILL_COOLDOWN, 0);
        builder.define(DATA_ACTION_TICKS, 0);
        builder.define(DATA_FLYING, false);
    }

    @Override
    protected void registerGoals() {
        if (getSpecies().getLocomotionType() != DinoSpecies.LocomotionType.AQUATIC) {
            this.goalSelector.addGoal(1, new FloatGoal(this));
        }
        this.goalSelector.addGoal(2, new DinoSeekFeedingTroughGoal(this));
        this.goalSelector.addGoal(3, new DinoMeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(4, new DinoFollowOwnerGoal(this));
        this.goalSelector.addGoal(5, new DinoWanderGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
    }

    public void initializeHatchling(@Nullable UUID ownerUuid) {
        if (ownerUuid != null) {
            this.setTame(true, true);
            this.setOwnerReference(EntityReference.of(ownerUuid));
        }
        this.setAgeTicks(0);
        this.setHunger(100.0F);
        this.setAiMode(DinoAiMode.FOLLOW);
        this.homePos = this.blockPosition();
        this.refreshGrowthAndModifiers();
        this.setHealth(this.getMaxHealth());
    }

    // --- Synced Getters & Setters ---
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
        entityData.set(DATA_HUNGER, Math.clamp(hunger, 0.0F, 100.0F));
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

    public SimpleContainer getInventory() {
        return inventory;
    }

    public boolean isStarvingAlert() {
        return getHunger() < 25.0F;
    }

    public boolean canUseSpecialSkill() {
        return getHunger() >= 25.0F && getSkillCooldown() <= 0 && getGrowthStage().canMount();
    }

    @Override
    public void containerChanged(Container container) {
        if (!level().isClientSide()) {
            boolean saddled = inventory.getItem(SLOT_SADDLE).is(ModItems.PREHISTORIC_SADDLE.get());
            boolean armored = inventory.getItem(SLOT_ARMOR).is(ModItems.PREHISTORIC_ARMOR.get());
            entityData.set(DATA_SADDLED, saddled);
            entityData.set(DATA_ARMORED, armored);
            refreshGrowthAndModifiers();
        }
    }

    public void refreshGrowthAndModifiers() {
        GrowthStage stage = getGrowthStage();
        double mult = stage.getStatMultiplier();

        AttributeInstance scaleAttr = getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(stage.getScale());
        }

        AttributeInstance maxHealth = getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(GROWTH_HEALTH_MOD);
            maxHealth.addPermanentModifier(new AttributeModifier(GROWTH_HEALTH_MOD, mult - 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            maxHealth.removeModifier(HEART_HEALTH_MOD);
            if (getHeartBoosts() > 0) {
                maxHealth.addPermanentModifier(new AttributeModifier(HEART_HEALTH_MOD, getHeartBoosts() * 0.10D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }

        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.removeModifier(GROWTH_DAMAGE_MOD);
            damage.addPermanentModifier(new AttributeModifier(GROWTH_DAMAGE_MOD, mult - 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }

        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(GROWTH_SPEED_MOD);
            speed.addPermanentModifier(new AttributeModifier(GROWTH_SPEED_MOD, (mult - 1.0D) * 0.6D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            speed.removeModifier(HEART_SPEED_MOD);
            if (getHeartBoosts() > 0) {
                speed.addPermanentModifier(new AttributeModifier(HEART_SPEED_MOD, getHeartBoosts() * 0.05D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
            speed.removeModifier(STARVING_SPEED_MOD);
            if (isStarvingAlert()) {
                speed.addTransientModifier(new AttributeModifier(STARVING_SPEED_MOD, -0.30D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        AttributeInstance armor = getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.removeModifier(ARMOR_MOD);
            if (isArmored()) {
                armor.addPermanentModifier(new AttributeModifier(ARMOR_MOD, 8.0D, AttributeModifier.Operation.ADD_VALUE));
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

        if (!level().isClientSide()) {
            // Growth progression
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
                if (getOwner() instanceof ServerPlayer owner && owner.distanceToSqr(this) < 1024.0D) {
                    owner.displayClientMessage(Component.translatable("message.dinohatch.dino_evolved",
                            getDisplayName(), current.getDisplayName()), true);
                }
                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + getBbHeight(), getZ(),
                            12, 0.5D, 0.5D, 0.5D, 0.1D);
                }
            }

            // Gentle wing glide when an aerial dino is dismounted mid-air
            if (!isVehicle() && getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AERIAL && !onGround()) {
                Vec3 vel = getDeltaMovement();
                if (vel.y < -0.14D) {
                    setDeltaMovement(vel.x, -0.14D, vel.z);
                }
            }

            // Cooldowns
            if (getSkillCooldown() > 0) {
                setSkillCooldown(getSkillCooldown() - 1);
            }
            if (getActionTicks() > 0) {
                entityData.set(DATA_ACTION_TICKS, getActionTicks() - 1);
            }
            if (dashTicks > 0) {
                dashTicks--;
            }

            // Hunger drain
            tickHunger();

            // Periodic speed modifier refresh for starvation threshold
            if (tickCount % 20 == 0) {
                refreshGrowthAndModifiers();
            }

            // Species passive rider buffs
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
                playSound(getAmbientSound() != null ? getAmbientSound() : SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).whineSound().value(), 0.9F, 0.85F);
                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SMOKE, getX(), getY() + getBbHeight() + 0.3D, getZ(),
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
                hurt(damageSources().starve(), 1.0F);
            }
        } else {
            starvationDamageTicker = 0;
        }
    }

    protected void applyRiderPassives() {
        // Implemented by subclasses (e.g. Ignis Wyvern Fire Resistance, Plesiosaur Water Breathing)
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!isTame()) {
            return super.mobInteract(player, hand);
        }

        // Shift + Right-click opens Entity UI
        if (player.isShiftKeyDown()) {
            if (!level().isClientSide() && isOwnedBy(player) && player instanceof ServerPlayer serverPlayer) {
                openCustomInventoryScreen(serverPlayer);
            }
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        // Ancient Heart boost / growth acceleration
        if (stack.is(ModItems.ANCIENT_HEART.get()) && isOwnedBy(player)) {
            if (!level().isClientSide()) {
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
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                playSound(SoundEvents.TOTEM_USE, 0.8F, 1.2F);
                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(),
                            10, 0.4D, 0.4D, 0.4D, 0.1D);
                }
            }
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        // Feeding valid food
        if (getSpecies().isFoodValid(stack) && isOwnedBy(player)) {
            if (!level().isClientSide()) {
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
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
                    if (level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight() * 0.8D, getZ(),
                                5, 0.3D, 0.3D, 0.3D, 0.05D);
                    }
                }
            }
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        // Quick-equip Prehistoric Saddle
        if (stack.is(ModItems.PREHISTORIC_SADDLE.get()) && isOwnedBy(player)) {
            if (!getGrowthStage().canMount()) {
                if (!level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("message.dinohatch.too_young_to_saddle"), true);
                }
                return InteractionResult.FAIL;
            }
            if (!isSaddled()) {
                if (!level().isClientSide()) {
                    inventory.setItem(SLOT_SADDLE, stack.copyWithCount(1));
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    playSound(SoundEvents.HORSE_SADDLE.value(), 1.0F, 1.0F);
                }
                return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
        }

        // Mounting
        if (isOwnedBy(player) && stack.isEmpty()) {
            if (!getGrowthStage().canMount()) {
                if (!level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("message.dinohatch.too_young_to_ride"), true);
                }
                return InteractionResult.FAIL;
            }
            if (!isSaddled()) {
                if (!level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("message.dinohatch.needs_saddle"), true);
                }
                return InteractionResult.FAIL;
            }
            if (!level().isClientSide()) {
                player.startRiding(this);
            }
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (!level().isClientSide() && isOwnedBy(player) && player instanceof ServerPlayer serverPlayer) {
            Services.PLATFORM.openEntityMenu(serverPlayer, this, this.getId());
        }
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = getFirstPassenger();
        if (first instanceof Player player && isOwnedBy(player) && isSaddled()) {
            return player;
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
        // Implemented by subclasses
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isAlive() && isVehicle() && getControllingPassenger() instanceof Player rider) {
            this.setYRot(rider.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(rider.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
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
            this.calculateEntityAnimation(false);
            return;
        }
        super.travel(travelVector);
    }

    private void travelTerrestrial(Player rider, float strafe, float forward, Vec3 travelVector) {
        float baseSpeed = (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (dashTicks > 0) {
            baseSpeed *= 1.55F;
        }
        setSpeed(baseSpeed);
        if (riderJumpInput && onGround()) {
            double jumpBoost = getSpecies() == DinoSpecies.VELOCIRAPTOR ? 0.92D : 0.62D;
            Vec3 vel = getDeltaMovement();
            setDeltaMovement(vel.x, jumpBoost, vel.z);
            this.hasImpulse = true;
        }
        super.travel(new Vec3(strafe, travelVector.y, forward));
    }

    private void travelAerial(Player rider, float strafe, float forward) {
        if (riderJumpInput && !isFlying()) {
            setFlying(true);
        }

        if (isFlying()) {
            setNoGravity(true);
            double flySpeed = getSpecies().getSpecialMoveSpeed() * (isStarvingAlert() ? 0.70D : 1.0D);
            Vec3 look = rider.getLookAngle();
            Vec3 motion = getDeltaMovement();

            double targetVx = 0.0D;
            double targetVy = -0.02D; // gentle hover
            double targetVz = 0.0D;

            if (Math.abs(forward) > 0.01F || Math.abs(strafe) > 0.01F) {
                Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
                Vec3 moveDir = look.scale(forward).add(right.scale(-strafe));
                targetVx = moveDir.x * flySpeed;
                targetVy = moveDir.y * flySpeed;
                targetVz = moveDir.z * flySpeed;
            }
            if (riderJumpInput) {
                targetVy += 0.32D;
            } else if (riderDescendInput) {
                targetVy -= 0.36D;
            }

            Vec3 smoothed = motion.lerp(new Vec3(targetVx, targetVy, targetVz), 0.25D);
            setDeltaMovement(smoothed);
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());

            if (onGround() && riderDescendInput) {
                setFlying(false);
                setNoGravity(false);
            }
            this.calculateEntityAnimation(false);
        } else {
            setNoGravity(false);
            setSpeed((float) getAttributeValue(Attributes.MOVEMENT_SPEED));
            super.travel(new Vec3(strafe, 0.0D, forward));
        }
    }

    private void travelAquatic(Player rider, float strafe, float forward) {
        setNoGravity(true);
        double swimSpeed = getSpecies().getSpecialMoveSpeed() * (isStarvingAlert() ? 0.70D : 1.0D);
        Vec3 look = rider.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 moveDir = look.scale(forward).add(right.scale(-strafe));

        double vy = moveDir.y * swimSpeed;
        if (riderJumpInput) {
            vy += 0.30D;
        } else if (riderDescendInput || riderDashInput) {
            vy -= 0.32D;
        }

        Vec3 targetVel = new Vec3(moveDir.x * swimSpeed, vy, moveDir.z * swimSpeed);
        setDeltaMovement(getDeltaMovement().lerp(targetVel, 0.35D));
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        this.calculateEntityAnimation(false);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide()) {
            setNoGravity(false);
            setFlying(false);
        }
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        if (getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AERIAL) {
            return false;
        }
        if (getSpecies() == DinoSpecies.VELOCIRAPTOR && fallDistance < 8.0F) {
            return false;
        }
        return super.causeFallDamage(fallDistance, multiplier, source);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return getSpecies().isFoodValid(stack);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Override
    protected void dropEquipment(ServerLevel serverLevel) {
        super.dropEquipment(serverLevel);
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                spawnAtLocation(serverLevel, stack);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DinoAgeTicks", getAgeTicks());
        output.putBoolean("ElderEligible", isElderEligible());
        output.putFloat("Hunger", getHunger());
        output.putInt("AiMode", getAiMode().ordinal());
        output.putInt("HeartBoosts", getHeartBoosts());
        if (homePos != null) {
            output.putInt("HomeX", homePos.getX());
            output.putInt("HomeY", homePos.getY());
            output.putInt("HomeZ", homePos.getZ());
        }
        ValueOutput.TypedOutputList<ItemStackWithSlot> items = output.list("DinoInventory", ItemStackWithSlot.CODEC);
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                items.add(new ItemStackWithSlot(i, stack));
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setAgeTicks(input.getIntOr("DinoAgeTicks", 0));
        setElderEligible(input.getBooleanOr("ElderEligible", false));
        setHunger(input.getFloatOr("Hunger", 100.0F));
        setAiMode(DinoAiMode.byIndex(input.getIntOr("AiMode", 0)));
        entityData.set(DATA_HEART_BOOSTS, input.getIntOr("HeartBoosts", 0));
        if (input.getInt("HomeX").isPresent()) {
            homePos = new BlockPos(input.getIntOr("HomeX", 0), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
        for (ItemStackWithSlot entry : input.listOrEmpty("DinoInventory", ItemStackWithSlot.CODEC)) {
            if (entry.isValidInContainer(inventory.getContainerSize())) {
                inventory.setItem(entry.slot(), entry.stack());
            }
        }
        containerChanged(inventory);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DinoMenu(containerId, playerInventory, this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<BaseDinoEntity>("movement", 4, state -> {
            BaseDinoEntity entity = state.animatable();
            if (entity.getActionTicks() > 0) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("animation.dino.attack"));
            }
            if (entity.isFlying()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.dino.fly"));
            }
            if (entity.isInWater() && entity.getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AQUATIC) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.dino.swim"));
            }
            if (state.isMoving()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.dino.walk"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.dino.idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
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

    // --- Custom AI Goals ---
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
        protected void checkAndPerformAttack(LivingEntity target) {
            if (isTimeToAttack() && dino.isWithinMeleeAttackRange(target)) {
                dino.triggerActionAnimation(12);
            }
            super.checkAndPerformAttack(target);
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
                if (dino.level().getBlockEntity(pos) instanceof FeedingTroughBlockEntity trough && trough.hasFoodFor(dino.getSpecies())) {
                    targetTrough = pos.immutable();
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return targetTrough != null && dino.getHunger() < 85.0F && !dino.isVehicle()
                    && dino.level().getBlockEntity(targetTrough) instanceof FeedingTroughBlockEntity trough
                    && trough.hasFoodFor(dino.getSpecies());
        }

        @Override
        public void tick() {
            if (targetTrough == null) return;
            double distSq = dino.distanceToSqr(targetTrough.getCenter());
            if (distSq > 6.25D) {
                dino.getNavigation().moveTo(targetTrough.getX() + 0.5D, targetTrough.getY(), targetTrough.getZ() + 0.5D, 1.15D);
            } else if (dino.level().getBlockEntity(targetTrough) instanceof FeedingTroughBlockEntity trough) {
                if (trough.consumeFoodFor(dino.getSpecies())) {
                    dino.setHunger(Math.min(100.0F, dino.getHunger() + 35.0F));
                    dino.heal(5.0F);
                    dino.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
                    if (dino.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.HEART, dino.getX(), dino.getY() + dino.getBbHeight(), dino.getZ(),
                                4, 0.3D, 0.3D, 0.3D, 0.05D);
                    }
                }
                targetTrough = null;
            }
        }
    }
}
