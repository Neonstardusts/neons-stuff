package com.teamneon.neonsstuff.registry;

import com.teamneon.neonsstuff.NeonsStuff;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, NeonsStuff.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BLASTER_SHOOT = registerSound("blaster_shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLASTER_HIT = registerSound("blaster_hit");

    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(NeonsStuff.MODID, name)));
    }
}