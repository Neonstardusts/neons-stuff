package com.teamneon.neonsstuff.block;

import com.teamneon.neonsstuff.block.entity.InteractiveHologramBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class InteractiveHologramBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public InteractiveHologramBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InteractiveHologramBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        Direction facing = state.getValue(FACING);

        // Only allow interactions on the front face
        if (hitResult.getDirection() != facing) {
            return InteractionResult.PASS;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof InteractiveHologramBlockEntity hologramBE) {
            Vec3 hit = hitResult.getLocation();

            // Map the 3D coordinate to a 2D (0.0 to 1.0) grid on the face
            double faceX = 0;
            double faceY = hit.y - pos.getY(); // 0 is bottom, 1 is top

            switch (facing) {
                case NORTH -> faceX = 1.0 - (hit.x - pos.getX());
                case SOUTH -> faceX = hit.x - pos.getX();
                case WEST -> faceX = hit.z - pos.getZ();
                case EAST -> faceX = 1.0 - (hit.z - pos.getZ());
            }

            // --- PERFECTLY SYNCED HIT ZONES ---

            // Top Half (RGB Controls - Maps to visually Y > 0.45)
            if (faceY > 0.45) {
                // The visual threshold between the Up Arrow and Down Arrow is precisely at Y=0.7
                boolean isUp = faceY > 0.7;
                int amount = isUp ? 1 : -1;

                if (faceX > 0.1 && faceX < 0.3) hologramBE.adjustColor("R", amount);
                else if (faceX > 0.4 && faceX < 0.6) hologramBE.adjustColor("G", amount);
                else if (faceX > 0.7 && faceX < 0.9) hologramBE.adjustColor("B", amount);
            }
            // Bottom Half (Power Button)
            else {
                // Maps exactly to our 3D button rendering bounds
                if (faceX > 0.3 && faceX < 0.7 && faceY > 0.1 && faceY < 0.35) {
                    hologramBE.togglePower();
                }
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}