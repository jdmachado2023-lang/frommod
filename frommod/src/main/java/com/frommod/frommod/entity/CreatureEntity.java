package com.frommod.frommod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The Creature — the primary monster of FROM.
 * Hunts players at night, retreats from light sources,
 * and has a terrifying scream ability.
 */
public class CreatureEntity extends Monster {

    private static final EntityDataAccessor<Boolean> ENRAGED =
            SynchedEntityData.defineId(CreatureEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SCREAM_COOLDOWN =
            SynchedEntityData.defineId(CreatureEntity.class, EntityDataSerializers.INT);

    private static final int SCREAM_RANGE = 12;
    private static final int SCREAM_INTERVAL = 200;

    public CreatureEntity(EntityType<? extends CreatureEntity> type, Level level) {
        super(type, level);
        this.setNoAi(false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new CreatureScreamGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ENRAGED, false);
        this.entityData.define(SCREAM_COOLDOWN, 0);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            if (this.level().isDay()) {
                int light = this.level().getMaxLocalRawBrightness(this.blockPosition());
                if (light > 10) {
                    this.setTarget(null);
                    this.getNavigation().moveTo(
                            this.getX() + (this.random.nextDouble() - 0.5) * 20,
                            this.getY(),
                            this.getZ() + (this.random.nextDouble() - 0.5) * 20,
                            1.5D
                    );
                }
            }

            int cd = this.entityData.get(SCREAM_COOLDOWN);
            if (cd > 0) {
                this.entityData.set(SCREAM_COOLDOWN, cd - 1);
            }

            if (this.getHealth() < this.getMaxHealth() * 0.3F && !this.isEnraged()) {
                this.setEnraged(true);
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.38D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(9.0D);
                this.playScreamSound();
            }
        }
    }

    public void scream() {
        if (this.entityData.get(SCREAM_COOLDOWN) > 0) return;

        this.playScreamSound();
        this.entityData.set(SCREAM_COOLDOWN, SCREAM_INTERVAL);

        if (!this.level().isClientSide) {
            this.level().getEntitiesOfClass(Player.class,
                    this.getBoundingBox().inflate(SCREAM_RANGE), p -> true)
                    .forEach(player -> {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.DARKNESS, 80, 0));
                    });
        }
    }

    private void playScreamSound() {
        this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.6F + this.random.nextFloat() * 0.2F);
    }

    public boolean isEnraged() {
        return this.entityData.get(ENRAGED);
    }

    public void setEnraged(boolean enraged) {
        this.entityData.set(ENRAGED, enraged);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
        return level.getRawBrightness(this.blockPosition(), 0) <= 4
                && super.checkSpawnRules(level, reason);
    }

    @Override
    public boolean isPreventingPlayerRest(Player player) {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.WARDEN_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) { return SoundEvents.WARDEN_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", this.isEnraged());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setEnraged(tag.getBoolean("Enraged"));
    }

    static class CreatureScreamGoal extends Goal {
        private final CreatureEntity creature;
        private int cooldown = 0;

        CreatureScreamGoal(CreatureEntity creature) {
            this.creature = creature;
        }

        @Override
        public boolean canUse() {
            return this.creature.getTarget() != null && cooldown <= 0;
        }

        @Override
        public void start() {
            this.creature.scream();
            cooldown = 200;
        }

        @Override
        public void tick() {
            if (cooldown > 0) cooldown--;
        }
    }
}
