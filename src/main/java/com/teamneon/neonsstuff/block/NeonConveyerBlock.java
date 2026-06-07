package com.teamneon.neonsstuff.block;

import com.teamneon.neonsstuff.block.entity.NeonConveyerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class NeonConveyerBlock extends Block implements EntityBlock {

    public NeonConveyerBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NeonConveyerBlockEntity(pos, state);
    }

    // 1. The 10-Block Search Logic
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof NeonConveyerBlockEntity thisConveyer)) return;

        // Search a 10 block radius
        BlockPos.betweenClosedStream(pos.offset(-10, -10, -10), pos.offset(10, 10, 10)).forEach(checkPos -> {
            if (!checkPos.equals(pos) && level.getBlockEntity(checkPos) instanceof NeonConveyerBlockEntity otherConveyer) {
                // If we find one with no output, connect them!
                if (otherConveyer.getOutputPos() == null) {
                    otherConveyer.setOutputPos(pos);
                    thisConveyer.setInputPos(checkPos);
                    return; // Stop searching once connected
                }
            }
        });
    }

    // 2. The Teleport Logic (Finding the end of the line)
    private BlockPos getEndOfChain(Level level, BlockPos startPos) {
        BlockPos currentPos = startPos;
        while (true) {
            if (level.getBlockEntity(currentPos) instanceof NeonConveyerBlockEntity be) {
                if (be.getOutputPos() == null) {
                    return currentPos; // End of the line found
                }
                currentPos = be.getOutputPos(); // Move to the next block in the chain
            } else {
                return currentPos; // Chain broken, return last valid pos
            }
        }
    }

    // 3. Trigger: Right Click
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockPos destination = getEndOfChain(level, pos);
            if (!destination.equals(pos)) {
                // Teleport player to the top of the final block
                player.teleportTo(destination.getX() + 0.5, destination.getY() + 1.1, destination.getZ() + 0.5);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // 4. Trigger: Entity walks inside
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide) {
            BlockPos destination = getEndOfChain(level, pos);
            if (!destination.equals(pos)) {
                entity.teleportTo(destination.getX() + 0.5, destination.getY() + 1.1, destination.getZ() + 0.5);
            }
        }
    }
}