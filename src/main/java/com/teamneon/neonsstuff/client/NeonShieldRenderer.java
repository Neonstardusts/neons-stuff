package com.teamneon.neonsstuff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.teamneon.neonsstuff.NeonsStuff;
import com.teamneon.neonsstuff.registry.ModEffects;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = NeonsStuff.MODID, value = Dist.CLIENT)
public class NeonShieldRenderer {

    // Path to a seamless shield texture (e.g., a glowing grid pattern)
    private static final ResourceLocation SHIELD_TEXTURE = ResourceLocation.fromNamespaceAndPath(NeonsStuff.MODID, "textures/entity/neon_shield.png");

    @SubscribeEvent
    public static void onPlayerRenderPost(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();

        // Check if the player has your custom potion effect
        if (player.hasEffect(ModEffects.NEON_SHIELD)) {
            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource bufferSource = event.getMultiBufferSource();
            int packedLight = event.getPackedLight();

            poseStack.pushPose();

            // Create a moving "energy swirl" animation layer across the texture
            float motionTime = (player.tickCount + event.getPartialTick()) * 0.01F;
            VertexConsumer buffer = bufferSource.getBuffer(RenderType.energySwirl(SHIELD_TEXTURE, motionTime, motionTime * 0.5F));

            // Generate and draw the UV Sphere
            renderUVSphere(poseStack, buffer, packedLight);

            poseStack.popPose();
        }
    }

    private static void renderUVSphere(PoseStack poseStack, VertexConsumer buffer, int packedLight) {
        PoseStack.Pose lastPose = poseStack.last();
        Matrix4f matrix = lastPose.pose();
        Matrix3f normalMatrix = lastPose.normal();

        int rings = 16;       // Quality level (latitudes)
        int slices = 16;      // Quality level (longitudes)
        float radius = 1.3f;  // Sphere size (slightly larger than the player)
        float yOffset = 1.0f; // Shift center up to the player's torso

        for (int r = 0; r < rings; r++) {
            double phi1 = Math.PI * (double) r / rings;
            double phi2 = Math.PI * (double) (r + 1) / rings;

            for (int s = 0; s < slices; s++) {
                double theta1 = 2.0 * Math.PI * (double) s / slices;
                double theta2 = 2.0 * Math.PI * (double) (s + 1) / slices;

                // Map 4 corner coordinates of the sphere grid panel (UV calculation)
                float nx1 = (float) (Math.sin(phi1) * Math.cos(theta1));
                float ny1 = (float) Math.cos(phi1);
                float nz1 = (float) (Math.sin(phi1) * Math.sin(theta1));

                float nx2 = (float) (Math.sin(phi1) * Math.cos(theta2));
                float ny2 = (float) Math.cos(phi1);
                float nz2 = (float) (Math.sin(phi1) * Math.sin(theta2));

                float nx3 = (float) (Math.sin(phi2) * Math.cos(theta2));
                float ny3 = (float) Math.cos(phi2);
                float nz3 = (float) (Math.sin(phi2) * Math.sin(theta2));

                float nx4 = (float) (Math.sin(phi2) * Math.cos(theta1));
                float ny4 = (float) Math.cos(phi2);
                float nz4 = (float) (Math.sin(phi2) * Math.sin(theta1));

                // 1.21 Quad building format
                addVertex(buffer, matrix, nx1 * radius, ny1 * radius + yOffset, nz1 * radius, (float) s / slices, (float) r / rings, nx1, ny1, nz1, packedLight);
                addVertex(buffer, matrix, nx2 * radius, ny2 * radius + yOffset, nz2 * radius, (float) (s + 1) / slices, (float) r / rings, nx2, ny2, nz2, packedLight);
                addVertex(buffer, matrix, nx3 * radius, ny3 * radius + yOffset, nz3 * radius, (float) (s + 1) / slices, (float) (r + 1) / rings, nx3, ny3, nz3, packedLight);
                addVertex(buffer, matrix, nx4 * radius, ny4 * radius + yOffset, nz4 * radius, (float) s / slices, (float) (r + 1) / rings, nx4, ny4, nz4, packedLight);
            }
        }
    }

    private static void addVertex(VertexConsumer buffer, Matrix4f pose,
                                  float x, float y, float z, float u, float v,
                                  float nx, float ny, float nz, int packedLight) {
        // Corrected 1.21+ chained vertex building
        buffer.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(nx, ny, nz); // Pass floats directly, not the matrix
    }
}