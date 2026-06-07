package com.teamneon.neonsstuff;

import com.teamneon.neonsstuff.registry.*;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NeonsStuff.MODID)
public class NeonsStuff {
    public static final String MODID = "neonsstuff";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NeonsStuff(IEventBus modEventBus) {
        LOGGER.info("Initializing Neon's Stuff...");

        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModDataComponentTypes.DATA_COMPONENT_TYPES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        ModEffects.POTIONS.register(modEventBus);
    }
}