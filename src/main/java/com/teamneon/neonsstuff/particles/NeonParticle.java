package com.teamneon.neonsstuff.particles;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class NeonParticle extends Particle {
    private final NeonParticleOptions options;
    private final double endX, endY, endZ;

    protected NeonParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, NeonParticleOptions options) {
        super(level, x, y, z);
        // We calculate the absolute end coordinates by adding the delta (speed) to the start position
        this.endX = x + xd;
        this.endY = y + yd;
        this.endZ = z + zd;
        this.options = options;
        this.lifetime = options.lifetime();
        this.hasPhysics = false;
        this.rCol = (float) options.color().x;
        this.gCol = (float) options.color().y;
        this.bCol = (float) options.color().z;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 cam = camera.getPosition();
        Vector3f start = new Vector3f((float)(x - cam.x), (float)(y - cam.y), (float)(z - cam.z));
        Vector3f end = new Vector3f((float)(endX - cam.x), (float)(endY - cam.y), (float)(endZ - cam.z));
        Vector3f dir = new Vector3f(end).sub(start);
        Vector3f right = new Vector3f(dir).cross(new Vector3f(0, 1, 0)).normalize();
        Vector3f up = new Vector3f(right).cross(dir).normalize();

        // Calculate smooth shrinking based on age + partialTicks
        float ageProgress = ((float)this.age + partialTicks) / (float)this.lifetime;
        float currentScale = options.scale() * (1.0F - ageProgress);

        // 1. Background (Faint, wide)
        draw3DCuboid(buffer, start, end, right, up, currentScale * 0.4f, rCol, gCol, bCol, 0.1f * alpha);
        // 2. Aura (Colored, med)
        draw3DCuboid(buffer, start, end, right, up, currentScale * 0.2f, rCol, gCol, bCol, 0.4f * alpha);
        // 3. Core (White, thin)
        draw3DCuboid(buffer, start, end, right, up, currentScale * 0.05f, 1.0f, 1.0f, 1.0f, alpha);
    }

    private void draw3DCuboid(VertexConsumer buffer, Vector3f start, Vector3f end, Vector3f right, Vector3f up, float radius, float r, float g, float b, float a) {
        Vector3f off1 = new Vector3f(right).mul(radius).add(new Vector3f(up).mul(radius));
        Vector3f off2 = new Vector3f(right).mul(radius).sub(new Vector3f(up).mul(radius));
        Vector3f off3 = new Vector3f(right).mul(-radius).sub(new Vector3f(up).mul(radius));
        Vector3f off4 = new Vector3f(right).mul(-radius).add(new Vector3f(up).mul(radius));

        render3DFace(buffer, start, end, off1, off2, r, g, b, a);
        render3DFace(buffer, start, end, off2, off3, r, g, b, a);
        render3DFace(buffer, start, end, off3, off4, r, g, b, a);
        render3DFace(buffer, start, end, off4, off1, r, g, b, a);

        renderCap(buffer, start, off1, off2, off3, off4, r, g, b, a);
        renderCap(buffer, end, off1, off2, off3, off4, r, g, b, a);
    }

    private void renderCap(VertexConsumer buffer, Vector3f pos, Vector3f v1, Vector3f v2, Vector3f v3, Vector3f v4, float r, float g, float b, float a) {
        buffer.addVertex(pos.x() + v1.x(), pos.y() + v1.y(), pos.z() + v1.z()).setColor(r, g, b, a);
        buffer.addVertex(pos.x() + v2.x(), pos.y() + v2.y(), pos.z() + v2.z()).setColor(r, g, b, a);
        buffer.addVertex(pos.x() + v3.x(), pos.y() + v3.y(), pos.z() + v3.z()).setColor(r, g, b, a);
        buffer.addVertex(pos.x() + v4.x(), pos.y() + v4.y(), pos.z() + v4.z()).setColor(r, g, b, a);
    }

    private void render3DFace(VertexConsumer buffer, Vector3f start, Vector3f end, Vector3f vA, Vector3f vB, float r, float g, float b, float a) {
        buffer.addVertex(start.x() + vA.x(), start.y() + vA.y(), start.z() + vA.z()).setColor(r, g, b, a);
        buffer.addVertex(start.x() + vB.x(), start.y() + vB.y(), start.z() + vB.z()).setColor(r, g, b, a);
        buffer.addVertex(end.x() + vB.x(), end.y() + vB.y(), end.z() + vB.z()).setColor(r, g, b, a);
        buffer.addVertex(end.x() + vA.x(), end.y() + vA.y(), end.z() + vA.z()).setColor(r, g, b, a);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return NEON_RENDER_TYPE;
    }

    public static final ParticleRenderType NEON_RENDER_TYPE = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        }

        @Override
        public String toString() {
            return "NEON_RENDER_TYPE";
        }
    };

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<NeonParticleOptions> {
        @Override
        public Particle createParticle(NeonParticleOptions type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new NeonParticle(level, x, y, z, xd, yd, zd, type);
        }
    }
}