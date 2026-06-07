package com.teamneon.neonsstuff.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.phys.Vec3;
import com.teamneon.neonsstuff.registry.ModParticles;

// Removed 'branches' from the record
public record NeonParticleOptions(Vec3 color, float scale, int lifetime) implements ParticleOptions {

    public static final StreamCodec<RegistryFriendlyByteBuf, NeonParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, o -> o.color.x,
            ByteBufCodecs.DOUBLE, o -> o.color.y,
            ByteBufCodecs.DOUBLE, o -> o.color.z,
            ByteBufCodecs.FLOAT, NeonParticleOptions::scale,
            ByteBufCodecs.INT, NeonParticleOptions::lifetime,
            (x, y, z, s, l) -> new NeonParticleOptions(new Vec3(x, y, z), s, l)
    );

    public static MapCodec<NeonParticleOptions> codec(ParticleType<NeonParticleOptions> type) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("r").forGetter(o -> o.color.x),
                Codec.DOUBLE.fieldOf("g").forGetter(o -> o.color.y),
                Codec.DOUBLE.fieldOf("b").forGetter(o -> o.color.z),
                Codec.FLOAT.fieldOf("scale").forGetter(NeonParticleOptions::scale),
                Codec.INT.fieldOf("lifetime").forGetter(NeonParticleOptions::lifetime)
        ).apply(instance, (r, g, b, s, l) -> new NeonParticleOptions(new Vec3(r, g, b), s, l)));
    }

    public static final Codec<NeonParticleOptions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("r").forGetter(o -> o.color.x),
            Codec.DOUBLE.fieldOf("g").forGetter(o -> o.color.y),
            Codec.DOUBLE.fieldOf("b").forGetter(o -> o.color.z),
            Codec.FLOAT.fieldOf("scale").forGetter(NeonParticleOptions::scale),
            Codec.INT.fieldOf("lifetime").forGetter(NeonParticleOptions::lifetime)
    ).apply(instance, (r, g, b, s, l) -> new NeonParticleOptions(new Vec3(r, g, b), s, l)));

    @Override
    public ParticleType<NeonParticleOptions> getType() {
        return ModParticles.NEON_PARTICLE.get();
    }
}