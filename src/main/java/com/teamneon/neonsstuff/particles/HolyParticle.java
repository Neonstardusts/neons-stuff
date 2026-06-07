package com.teamneon.neonsstuff.particles;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.teamneon.neonsstuff.items.HolyBlaster;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class HolyParticle extends Particle {
    private final HolyParticleOptions options;

    protected HolyParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, HolyParticleOptions options) {
        super(level, x, y, z);
        this.options = options;
        this.hasPhysics = false;
        this.rCol = (float) options.color().x;
        this.gCol = (float) options.color().y;
        this.bCol = (float) options.color().z;
    }

    @Override
    public void tick() {
        Entity entity = this.level.getEntity(options.entityId());

        if (!(entity instanceof LivingEntity owner) || !owner.isUsingItem() || !(owner.getUseItem().getItem() instanceof HolyBlaster)) {
            this.remove();
            return;
        }

        this.age = 0;
        this.setPos(owner.getX(), owner.getY(), owner.getZ());
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Entity entity = this.level.getEntity(options.entityId());
        if (!(entity instanceof LivingEntity owner)) return;

        // Base Idle Pulse Math (Sine wave looping smoothly based on time)
        float time = owner.tickCount + partialTicks;
        float pulse = (float) Math.sin(time * 0.4f); // -1.0 to 1.0 sine wave

        // Default resting state properties
        float activeScale = options.scale() * (1.0f + 0.15f * pulse); // Pulses +/- 15% scale
        float activeR = rCol;
        // Shift Green down slightly during the pulse to lean orange
        float activeG = gCol - (0.15f * ((pulse + 1.0f) / 2.0f));
        float activeB = bCol;

        // Raycasting setup
        Vec3 eyePos = owner.getEyePosition(partialTicks);
        Vec3 look = owner.getViewVector(partialTicks);
        double reach = 15.0;
        Vec3 endPos = eyePos.add(look.scale(reach));

        HitResult blockHit = this.level.clip(new ClipContext(eyePos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        if (blockHit.getType() != HitResult.Type.MISS) endPos = blockHit.getLocation();

        // Find targets (Must be LivingEntity, not ArmorStand)
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(this.level, owner, eyePos, endPos,
                owner.getBoundingBox().expandTowards(look.scale(reach)).inflate(2.0D),
                e -> !e.isSpectator() && e != owner && e instanceof LivingEntity && !(e instanceof ArmorStand));

        // Dynamically alter beam if hitting a valid living target
        if (entityHit != null && entityHit.getEntity() instanceof LivingEntity target) {
            // 1. Center the beam on the mob smoothly using Mth.lerp
            double lerpX = Mth.lerp(partialTicks, target.xo, target.getX());
            double lerpY = Mth.lerp(partialTicks, target.yo, target.getY());
            double lerpZ = Mth.lerp(partialTicks, target.zo, target.getZ());

            // Move endpoint up by half the bounding box height
            endPos = new Vec3(lerpX, lerpY + (target.getBbHeight() / 2.0f), lerpZ);

            // 2. Adjust Visuals based on Health
            float hpRatio = target.getHealth() / target.getMaxHealth();
            hpRatio = Math.max(0.0f, Math.min(1.0f, hpRatio)); // Clamp to 0-1

            // Scale: Start wide (1.4x base) at full HP, shrink to thin (0.4x base) at low HP
            activeScale = options.scale() * (0.4f + 1.0f * hpRatio);

            // Add a tiny erratic pulse while firing at a target
            activeScale *= (1.0f + 0.05f * pulse);

            // Color gradient from Full Health (Yellow) to Near Death (Deep Orange)
            activeR = 1.0f;
            activeG = 0.3f + (0.55f * hpRatio); // 0.85 -> 0.3
            activeB = 0.0f + (0.2f * hpRatio);  // 0.2 -> 0.0
        }

        // Final geometry calculations
        Vec3 startPos = eyePos.subtract(0, 0.2, 0); // Lower start point from eyes
        Vec3 camPos = camera.getPosition();
        Vector3f start = new Vector3f((float)(startPos.x - camPos.x), (float)(startPos.y - camPos.y), (float)(startPos.z - camPos.z));
        Vector3f end = new Vector3f((float)(endPos.x - camPos.x), (float)(endPos.y - camPos.y), (float)(endPos.z - camPos.z));
        Vector3f dir = new Vector3f(end).sub(start);

        if (dir.lengthSquared() < 0.001f) return;

        Vector3f right = new Vector3f(dir).cross(new Vector3f(0, 1, 0)).normalize();
        if (Float.isNaN(right.x())) right = new Vector3f(1, 0, 0);
        Vector3f up = new Vector3f(right).cross(dir).normalize();

        // Draw layers utilizing the dynamic active parameters
        draw3DCuboid(buffer, start, end, right, up, activeScale * 0.4f, activeR, activeG, activeB, 0.1f * alpha);
        draw3DCuboid(buffer, start, end, right, up, activeScale * 0.2f, activeR, activeG, activeB, 0.4f * alpha);
        draw3DCuboid(buffer, start, end, right, up, activeScale * 0.05f, 1.0f, 1.0f, 1.0f, alpha);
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
        return HOLY_RENDER_TYPE;
    }

    public static final ParticleRenderType HOLY_RENDER_TYPE = new ParticleRenderType() {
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
            return "HOLY_RENDER_TYPE";
        }
    };

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<HolyParticleOptions> {
        @Override
        public Particle createParticle(HolyParticleOptions type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new HolyParticle(level, x, y, z, xd, yd, zd, type);
        }
    }
}