package com.teamneon.neonsstuff.items;

import com.teamneon.neonsstuff.particles.NeonParticleOptions;
// Import your custom data component registry here
import com.teamneon.neonsstuff.registry.ModDataComponentTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class NeonBlaster extends Item {
    public NeonBlaster(Properties properties) {
        super(properties);
    }

    // Helper methods to read/write from DataComponents
    private int getEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponentTypes.ENERGY, 16);
    }

    private int getMaxEnergy(ItemStack stack) {
        return 16;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * ((float) getEnergy(stack) / (float) getMaxEnergy(stack)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float ratio = (float) getEnergy(stack) / (float) getMaxEnergy(stack);

        Vec3 start = new Vec3(0.9, 0.32, 0.28); // #e65247
        Vec3 end = new Vec3(0.0, 1.0, 1.0);    // Cyan
        Vec3 res = start.add(end.subtract(start).scale(ratio));

        return ((int)(res.x * 255) << 16) | ((int)(res.y * 255) << 8) | (int)(res.z * 255);
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Check energy before firing
        if (getEnergy(stack) <= 0) return InteractionResultHolder.fail(stack);

        double reach = 15.0;
        Vec3 start = player.getEyePosition().subtract(0, 0.3, 0);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = start.add(look.scale(reach));
        Vec3 blastColor = new Vec3(0.0, 0.6 + Math.random() * 0.4, 0.6 + Math.random() * 0.4);

        HitResult hitResult = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hitResult.getType() != HitResult.Type.MISS) end = hitResult.getLocation();

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, start, end,
                player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0D),
                entity -> !entity.isSpectator() && entity != player);

        if (entityHit != null) {
            end = entityHit.getLocation();
            if (!level.isClientSide) {
                entityHit.getEntity().hurt(level.damageSources().playerAttack(player), 5.0f);
            }
        }

        if (!level.isClientSide) {
            // Consume energy
            stack.set(ModDataComponentTypes.ENERGY, getEnergy(stack) - 1);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.3f, 2.0f);
        } else {
            Vec3 delta = end.subtract(start);
            level.addParticle(new NeonParticleOptions(blastColor, 0.6f, 5),
                    start.x, start.y, start.z, delta.x, delta.y, delta.z);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}