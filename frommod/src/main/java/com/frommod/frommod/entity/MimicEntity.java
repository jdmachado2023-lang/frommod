package com.frommod.frommod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The Mimic — disguises itself as a passive entity until within attack range.
 * Switches to attack mode when the player gets too close or attacks it.
 */
public class MimicEntity extends Monster {

    private static final EntityDataAccessor<Boolean> DISGUISED =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.BOOLEAN);

    private int disguiseCooldown = 0;

    public MimicEntity(EntityType<? extends MimicEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3D, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 16.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false) {
            @Override
            public boolean canUse() {
                // Only reveal and target when player is within 4 blocks
                Player p = MimicEntity.this.level()
                        .getNearestPlayer(MimicEntity.this, 4.0D);
                if (p != null) {
                    MimicEntity.this.reveal();
                    return true;
                }
                return false;
            }
        });
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 35.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ARMOR, 3.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DISGUISED, true);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            if (disguiseCooldown > 0) {
                disguiseCooldown--;
            }

            // Re-disguise if no target and disguise is not on cooldown
            if (this.getTarget() == null && !this.isDisguised() && disguiseCooldown <= 0) {
                this.setDisguised(true);
            }
        }
    }

    public void reveal() {
        if (!this.isDisguised()) return;
        this.setDisguised(false);
        this.playSound(SoundEvents.WITCH_CELEBRATE, 1.5F, 0.6F);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.38D);
        disguiseCooldown = 400;
    }

    public boolean isDisguised() {
        return this.entityData.get(DISGUISED);
    }

    public void setDisguised(boolean disguised) {
        this.entityData.set(DISGUISED, disguised);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        this.reveal();
        return super.hurt(source, amount);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isDisguised() ? SoundEvents.VILLAGER_AMBIENT : SoundEvents.WITCH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Disguised", this.isDisguised());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDisguised(tag.getBoolean("Disguised"));
    }
}
