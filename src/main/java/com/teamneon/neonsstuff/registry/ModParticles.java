package com.teamneon.neonsstuff.registry;

import com.teamneon.neonsstuff.NeonsStuff;
import com.teamneon.neonsstuff.particles.HolyParticleOptions;
import com.teamneon.neonsstuff.particles.NeonParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, NeonsStuff.MODID);

    public static final DeferredHolder<ParticleType<?>, ParticleType<NeonParticleOptions>> NEON_PARTICLE =
            PARTICLE_TYPES.register("neon_particle", () -> new ParticleType<>(false) {
                @Override
                public com.mojang.serialization.MapCodec<NeonParticleOptions> codec() {
                    // Return the MapCodec directly
                    return NeonParticleOptions.CODEC.fieldOf("options");
                }

                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, NeonParticleOptions> streamCodec() {
                    return NeonParticleOptions.STREAM_CODEC;
                }
            });

    // Inside ModParticles.java
    public static final DeferredHolder<ParticleType<?>, ParticleType<HolyParticleOptions>> HOLY_PARTICLE =
            PARTICLE_TYPES.register("holy_particle", () -> new ParticleType<>(false) {
                @Override
                public com.mojang.serialization.MapCodec<HolyParticleOptions> codec() {
                    return HolyParticleOptions.codec(); // Removed parameter
                }

                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, HolyParticleOptions> streamCodec() {
                    return HolyParticleOptions.STREAM_CODEC;
                }
            });
}