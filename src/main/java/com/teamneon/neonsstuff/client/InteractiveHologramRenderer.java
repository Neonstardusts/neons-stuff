package com.teamneon.neonsstuff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.teamneon.neonsstuff.block.InteractiveHologramBlock;
import com.teamneon.neonsstuff.block.entity.InteractiveHologramBlockEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.joml.Matrix4f;

public class InteractiveHologramRenderer implements BlockEntityRenderer<InteractiveHologramBlockEntity> {
    private final Font font;

    public InteractiveHologramRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(InteractiveHologramBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        // --- 1. RENDER THE FRONT FACE UI ---
        poseStack.pushPose();

        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(InteractiveHologramBlock.FACING).toYRot()));
        poseStack.translate(0, 0, 0.51);

        float textScale = 0.012f;
        int maxLight = 15728880;

        // Helper to draw the raised plate for RGB controls
        // Fetching the buffer inline here makes sure it's active
        drawBox(poseStack.last().pose(), bufferSource.getBuffer(RenderType.gui()), -0.45f, -0.05f, 0.0f, 0.45f, 0.45f, 0.01f, 100, 100, 100, 255, packedLight);

        // --- R, G, B Columns (Now sitting on the plate) ---
        float plateOffset = 0.011f;

        // R
        drawCenteredText(poseStack, bufferSource, "\u25B2", -0.3f, 0.35f, plateOffset, textScale, 0xAAAAAA, packedLight);
        drawCenteredText(poseStack, bufferSource, String.valueOf(be.getRed()), -0.3f, 0.25f, plateOffset, textScale, 0xFF5555, packedLight);
        drawCenteredText(poseStack, bufferSource, "\u25BC", -0.3f, 0.15f, plateOffset, textScale, 0xAAAAAA, packedLight);
        drawCenteredText(poseStack, bufferSource, "R", -0.3f, 0.05f, plateOffset, textScale, 0xFF0000, packedLight);

        // G
        drawCenteredText(poseStack, bufferSource, "\u25B2", 0.0f, 0.35f, plateOffset, textScale, 0xAAAAAA, packedLight);
        drawCenteredText(poseStack, bufferSource, String.valueOf(be.getGreen()), 0.0f, 0.25f, plateOffset, textScale, 0x55FF55, packedLight);
        drawCenteredText(poseStack, bufferSource, "\u25BC", 0.0f, 0.15f, plateOffset, textScale, 0xAAAAAA, packedLight);
        drawCenteredText(poseStack, bufferSource, "G", 0.0f, 0.05f, plateOffset, textScale, 0x00FF00, packedLight);

        // B
        drawCenteredText(poseStack, bufferSource, "\u25B2", 0.3f, 0.35f, plateOffset, textScale, 0xAAAAAA, packedLight);
        drawCenteredText(poseStack, bufferSource, String.valueOf(be.getBlue()), 0.3f, 0.25f, plateOffset, textScale, 0x5555FF, packedLight);
        drawCenteredText(poseStack, bufferSource, "\u25BC", 0.3f, 0.15f, plateOffset, textScale, 0xAAAAAA, packedLight);
        drawCenteredText(poseStack, bufferSource, "B", 0.3f, 0.05f, plateOffset, textScale, 0x0000FF, packedLight);

        // --- Power Button ---
        float btnDepth = be.isOn() ? 0.01f : 0.06f;
        int btnColor = be.isOn() ? 60 : 150;

        // Fetching a fresh buffer here ensures the font rendering calls above didn't break our drawing state
        drawBox(poseStack.last().pose(), bufferSource.getBuffer(RenderType.gui()), -0.2f, -0.4f, 0.0f, 0.2f, -0.15f, btnDepth, btnColor, btnColor, btnColor, 255, packedLight);

        // Draw static symbol (Power Icon: \u23FB)
        drawCenteredText(poseStack, bufferSource, "\u23FB", 0.0f, -0.275f, btnDepth + 0.005f, 0.02f, 0xFFFFFF, packedLight);

        poseStack.popPose();


        // --- 2. RENDER THE 3D HOLOGRAM ---
        if (be.isOn()) {
            poseStack.pushPose();

            // Hover animation
            float hover = (float) Math.sin((System.currentTimeMillis() % 2000) / 2000f * Math.PI * 2) * 0.1f;
            poseStack.translate(0.5, 1.2 + hover, 0.5);

            // Global rotation
            float time = (System.currentTimeMillis() % 8000) / 8000f * 360f;
            poseStack.mulPose(Axis.YP.rotationDegrees(time));
            poseStack.mulPose(Axis.XP.rotationDegrees(time * 0.5f));
            poseStack.mulPose(Axis.ZP.rotationDegrees(time * 0.25f));

            int layers = 6;
            float cycle = (System.currentTimeMillis() % 4000) / 4000f; // 0.0 to 1.0 smooth cycle

            for (int i = 0; i < layers; i++) {
                poseStack.pushPose();

                // 1. Smooth Scaling: oscillate size so layers "breathe" in and out
                // The + (i * 0.2f) creates a staggered phase shift
                float scalePulse = (float) Math.sin((cycle * Math.PI * 2) + (i * 0.5f));
                float scale = 0.1f + (scalePulse * 0.05f);
                poseStack.scale(scale, scale, scale);

                // 2. Subtle Color Shifting
                // Pulse brightness slightly using the block's base colors
                float pulse = (float) (Math.sin(cycle * Math.PI * 2) * 0.15f + 0.85f);
                int r = (int) (Math.min(255, be.getRed() * 25.5f) * pulse);
                int g = (int) (Math.min(255, be.getGreen() * 25.5f) * pulse);
                int b = (int) (Math.min(255, be.getBlue() * 25.5f) * pulse);

                // 3. Draw
                // Use a fixed semi-transparent alpha for a "glassy" look
                drawBox(poseStack.last().pose(), bufferSource.getBuffer(RenderType.gui()),
                        -1f, -1f, -1f, 1f, 1f, 1f, r, g, b, 100, maxLight);

                poseStack.popPose();
            }

            poseStack.popPose();
        }
    }

    // Centered Text Helper
    private void drawCenteredText(PoseStack poseStack, MultiBufferSource bufferSource, String text, float x, float y, float z, float scale, int color, int light) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.scale(scale, -scale, scale);
        float width = font.width(text);
        font.drawInBatch(text, -width / 2f, -font.lineHeight / 2f, color, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
        poseStack.popPose();
    }

    // 3D Box Helper with "Fake" Directional Lighting to add depth
    private void drawBox(Matrix4f pose, VertexConsumer builder, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int r, int g, int b, int a, int light) {
        int rTop = r; int gTop = g; int bTop = b;
        int rSide = (int)(r * 0.8f); int gSide = (int)(g * 0.8f); int bSide = (int)(b * 0.8f);
        int rDark = (int)(r * 0.6f); int gDark = (int)(g * 0.6f); int bDark = (int)(b * 0.6f);
        int rBot = (int)(r * 0.4f); int gBot = (int)(g * 0.4f); int bBot = (int)(b * 0.4f);

        // Front (+Z)
        addQuad(pose, builder, rSide, gSide, bSide, a, light, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ);
        // Back (-Z)
        addQuad(pose, builder, rDark, gDark, bDark, a, light, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ);
        // Top (+Y)
        addQuad(pose, builder, rTop, gTop, bTop, a, light, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
        // Bottom (-Y)
        addQuad(pose, builder, rBot, gBot, bBot, a, light, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
        // Left (-X)
        addQuad(pose, builder, rDark, gDark, bDark, a, light, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ);
        // Right (+X)
        addQuad(pose, builder, rSide, gSide, bSide, a, light, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ);
    }

    private void addQuad(Matrix4f pose, VertexConsumer builder, int r, int g, int b, int a, int light,
                         float x1, float y1, float z1, float x2, float y2, float z2,
                         float x3, float y3, float z3, float x4, float y4, float z4) {
        builder.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setLight(light);
        builder.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setLight(light);
        builder.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setLight(light);
        builder.addVertex(pose, x4, y4, z4).setColor(r, g, b, a).setLight(light);
    }
}