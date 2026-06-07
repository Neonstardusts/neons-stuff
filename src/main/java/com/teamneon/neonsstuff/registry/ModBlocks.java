package com.teamneon.neonsstuff.registry;

import com.teamneon.neonsstuff.NeonsStuff;
import com.teamneon.neonsstuff.block.NeonConveyerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NeonsStuff.MODID);

    public static final DeferredBlock<NeonConveyerBlock> NEON_CONVEYER = BLOCKS.register(
            "neon_conveyer",
            properties -> new NeonConveyerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f))
    );

    public static final DeferredBlock<com.teamneon.neonsstuff.block.InteractiveHologramBlock> INTERACTIVE_HOLOGRAM = BLOCKS.register(
            "interactive_hologram",
            properties -> new com.teamneon.neonsstuff.block.InteractiveHologramBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f))
    );

    // Make sure you define the block here if you are using it in ModItems
    public static final DeferredBlock<Block> NEON_BLOCK = BLOCKS.registerSimpleBlock(
            "neon_block",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f)
    );
}