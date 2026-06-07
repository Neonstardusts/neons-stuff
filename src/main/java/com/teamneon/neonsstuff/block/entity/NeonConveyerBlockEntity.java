package com.teamneon.neonsstuff.block.entity;

import com.teamneon.neonsstuff.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class NeonConveyerBlockEntity extends BlockEntity {
    private BlockPos inputPos = null;
    private BlockPos outputPos = null;

    public NeonConveyerBlockEntity(BlockPos pos, BlockState state) {
        // NOTE: You will need to register ModBlockEntities.NEON_CONVEYER first!
        super(ModBlockEntities.NEON_CONVEYER.get(), pos, state);
    }

    // Getters and Setters
    public BlockPos getInputPos() { return inputPos; }
    public BlockPos getOutputPos() { return outputPos; }

    public void setInputPos(BlockPos inputPos) {
        this.inputPos = inputPos;
        setChanged(); // Marks the block as needing a save
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); // Syncs to client for rendering
    }

    public void setOutputPos(BlockPos outputPos) {
        this.outputPos = outputPos;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    // Save data to disk
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (inputPos != null) tag.put("InputPos", NbtUtils.writeBlockPos(inputPos));
        if (outputPos != null) tag.put("OutputPos", NbtUtils.writeBlockPos(outputPos));
    }

    // Load data from disk
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("InputPos")) this.inputPos = NbtUtils.readBlockPos(tag, "InputPos").orElse(null);
        if (tag.contains("OutputPos")) this.outputPos = NbtUtils.readBlockPos(tag, "OutputPos").orElse(null);
    }

    // Crucial for sending the data to the client for your custom renderer
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}