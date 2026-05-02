package com.frommod.frommod.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * The Watcher — stands eerily still, stares at players,
 * and attacks if approached too closely or looked at.
 * Does not move toward the player unless provoked.
 */
public class WatcherEntity extends Monster {

    private int stareTimer = 0;
    private Player watchedPlayer = null;

    public WatcherEntity(EntityType<? extends WatcherEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.4D, false));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 20.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                // Only target players who are within 5 blocks
                Player p = WatcherEntity.this.level()
                        .getNearestPlayer(WatcherEntity.this, 5.0D);
                return p != null;
            }
        });
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 25.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            // Find nearest player in range to stare at
            Player nearest = this.level().getNearestPlayer(this, 20.0D);

            if (nearest != null) {
                watchedPlayer = nearest;
                stareTimer++;

                // After 3 seconds of staring, apply nausea to the player
                if (stareTimer == 60) {
                    nearest.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                    this.playSound(SoundEvents.WITCH_AMBIENT, 1.5F, 0.5F);
                }

                // After 5 seconds, trigger attack
                if (stareTimer == 100) {
                    this.setTarget(nearest);
                    stareTimer = 0;
                }
            } else {
                watchedPlayer = null;
                stareTimer = 0;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITCH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }
}
