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

public record HolyParticleOptions(Vec3 color, float scale, int entityId) implements ParticleOptions {

    public static final StreamCodec<RegistryFriendlyByteBuf, HolyParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, o -> o.color.x,
            ByteBufCodecs.DOUBLE, o -> o.color.y,
            ByteBufCodecs.DOUBLE, o -> o.color.z,
            ByteBufCodecs.FLOAT, HolyParticleOptions::scale,
            ByteBufCodecs.INT, HolyParticleOptions::entityId,
            (x, y, z, s, id) -> new HolyParticleOptions(new Vec3(x, y, z), s, id)
    );

    public static MapCodec<HolyParticleOptions> codec() {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("r").forGetter(o -> o.color.x),
                Codec.DOUBLE.fieldOf("g").forGetter(o -> o.color.y),
                Codec.DOUBLE.fieldOf("b").forGetter(o -> o.color.z),
                Codec.FLOAT.fieldOf("scale").forGetter(HolyParticleOptions::scale),
                Codec.INT.fieldOf("entity_id").forGetter(HolyParticleOptions::entityId)
        ).apply(instance, (r, g, b, s, id) -> new HolyParticleOptions(new Vec3(r, g, b), s, id)));
    }

    @Override
    public ParticleType<HolyParticleOptions> getType() {
        return ModParticles.HOLY_PARTICLE.get();
    }
}