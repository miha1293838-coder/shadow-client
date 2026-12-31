package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public class Tracers extends Module {
    public boolean mobTracers = true;
    public float maxDistance = 60.0f;
    public boolean rainbow = true;

    private static final Matrix4f IDENTITY_MATRIX = new Matrix4f();

    private long lastColorUpdateMs = 0L;
    private float cachedR = 1.0f;
    private float cachedG = 1.0f;
    private float cachedB = 1.0f;

    public Tracers() { super("Tracers", false); }

    private void updateColorCache(long nowMs) {
        if (nowMs - lastColorUpdateMs < 60L) return;
        lastColorUpdateMs = nowMs;
        float hue = rainbow ? (nowMs % 4000L) / 4000.0f : MainClient.hue;
        int rgb = Color.HSBtoRGB(hue, 0.75f, 1.0f);
        cachedR = ((rgb >> 16) & 0xFF) / 255.0f;
        cachedG = ((rgb >> 8) & 0xFF) / 255.0f;
        cachedB = (rgb & 0xFF) / 255.0f;
    }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null || camera == null) return;

        long now = System.currentTimeMillis();
        updateColorCache(now);

        Vec3d cam = camera.getPos();
        double camX = cam.x, camY = cam.y, camZ = cam.z;

        double px = MathHelper.lerp(tickDelta, mc.player.prevX, mc.player.getX());
        double py = MathHelper.lerp(tickDelta, mc.player.prevY, mc.player.getY())
                + mc.player.getEyeHeight(mc.player.getPose());
        double pz = MathHelper.lerp(tickDelta, mc.player.prevZ, mc.player.getZ());

        float startX = (float) (px - camX);
        float startY = (float) (py - camY);
        float startZ = (float) (pz - camZ);

        float pitchRad = (float) Math.toRadians(camera.getPitch());
        float yawRad = (float) Math.toRadians(camera.getYaw());
        float cosPitch = MathHelper.cos(pitchRad);
        double dirX = -MathHelper.sin(yawRad) * cosPitch;
        double dirY = -MathHelper.sin(pitchRad);
        double dirZ = MathHelper.cos(yawRad) * cosPitch;

        double maxDistSq = (double) maxDistance * (double) maxDistance;
        boolean cullOffscreen = Optimization.cullOffscreen;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f mat = IDENTITY_MATRIX;
        boolean hasLines = false;

        float r = cachedR, g = cachedG, b = cachedB, a = 0.8f;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living)) continue;
            if (!living.isAlive() || e == mc.player) continue;

            boolean isPlayer = e instanceof PlayerEntity;
            boolean isMob = e instanceof MobEntity;
            if (!isPlayer && (!isMob || !mobTracers)) continue;

            double ix = MathHelper.lerp(tickDelta, living.prevX, living.getX());
            double iy = MathHelper.lerp(tickDelta, living.prevY, living.getY()) + living.getHeight() * 0.5;
            double iz = MathHelper.lerp(tickDelta, living.prevZ, living.getZ());

            double dx = ix - camX, dy = iy - camY, dz = iz - camZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > maxDistSq) continue;

            if (cullOffscreen && distSq > 4.0) {
                if (dx * dirX + dy * dirY + dz * dirZ <= 0.0) continue;
            }

            lines.vertex(mat, startX, startY, startZ).color(r, g, b, a);
            lines.vertex(mat, (float) dx, (float) dy, (float) dz).color(r, g, b, a);
            hasLines = true;
        }

        if (hasLines) {
            BuiltBuffer built = lines.endNullable();
            if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        }

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}
