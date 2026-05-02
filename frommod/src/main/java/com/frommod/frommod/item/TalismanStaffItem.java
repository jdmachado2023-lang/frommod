package com.frommod.frommod.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;

/**
 * Talisman Staff - Right-click to repel nearby creatures with a burst of light.
 */
public class TalismanStaffItem extends SwordItem {

    private static final int COOLDOWN_TICKS = 100;

    public TalismanStaffItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            // Grant temporary night vision and glowing to player
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 200, 0));
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));

            // Repel nearby monsters
            level.getEntitiesOfClass(
                net.minecraft.world.entity.monster.Monster.class,
                player.getBoundingBox().inflate(10.0),
                e -> true
            ).forEach(monster -> {
                net.minecraft.world.phys.Vec3 away = monster.position()
                    .subtract(player.position()).normalize().scale(2.0);
                monster.setDeltaMovement(away.x, 0.5, away.z);
                monster.hurt(level.damageSources().magic(), 4.0F);
            });

            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }

        return InteractionResultHolder.success(stack);
    }
}
