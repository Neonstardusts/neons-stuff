package com.teamneon.neonsstuff;

import com.teamneon.neonsstuff.particles.HolyParticle;
import com.teamneon.neonsstuff.particles.NeonParticle;
import com.teamneon.neonsstuff.registry.ModBlockEntities;
import com.teamneon.neonsstuff.registry.ModParticles;
import com.teamneon.neonsstuff.client.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@Mod(value = NeonsStuff.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = NeonsStuff.MODID, value = Dist.CLIENT)
public class NeonsStuffClient {

    @SubscribeEvent
    public static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        // Register your existing conveyor
        event.registerBlockEntityRenderer(ModBlockEntities.NEON_CONVEYER.get(), NeonConveyerRenderer::new);

        // Register your new hologram block entity
        event.registerBlockEntityRenderer(ModBlockEntities.INTERACTIVE_HOLOGRAM.get(), InteractiveHologramRenderer::new);
    }

    //Tell Client Custom Particle Render
    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpecial(ModParticles.NEON_PARTICLE.get(), new NeonParticle.Provider());
        event.registerSpecial(ModParticles.HOLY_PARTICLE.get(), new HolyParticle.Provider()); // Add this
    }
}