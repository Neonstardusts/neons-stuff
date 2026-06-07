package com.teamneon.neonsstuff.registry;

import com.teamneon.neonsstuff.NeonsStuff;
import com.teamneon.neonsstuff.effects.NeonShieldEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    // Register Effects
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, NeonsStuff.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> NEON_SHIELD = MOB_EFFECTS.register("neon_shield", () -> new NeonShieldEffect(MobEffectCategory.BENEFICIAL, 0x00FF00));

    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, NeonsStuff.MODID);
    public static final DeferredHolder<Potion, Potion> NEON_SHIELD_POTION = POTIONS.register("neon_shield", () -> new Potion(new MobEffectInstance(NEON_SHIELD, 3600)));
}