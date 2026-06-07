package com.teamneon.neonsstuff.registry;

import com.teamneon.neonsstuff.NeonsStuff;
import com.teamneon.neonsstuff.items.HolyBlaster;
import com.teamneon.neonsstuff.items.NeonBlaster;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NeonsStuff.MODID);

    // Example of adding a normal item:
    public static final DeferredItem<Item> NEON_INGOT = ITEMS.registerSimpleItem(
            "neon_ingot",
            new Item.Properties()
    );

    //Custom Item
    public static final DeferredItem<Item> NEON_BLASTER = ITEMS.register(
            "neon_blaster",
            () -> new NeonBlaster(new Item.Properties().stacksTo(1))
    );

    // Inside ModItems.java
    public static final DeferredItem<Item> HOLY_BLASTER = ITEMS.register(
            "holy_blaster",
            () -> new HolyBlaster(new Item.Properties().stacksTo(1))
    );

    // Example of registering the item form of your block so it works in inventory:
    public static final DeferredItem<BlockItem> NEON_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "neon_block",
            ModBlocks.NEON_BLOCK
    );

    public static final DeferredItem<BlockItem> NEON_CONVEYER_ITEM = ITEMS.registerSimpleBlockItem(
            "neon_conveyer",
            ModBlocks.NEON_CONVEYER
    );

    public static final DeferredItem<BlockItem> BUTTON_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "interactive_hologram_block",
            ModBlocks.INTERACTIVE_HOLOGRAM
    );
}