package com.frommod.frommod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Colony Radio - Used to communicate lore/story messages.
 * Displays cryptic messages inspired by the FROM series.
 */
public class ColonyRadioItem extends Item {

    private static final String[] MESSAGES = {
        "§c[STATIC] ...they come at night... don't leave the light...",
        "§c[RADIO] Colony Beacon is active. Stay inside after dark.",
        "§c[STATIC] ...the trees... something is in the trees...",
        "§c[RADIO] If anyone can hear this - the talismans work. USE THEM.",
        "§c[STATIC] ...Boyd says the road loops... we can't leave...",
        "§c[RADIO] Day 47. We lost two more last night. The screaming...",
        "§c[STATIC] ...what ARE they? They look almost human but...",
        "§c[RADIO] The warding stones repel them. Craft as many as you can.",
    };

    public ColonyRadioItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            int idx = level.random.nextInt(MESSAGES.length);
            player.sendSystemMessage(Component.literal(MESSAGES[idx]));
            player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.5F, 0.8F);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7Right-click to tune in to colony broadcasts"));
        tooltip.add(Component.literal("§8\"Don't go outside at night.\""));
    }
}
