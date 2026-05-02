package com.frommod.frommod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/**
 * The Abomination — a massive boss creature.
 * Displays a boss bar, smashes the ground, spawns smaller creatures,
 * and has multiple attack phases.
 */
public class AbominationEntity extends Monster {

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.literal("The Abomination"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private int groundSmashCooldown = 0;
    private int spawnCooldown = 0;
    private int phase = 1;

    public AbominationEntity(EntityType<? extends AbominationEntity> type, Level level) {
        super(type, level);
        this.xpReward = 150;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.85D, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 16.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FOLLOW_RANGE, 30.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            // Update boss bar
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

            // Phase transitions
            float healthPct = this.getHealth() / this.getMaxHealth();
            if (healthPct < 0.5F && phase == 1) {
                phase = 2;
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(20.0D);
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.30D);
                this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.0F, 0.4F);
            }
            if (healthPct < 0.25F && phase == 2) {
                phase = 3;
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.36D);
                this.playSound(SoundEvents.WARDEN_DEATH, 2.0F, 0.5F);
            }

            // Ground smash attack
            if (groundSmashCooldown > 0) {
                groundSmashCooldown--;
            } else if (this.getTarget() != null && this.distanceTo(this.getTarget()) < 5.0) {
                performGroundSmash();
                groundSmashCooldown = phase == 3 ? 60 : 100;
            }

            // Spawn minions in phase 2+
            if (phase >= 2) {
                if (spawnCooldown > 0) {
                    spawnCooldown--;
                } else {
                    spawnMinions();
                    spawnCooldown = 300;
                }
            }
        }
    }

    private void performGroundSmash() {
        // Damage and knock back players in a radius
        this.level().getEntitiesOfClass(Player.class,
                this.getBoundingBox().inflate(6.0), p -> true)
                .forEach(player -> {
                    player.hurt(this.damageSources().mobAttack(this), (float)(phase * 5));
                    // Knock up
                    player.setDeltaMovement(
                            player.getDeltaMovement().x,
                            0.8,
                            player.getDeltaMovement().z
                    );
                });

        // Break nearby blocks
        if (!this.level().isClientSide) {
            BlockPos center = this.blockPosition();
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos pos = center.offset(dx, -1, dz);
                    if (this.level().getBlockState(pos).is(Blocks.GRASS_BLOCK)
                            || this.level().getBlockState(pos).is(Blocks.DIRT)) {
                        this.level().setBlock(pos, Blocks.COARSE_DIRT.defaultBlockState(), 3);
                    }
                }
            }
        }

        this.playSound(SoundEvents.GENERIC_EXPLODE, 2.0F, 0.6F);
    }

    private void spawnMinions() {
        if (!this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                CreatureEntity minion = new CreatureEntity(
                        com.frommod.frommod.init.ModEntityTypes.CREATURE.get(), this.level());
                double ox = (this.random.nextDouble() - 0.5) * 8;
                double oz = (this.random.nextDouble() - 0.5) * 8;
                minion.setPos(this.getX() + ox, this.getY(), this.getZ() + oz);
                this.level().addFreshEntity(minion);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }
}
