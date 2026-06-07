package com.teamneon.neonsstuff.registry;

import com.teamneon.neonsstuff.NeonsStuff;
import com.teamneon.neonsstuff.block.entity.InteractiveHologramBlockEntity;
import com.teamneon.neonsstuff.block.entity.NeonConveyerBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, NeonsStuff.MODID);

    public static final Supplier<BlockEntityType<NeonConveyerBlockEntity>> NEON_CONVEYER = BLOCK_ENTITIES.register("neon_conveyer", () ->
            BlockEntityType.Builder.of(NeonConveyerBlockEntity::new, ModBlocks.NEON_CONVEYER.get()).build(null));

    public static final Supplier<BlockEntityType<InteractiveHologramBlockEntity>> INTERACTIVE_HOLOGRAM = BLOCK_ENTITIES.register("interactive_hologram", () ->
            BlockEntityType.Builder.of(InteractiveHologramBlockEntity::new, ModBlocks.INTERACTIVE_HOLOGRAM.get()).build(null));
}