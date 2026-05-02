package com.frommod.frommod.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Wraith — a fast, relentless creature from FROM.
 * Dashes toward the player, deals high damage on first hit,
 * and vanishes briefly when hurt.
 */
public class WraithEntity extends Monster {

    private int dashCooldown = 0;
    private int phaseTimer = 0; // "vanish" duration after being hit

    public WraithEntity(EntityType<? extends WraithEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new WraithDashGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.5D, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    public void tick() {
        super.tick();

        if (dashCooldown > 0) dashCooldown--;

        // Phase/vanish after being hurt
        if (phaseTimer > 0) {
            phaseTimer--;
            this.setInvisible(true);
            this.setNoAi(true);
        } else {
            this.setInvisible(false);
            this.setNoAi(false);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide && phaseTimer <= 0) {
            // Brief phase-out when hit
            phaseTimer = 30; // 1.5 seconds
        }
        return result;
    }

    /**
     * Performs a dash attack toward the target.
     */
    public void dash(LivingEntity target) {
        if (dashCooldown > 0) return;
        Vec3 dir = target.position().subtract(this.position()).normalize();
        this.setDeltaMovement(dir.x * 2.5, 0.3, dir.z * 2.5);
        dashCooldown = 80;
        this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.5F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDERMAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENDERMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }

    // ---- Inner Goal: Wraith dashes at the target ----
    static class WraithDashGoal extends Goal {
        private final WraithEntity wraith;
        private LivingEntity target;

        WraithDashGoal(WraithEntity wraith) {
            this.wraith = wraith;
        }

        @Override
        public boolean canUse() {
            this.target = wraith.getTarget();
            return target != null
                    && wraith.distanceTo(target) > 6.0
                    && wraith.distanceTo(target) < 16.0
                    && wraith.dashCooldown <= 0;
        }

        @Override
        public void start() {
            wraith.dash(target);
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }
    }
}
