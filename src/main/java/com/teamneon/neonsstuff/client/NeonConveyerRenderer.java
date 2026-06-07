package com.teamneon.neonsstuff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.teamneon.neonsstuff.block.entity.NeonConveyerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class NeonConveyerRenderer implements BlockEntityRenderer<NeonConveyerBlockEntity> {

    public NeonConveyerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(NeonConveyerBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockPos outputPos = be.getOutputPos();
        if (outputPos == null) return;

        // Relative vector from BE to Target
        float dx = outputPos.getX() - be.getBlockPos().getX();
        float dy = outputPos.getY() - be.getBlockPos().getY();
        float dz = outputPos.getZ() - be.getBlockPos().getZ();

        VertexConsumer builder = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(
                ResourceLocation.fromNamespaceAndPath("neonsstuff", "textures/entity/neon_shield.png")
        ));        Matrix4f pose = poseStack.last().pose();

        // Animation
        float shift = (System.currentTimeMillis() % 2000) / 2000f;

        // Draw the cylinder/tube
        drawTube(pose, builder, dx, dy, dz, shift);
    }
    private void drawTube(Matrix4f pose, VertexConsumer builder, float dx, float dy, float dz, float shift) {
        float radius = 0.15f; // Thickness of your neon tube
        int segments = 8; // Number of sides

        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (i * Math.PI * 2 / segments);
            float angle2 = (float) ((i + 1) * Math.PI * 2 / segments);

            float x1 = (float) Math.cos(angle1) * radius;
            float z1 = (float) Math.sin(angle1) * radius;
            float x2 = (float) Math.cos(angle2) * radius;
            float z2 = (float) Math.sin(angle2) * radius;

            // Draw quad for this segment
            // Bottom start, Bottom end, Top end, Top start
            addVertex(builder, pose, 0.5f + x1, 0.5f, 0.5f + z1, 0, shift);
            addVertex(builder, pose, 0.5f + x1 + dx, 0.5f + dy, 0.5f + z1 + dz, 1, shift);
            addVertex(builder, pose, 0.5f + x2 + dx, 0.5f + dy, 0.5f + z2 + dz, 1, shift + 0.5f);
            addVertex(builder, pose, 0.5f + x2, 0.5f, 0.5f + z2, 0, shift + 0.5f);
        }
    }

    private void addVertex(VertexConsumer builder, Matrix4f pose, float x, float y, float z, float u, float v) {
        builder.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(15728880)
                // Add this line to define the surface direction
                .setNormal(0, 1, 0);
    }
}