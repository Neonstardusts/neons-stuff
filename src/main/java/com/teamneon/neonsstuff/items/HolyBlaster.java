package com.teamneon.neonsstuff.items;

import com.teamneon.neonsstuff.particles.HolyParticleOptions;
import com.teamneon.neonsstuff.registry.ModDataComponentTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HolyBlaster extends Item {
    public HolyBlaster(Properties properties) {
        super(properties);
    }

    private int getEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponentTypes.ENERGY, 20);
    }

    private int getMaxEnergy(ItemStack stack) {
        return 20;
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
        Vec3 start = new Vec3(0.65, 0.35, 0.15);
        Vec3 end = new Vec3(1.0, 0.85, 0.1);
        Vec3 res = start.add(end.subtract(start).scale(ratio));
        return ((int)(res.x * 255) << 16) | ((int)(res.y * 255) << 8) | (int)(res.z * 255);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (getEnergy(stack) <= 0 && !hasGoldIngot(player)) {
            return InteractionResultHolder.fail(stack);
        }

        player.startUsingItem(hand);

        if (level.isClientSide) {
            Vec3 blastColor = new Vec3(1.0, 0.85, 0.2);
            level.addParticle(new HolyParticleOptions(blastColor, 0.3f, player.getId()),
                    player.getX(), player.getY(), player.getZ(), 0, 0, 0);
        }

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
        if (!(entity instanceof Player player)) return;

        if (getEnergy(stack) <= 0) {
            if (!level.isClientSide) {
                if (consumeGoldIngot(player)) {
                    stack.set(ModDataComponentTypes.ENERGY, 20);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 2.0f);
                } else {
                    player.stopUsingItem();
                }
            } else if (!hasGoldIngot(player)) {
                player.stopUsingItem();
            }
            return;
        }

        double reach = 15.0;
        Vec3 start = player.getEyePosition().subtract(0, 0.3, 0);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = start.add(look.scale(reach));

        HitResult hitResult = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hitResult.getType() != HitResult.Type.MISS) end = hitResult.getLocation();

        // STRICT PREDICATE: Only living entities, explicitly ignore armor stands and the shooter
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, start, end,
                player.getBoundingBox().expandTowards(look.scale(reach)).inflate(2.0D),
                e -> !e.isSpectator() && e != player && e instanceof LivingEntity && !(e instanceof ArmorStand));

        if (entityHit != null && entityHit.getEntity() instanceof LivingEntity target) {
            if (!level.isClientSide) {
                float damage = 5.0f;


                target.hurt(level.damageSources().playerAttack(player), damage);

                //Been killed
                if (target.getHealth() <= 0) {
                    player.stopUsingItem();

                    level.playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.8f, 2.0f);

                    ((net.minecraft.server.level.ServerLevel) level).sendParticles(
                            ParticleTypes.END_ROD,
                            target.getX(),
                            target.getY() + (target.getBbHeight() / 2.0f),
                            target.getZ(),
                            10, // count
                            0.01, 0.01, 0.01, // offset (spread)
                            0.1 // speed
                    );

                }
            }
        }

        if (!level.isClientSide) {
            stack.set(ModDataComponentTypes.ENERGY, getEnergy(stack) - 1);
            if (player.tickCount % 3 == 0) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.4f, 1.7f);
            }
        }
    }

    private boolean hasGoldIngot(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(Items.GOLD_NUGGET)) return true;
        }
        return false;
    }

    private boolean consumeGoldIngot(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (invStack.is(Items.GOLD_NUGGET)) {
                invStack.shrink(1);
                return true;
            }
        }
        return false;
    }
}