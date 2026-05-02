package com.frommod.frommod.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Colony Rifle - A powerful ranged weapon.
 * Uses arrows as ammo. Fires with high velocity and damage.
 */
public class ColonyRifleItem extends Item {

    private static final int COOLDOWN_TICKS = 25; // ~1.25 seconds between shots

    public ColonyRifleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Check for arrows in inventory
        boolean hasAmmo = player.isCreative() || findArrow(player) != null;
        if (!hasAmmo) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            // Fire an arrow with high velocity
            Arrow arrow = new Arrow(level, player);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.5F, 0.5F);
            arrow.setBaseDamage(8.0); // Much higher than vanilla
            arrow.setCritArrow(true);
            level.addFreshEntity(arrow);

            // Consume arrow
            if (!player.isCreative()) {
                ItemStack ammo = findArrow(player);
                if (ammo != null) ammo.shrink(1);
            }

            // Sound
            player.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 0.8F + level.random.nextFloat() * 0.2F);

            // Damage the rifle
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }

        return InteractionResultHolder.success(stack);
    }

    private ItemStack findArrow(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(Items.ARROW)) return s;
        }
        return null;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }
}
