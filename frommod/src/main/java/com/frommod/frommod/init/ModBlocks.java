package com.frommod.frommod.init;

import com.frommod.frommod.FROMmod;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, FROMmod.MOD_ID);

    // Future blocks go here

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
