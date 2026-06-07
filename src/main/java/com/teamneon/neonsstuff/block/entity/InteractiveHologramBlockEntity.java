package com.teamneon.neonsstuff.block.entity;

import com.teamneon.neonsstuff.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class InteractiveHologramBlockEntity extends BlockEntity {
    private boolean isOn = false;
    private int red = 10;
    private int green = 10;
    private int blue = 10;

    public InteractiveHologramBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INTERACTIVE_HOLOGRAM.get(), pos, state);
    }

    // Getters
    public boolean isOn() { return isOn; }
    public int getRed() { return red; }
    public int getGreen() { return green; }
    public int getBlue() { return blue; }

    // Toggle and adjust methods
    public void togglePower() {
        this.isOn = !this.isOn;
        updateAndSync();
    }

    public void adjustColor(String color, int amount) {
        switch (color) {
            case "R" -> this.red = Math.clamp(this.red + amount, 0, 10);
            case "G" -> this.green = Math.clamp(this.green + amount, 0, 10);
            case "B" -> this.blue = Math.clamp(this.blue + amount, 0, 10);
        }
        updateAndSync();
    }

    private void updateAndSync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("IsOn", isOn);
        tag.putInt("Red", red);
        tag.putInt("Green", green);
        tag.putInt("Blue", blue);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.isOn = tag.getBoolean("IsOn");
        this.red = tag.getInt("Red");
        this.green = tag.getInt("Green");
        this.blue = tag.getInt("Blue");
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            this.loadAdditional(tag, registries);
        }
        if (this.level != null && this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }
}