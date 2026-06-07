package com.teamneon.neonsstuff.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class NeonShieldEffect extends MobEffect {
    public NeonShieldEffect(MobEffectCategory category, int color) {
        super(category, color);
        // Example: Add a damage resistance attribute modifier
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}