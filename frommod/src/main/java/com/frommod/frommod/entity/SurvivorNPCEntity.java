package com.frommod.frommod.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Colony Survivor NPC - A friendly survivor who offers trade/dialogue.
 * Does not attack players. Flees from monsters.
 */
public class SurvivorNPCEntity extends AbstractVillager {

    private static final String[] DIALOGUES = {
        "Don't go outside after dark. You won't come back.",
        "The talismans... they keep the creatures away. Mostly.",
        "Boyd's been gone three days. I don't think he's coming back.",
        "We tried leaving. The road just... brings you back here.",
        "Have you seen the ones that look like us? Don't trust them.",
        "The warding stones work. I don't know why, but they work.",
    };

    public SurvivorNPCEntity(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this,
                net.minecraft.world.entity.monster.Monster.class, 10.0F, 0.8D, 1.0D));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractVillager.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    public boolean interact(Player player, net.minecraft.world.InteractionHand hand) {
        if (!this.level().isClientSide) {
            int idx = this.random.nextInt(DIALOGUES.length);
            player.sendSystemMessage(Component.literal(
                "§e[Survivor] §f" + DIALOGUES[idx]
            ));
        }
        return true;
    }

    @Override
    public MerchantOffers getOffers() {
        return new MerchantOffers();
    }

    @Override
    protected void updateTrades() {}

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean yes) {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }
}
