package com.frommod.frommod.init;

import com.frommod.frommod.FROMmod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, FROMmod.MOD_ID);

    // We reuse vanilla sounds for now - these are placeholders for custom sounds
    public static final RegistryObject<SoundEvent> CREATURE_SCREAM =
            SOUND_EVENTS.register("creature_scream",
                    () -> SoundEvent.createVariableRangeEvent(
                            new ResourceLocation(FROMmod.MOD_ID, "creature_scream")));

    public static final RegistryObject<SoundEvent> WRAITH_DASH =
            SOUND_EVENTS.register("wraith_dash",
                    () -> SoundEvent.createVariableRangeEvent(
                            new ResourceLocation(FROMmod.MOD_ID, "wraith_dash")));

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
