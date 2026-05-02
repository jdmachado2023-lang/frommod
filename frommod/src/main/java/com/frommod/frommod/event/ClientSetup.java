package com.frommod.frommod.event;

import com.frommod.frommod.FROMmod;
import com.frommod.frommod.init.ModEntityTypes;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = FROMmod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Register entity renderers
        // Using ZombieRenderer as placeholder - entities will appear with zombie model/texture
        // Replace with custom renderers once you have custom models
        EntityRenderers.register(ModEntityTypes.CREATURE.get(),
                ctx -> new ZombieRenderer(ctx));
        EntityRenderers.register(ModEntityTypes.WATCHER.get(),
                ctx -> new ZombieRenderer(ctx));
        EntityRenderers.register(ModEntityTypes.WRAITH.get(),
                ctx -> new ZombieRenderer(ctx));
        EntityRenderers.register(ModEntityTypes.ABOMINATION.get(),
                ctx -> new ZombieRenderer(ctx));
        EntityRenderers.register(ModEntityTypes.MIMIC.get(),
                ctx -> new ZombieRenderer(ctx));
        EntityRenderers.register(ModEntityTypes.SURVIVOR_NPC.get(),
                ctx -> new net.minecraft.client.renderer.entity.VillagerRenderer(ctx));
    }
}
