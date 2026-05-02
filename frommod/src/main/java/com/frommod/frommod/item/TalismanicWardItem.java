package com.frommod.frommod.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Talismanic Ward - Placed/used to create a protective zone.
 * Damages and repels creatures in a radius around the player when activated.
 */
public class TalismanicWardItem extends Item {

    private static final int COOLDOWN = 200; // 10 seconds

    public TalismanicWardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            // Create a protective ward around the player
            level.getEntitiesOfClass(
                net.minecraft.world.entity.monster.Monster.class,
                player.getBoundingBox().inflate(15.0),
                e -> true
            ).forEach(monster -> {
                monster.hurt(level.damageSources().magic(), 8.0F);
                net.minecraft.world.phys.Vec3 away = monster.position()
                    .subtract(player.position()).normalize().scale(3.0);
                monster.setDeltaMovement(away.x, 0.6, away.z);
                // Apply glowing so player can see them
                monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            });

            // Give player brief resistance
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));

            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.getCooldowns().addCooldown(this, COOLDOWN);

            level.playSound(null, player.blockPosition(),
                net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.2F);
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7Right-click to activate a protective ward"));
        tooltip.add(Component.literal("§7Repels and damages nearby creatures"));
        tooltip.add(Component.literal("§cDurability: " + stack.getMaxDamage() + " uses"));
    }
}
