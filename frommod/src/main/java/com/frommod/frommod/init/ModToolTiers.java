package com.frommod.frommod.init;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public class ModToolTiers {

    public static final Tier DARK_IRON = new ForgeTier(
            4,          // harvest level
            1800,       // uses (durability)
            9.0F,       // speed
            3.5F,       // attack damage bonus
            15,         // enchantability
            net.minecraft.tags.BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModItems.DARK_IRON_INGOT.get())
    );

    public static final Tier TALISMANIC = new ForgeTier(
            3,
            600,
            6.0F,
            2.0F,
            22,
            net.minecraft.tags.BlockTags.NEEDS_IRON_TOOL,
            () -> Ingredient.of(ModItems.TALISMANIC_CRYSTAL.get())
    );
}
