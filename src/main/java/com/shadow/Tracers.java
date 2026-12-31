package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public class Tracers extends Module {
    public boolean mobTracers = true;
    public float maxDistance = 60.0f;
    public boolean rainbow = true;

    private long lastColorUpdateMs = 0L;
    private float cachedR = 1.0f, cachedG = 1.0f, cachedB = 1.0f;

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

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
        Matrix4f mat = matrices.peek().getPositionMatrix();

        Vec3d cam = camera.getPos();
        double px = MathHelper.lerp(tickDelta, mc.player.prevX, mc.player.getX()) - cam.x;
        double py = MathHelper.lerp(tickDelta, mc.player.prevY, mc.player.getY()) + mc.player.getEyeHeight(mc.player.getPose()) - cam.y;
        double pz = MathHelper.lerp(tickDelta, mc.player.prevZ, mc.player.getZ()) - cam.z;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        float maxDistSq = maxDistance * maxDistance;
        boolean hasLines = false;
        float a = 0.8f;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living) || !living.isAlive() || e == mc.player) continue;
            boolean isPlayer = e instanceof PlayerEntity;
            boolean isMob = e instanceof MobEntity;
            if (!isPlayer && (!isMob || !mobTracers)) continue;

            double ix = MathHelper.lerp(tickDelta, living.prevX, living.getX()) - cam.x;
            double iy = MathHelper.lerp(tickDelta, living.prevY, living.getY()) + living.getHeight() * 0.5 - cam.y;
            double iz = MathHelper.lerp(tickDelta, living.prevZ, living.getZ()) - cam.z;

            double dx = ix - px, dy = iy - py, dz = iz - pz;
            if (dx * dx + dy * dy + dz * dz > maxDistSq) continue;

            lines.vertex(mat, (float) px, (float) py, (float) pz).color(cachedR, cachedG, cachedB, a);
            lines.vertex(mat, (float) ix, (float) iy, (float) iz).color(cachedR, cachedG, cachedB, a);
            hasLines = true;
        }

        if (hasLines) {
            BuiltBuffer built = lines.endNullable();
            if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        }

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        matrices.pop();
    }
}
