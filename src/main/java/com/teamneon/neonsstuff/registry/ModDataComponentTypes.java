package com.teamneon.neonsstuff.registry;

import com.mojang.serialization.Codec;
import com.teamneon.neonsstuff.NeonsStuff;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponentTypes {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, NeonsStuff.MODID);

    public static final net.neoforged.neoforge.registries.DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY =
            DATA_COMPONENT_TYPES.register("energy", () -> DataComponentType.<Integer>builder().persistent(Codec.INT).build());
}