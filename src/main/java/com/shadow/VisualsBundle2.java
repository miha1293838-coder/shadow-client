package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class VisualsBundle2 extends Module {
    public boolean pulseESP = true;
    public boolean targetESP = true;
    public boolean chinaHat = true;
    public boolean pulseHalo = true;
    public boolean jumpCircles = true;
    public boolean healthBar = true;
    public boolean targetRing = true;
    public boolean outlineESP = true;
    public boolean mobESP = true;
    public boolean mobChinaHat = true;
    public boolean rainbow = true;
    public boolean heldGlow = true;
    public boolean trail = true;
    public float pulseSpeed = 1.0f;
    public float maxDistance = 40.0f;

    private static final int SEGMENTS = 12;
    private static final float[] COS_TABLE = new float[SEGMENTS + 1];
    private static final float[] SIN_TABLE = new float[SEGMENTS + 1];

    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = i * Math.toRadians(360.0 / SEGMENTS);
            COS_TABLE[i] = (float) Math.cos(a);
            SIN_TABLE[i] = (float) Math.sin(a);
        }
    }

    private long lastColorUpdateMs = 0L;
    private float cachedR = 1f, cachedG = 1f, cachedB = 1f;

    private final List<JumpCircle> activeJumpCircles = new ArrayList<>(16);
    private final List<TrailPoint> playerTrail = new ArrayList<>(64);
    private boolean wasOnGround = true;

    public VisualsBundle2() { super("VisualsBundle2", false); }

    @Override
    public void onEnable() {
        activeJumpCircles.clear();
        playerTrail.clear();
        wasOnGround = true;
    }

    @Override
    public void onDisable() {
        activeJumpCircles.clear();
        playerTrail.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        if (mc.player == null || mc.world == null) return;

        long now = System.currentTimeMillis();

        if (jumpCircles) {
            boolean onGround = mc.player.isOnGround();
            if (wasOnGround && !onGround && mc.player.getVelocity().y > 0.05) {
                if (activeJumpCircles.size() >= 16) activeJumpCircles.remove(0);
                activeJumpCircles.add(new JumpCircle(mc.player.getX(), mc.player.getY() + 0.02, mc.player.getZ(), now));
            }
            wasOnGround = onGround;
        }

        if (trail) {
            double px = mc.player.getX();
            double py = mc.player.getY() + 0.1;
            double pz = mc.player.getZ();
            if (playerTrail.isEmpty()) {
                playerTrail.add(new TrailPoint(px, py, pz, now));
            } else {
                TrailPoint last = playerTrail.get(playerTrail.size() - 1);
                double dx = px - last.x, dy = py - last.y, dz = pz - last.z;
                if (dx * dx + dy * dy + dz * dz > 0.01) {
                    if (playerTrail.size() >= 60) playerTrail.remove(0);
                    playerTrail.add(new TrailPoint(px, py, pz, now));
                }
            }
        }
    }

    private void updateColorCache(long nowMs) {
        if (nowMs - lastColorUpdateMs < 60L) return;
        lastColorUpdateMs = nowMs;
        float hue = rainbow ? (nowMs % 4000L) / 4000.0f : MainClient.hue;
        int rgb = Color.HSBtoRGB(hue, 0.75f, 1.0f);
        cachedR = ((rgb >> 16) & 0xFF) / 255.0f;
        cachedG = ((rgb >> 8) & 0xFF) / 255.0f;
        cachedB = (rgb & 0xFF) / 255.0f;
    }

    private boolean visible(Vec3d camPos, Vec3d camDir, Entity e) {
        if (Optimization.cullOffscreen) {
            Vec3d to = e.getPos().add(0, e.getHeight() * 0.5, 0).subtract(camPos);
            if (to.lengthSquared() > 1e-4 && to.normalize().dotProduct(camDir) < 0.0) return false;
        }
        return true;
    }

    private boolean isMob(Entity e) {
        return e instanceof MobEntity && e != mc.player && e.isAlive();
    }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        long now = System.currentTimeMillis();
        updateColorCache(now);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        Vec3d cam = camera.getPos();
        Vec3d pPos = mc.player.getPos();
        Vec3d camDir = mc.player.getRotationVec(1.0f);

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
        Matrix4f mat = matrices.peek().getPositionMatrix();

        float pulse = (float) (0.5 + 0.5 * Math.sin((now / 1000.0) * pulseSpeed * Math.PI * 2.0));

        BufferBuilder quads = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        BufferBuilder tris = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        boolean hasQuads = false, hasTris = false, hasLines = false;

        Entity target = null;
        if (targetESP && mc.crosshairTarget instanceof EntityHitResult hit) {
            Entity t = hit.getEntity();
            if (t instanceof LivingEntity && t != mc.player && t.isAlive()) target = t;
        }

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;
            if (e == mc.player) continue;

            boolean isPlayer = e instanceof PlayerEntity;
            boolean isMobE = e instanceof MobEntity;

            if (isMobE && !mobESP && !mobChinaHat) continue;
            if (e.squaredDistanceTo(pPos) > maxDistance * maxDistance) continue;
            if (!visible(cam, camDir, e)) continue;

            double ix = MathHelper.lerp(tickDelta, living.prevX, living.getX());
            double iy = MathHelper.lerp(tickDelta, living.prevY, living.getY());
            double iz = MathHelper.lerp(tickDelta, living.prevZ, living.getZ());

            float halfW = living.getWidth() * 0.5f;
            float height = living.getHeight();

            float minX = (float) (ix - cam.x - halfW);
            float minY = (float) (iy - cam.y);
            float minZ = (float) (iz - cam.z - halfW);
            float maxX = (float) (ix - cam.x + halfW);
            float maxY = (float) (iy - cam.y + height);
            float maxZ = (float) (iz - cam.z + halfW);

            boolean isTarget = (living == target);
            float r = isTarget ? 1.0f : cachedR;
            float g = isTarget ? 0.2f : cachedG;
            float b = isTarget ? 0.2f : cachedB;

            if ((isPlayer && pulseESP) || (isMobE && mobESP)) {
                // Градиентный куб: низ ярче, верх прозрачнее
                addGradientBox(quads, mat, minX, minY, minZ, maxX, maxY, maxZ, r, g, b, 0.55f + 0.25f * pulse, 0.10f);
                hasQuads = true;
            }

            if (outlineESP && (isPlayer || (isMobE && mobESP))) {
                // Двойной контур: внешний мягкий + внутренний яркий
                addOutlineBox(lines, mat, minX, minY, minZ, maxX, maxY, maxZ, r, g, b, 0.35f + 0.2f * pulse);
                addOutlineBox(lines, mat, minX + 0.02f, minY + 0.02f, minZ + 0.02f,
                        maxX - 0.02f, maxY - 0.02f, maxZ - 0.02f, r, g, b, 0.95f);
                hasLines = true;
            }

            if ((isPlayer && chinaHat) || (isMobE && mobChinaHat)) {
                float hatRadius = halfW * 1.45f;
                float hatHeight = 0.32f;
                float hatBaseY = maxY + 0.04f;
                addChinaHat(tris, mat, (float) (ix - cam.x), hatBaseY, (float) (iz - cam.z), hatRadius, hatHeight, r, g, b);
                addRingLines(lines, mat, (float) (ix - cam.x), hatBaseY, (float) (iz - cam.z), hatRadius, r, g, b, 0.85f);
                hasTris = true;
                hasLines = true;
            }

            if (healthBar && isPlayer) {
                float maxHp = Math.max(1.0f, living.getMaxHealth());
                float hpRatio = MathHelper.clamp(living.getHealth() / maxHp, 0.0f, 1.0f);
                float barY = maxY + (chinaHat ? 0.46f : 0.18f);
                addHealthBar(quads, mat, (float) (ix - cam.x), barY, (float) (iz - cam.z), halfW * 1.6f, hpRatio);
                hasQuads = true;
            }

            if (isTarget && targetRing) {
                float ringOffset = (float) Math.sin((now / 400.0) * pulseSpeed) * (height * 0.45f) + (height * 0.5f);
                addRingLines(lines, mat, (float) (ix - cam.x), minY + ringOffset, (float) (iz - cam.z), halfW * 1.35f, 1.0f, 0.25f, 0.25f, 0.95f);
                hasLines = true;
            }
        }

        // PulseHalo под игроком
        if (pulseHalo) {
            float haloRadius = 0.45f + 0.35f * pulse;
            float haloAlpha = 0.85f - 0.55f * pulse;
            addRingLines(lines, mat, (float) (pPos.x - cam.x), (float) (pPos.y - cam.y + 0.02), (float) (pPos.z - cam.z), haloRadius, cachedR, cachedG, cachedB, haloAlpha);
            // градиентное кольцо (треугольники)
            addRingGradient(tris, mat, (float) (pPos.x - cam.x), (float) (pPos.y - cam.y + 0.02), (float) (pPos.z - cam.z), haloRadius, 0.75f, cachedR, cachedG, cachedB, 0.45f);
            hasLines = true;
            hasTris = true;
        }

        // JumpCircles
        if (jumpCircles && !activeJumpCircles.isEmpty()) {
            Iterator<JumpCircle> it = activeJumpCircles.iterator();
            while (it.hasNext()) {
                JumpCircle jc = it.next();
                float age = (now - jc.spawnTimeMs) / 900.0f;
                if (age >= 1.0f) { it.remove(); continue; }
                float radius = 0.25f + age * 1.15f;
                float alpha = (1.0f - age) * 0.85f;
                addRingLines(lines, mat, (float) (jc.x - cam.x), (float) (jc.y - cam.y), (float) (jc.z - cam.z), radius, cachedR, cachedG, cachedB, alpha);
                hasLines = true;
            }
        }

        // Trail
        if (trail && playerTrail.size() > 1) {
            Iterator<TrailPoint> it = playerTrail.iterator();
            while (it.hasNext()) {
                if (now - it.next().timeMs > 1200L) it.remove(); else break;
            }
            for (int i = 0; i < playerTrail.size() - 1; i++) {
                TrailPoint p1 = playerTrail.get(i);
                TrailPoint p2 = playerTrail.get(i + 1);
                float alpha = (float) (i + 1) / playerTrail.size() * 0.75f;
                line(lines, mat, (float) (p1.x - cam.x), (float) (p1.y - cam.y), (float) (p1.z - cam.z),
                        (float) (p2.x - cam.x), (float) (p2.y - cam.y), (float) (p2.z - cam.z), cachedR, cachedG, cachedB, alpha);
                hasLines = true;
            }
        }

        if (hasQuads) {
            BuiltBuffer b = quads.endNullable();
            if (b != null) BufferRenderer.drawWithGlobalProgram(b);
        }
        if (hasTris) {
            BuiltBuffer b = tris.endNullable();
            if (b != null) BufferRenderer.drawWithGlobalProgram(b);
        }
        if (hasLines) {
            BuiltBuffer b = lines.endNullable();
            if (b != null) BufferRenderer.drawWithGlobalProgram(b);
        }

        matrices.pop();

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    // Градиентный куб: нижние грани яркие, верхние — прозрачные
    private void addGradientBox(BufferBuilder buf, Matrix4f mat,
                                float minX, float minY, float minZ,
                                float maxX, float maxY, float maxZ,
                                float r, float g, float b, float bottomA, float topA) {
        // низ
        buf.vertex(mat, minX, minY, minZ).color(r, g, b, bottomA);
        buf.vertex(mat, maxX, minY, minZ).color(r, g, b, bottomA);
        buf.vertex(mat, maxX, minY, maxZ).color(r, g, b, bottomA);
        buf.vertex(mat, minX, minY, maxZ).color(r, g, b, bottomA);
        // верх
        buf.vertex(mat, minX, maxY, minZ).color(r, g, b, topA);
        buf.vertex(mat, minX, maxY, maxZ).color(r, g, b, topA);
        buf.vertex(mat, maxX, maxY, maxZ).color(r, g, b, topA);
        buf.vertex(mat, maxX, maxY, minZ).color(r, g, b, topA);
        // север
        buf.vertex(mat, minX, minY, minZ).color(r, g, b, bottomA);
        buf.vertex(mat, minX, maxY, minZ).color(r, g, b, topA);
        buf.vertex(mat, maxX, maxY, minZ).color(r, g, b, topA);
        buf.vertex(mat, maxX, minY, minZ).color(r, g, b, bottomA);
        // юг
        buf.vertex(mat, minX, minY, maxZ).color(r, g, b, bottomA);
        buf.vertex(mat, maxX, minY, maxZ).color(r, g, b, bottomA);
        buf.vertex(mat, maxX, maxY, maxZ).color(r, g, b, topA);
        buf.vertex(mat, minX, maxY, maxZ).color(r, g, b, topA);
        // запад
        buf.vertex(mat, minX, minY, minZ).color(r, g, b, bottomA);
        buf.vertex(mat, minX, minY, maxZ).color(r, g, b, bottomA);
        buf.vertex(mat, minX, maxY, maxZ).color(r, g, b, topA);
        buf.vertex(mat, minX, maxY, minZ).color(r, g, b, topA);
        // восток
        buf.vertex(mat, maxX, minY, minZ).color(r, g, b, bottomA);
        buf.vertex(mat, maxX, maxY, minZ).color(r, g, b, topA);
        buf.vertex(mat, maxX, maxY, maxZ).color(r, g, b, topA);
        buf.vertex(mat, maxX, minY, maxZ).color(r, g, b, bottomA);
    }

    private void addOutlineBox(BufferBuilder buf, Matrix4f mat,
                               float minX, float minY, float minZ,
                               float maxX, float maxY, float maxZ,
                               float r, float g, float b, float a) {
        line(buf, mat, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(buf, mat, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(buf, mat, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(buf, mat, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);

        line(buf, mat, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buf, mat, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(buf, mat, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buf, mat, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);

        line(buf, mat, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(buf, mat, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buf, mat, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(buf, mat, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    private void addChinaHat(BufferBuilder buf, Matrix4f mat,
                             float cx, float baseY, float cz,
                             float radius, float height,
                             float r, float g, float b) {
        float tipY = baseY + height;
        for (int i = 0; i < SEGMENTS; i++) {
            float x1 = cx + COS_TABLE[i] * radius;
            float z1 = cz + SIN_TABLE[i] * radius;
            float x2 = cx + COS_TABLE[i + 1] * radius;
            float z2 = cz + SIN_TABLE[i + 1] * radius;
            // основание прозрачнее, вершина ярче
            buf.vertex(mat, cx, tipY, cz).color(r, g, b, 0.85f);
            buf.vertex(mat, x1, baseY, z1).color(r, g, b, 0.25f);
            buf.vertex(mat, x2, baseY, z2).color(r, g, b, 0.25f);
        }
    }

    private void addRingLines(BufferBuilder buf, Matrix4f mat,
                              float cx, float y, float cz, float radius,
                              float r, float g, float b, float a) {
        for (int i = 0; i < SEGMENTS; i++) {
            float x1 = cx + COS_TABLE[i] * radius;
            float z1 = cz + SIN_TABLE[i] * radius;
            float x2 = cx + COS_TABLE[i + 1] * radius;
            float z2 = cz + SIN_TABLE[i + 1] * radius;
            buf.vertex(mat, x1, y, z1).color(r, g, b, a);
            buf.vertex(mat, x2, y, z2).color(r, g, b, a);
        }
    }

    // Градиентное кольцо (треугольники, мягкое свечение)
    private void addRingGradient(BufferBuilder buf, Matrix4f mat,
                                 float cx, float y, float cz, float radius,
                                 float thickness, float r, float g, float b, float a) {
        for (int i = 0; i < SEGMENTS; i++) {
            float c1 = COS_TABLE[i], s1 = SIN_TABLE[i];
            float c2 = COS_TABLE[i + 1], s2 = SIN_TABLE[i + 1];
            float x1i = cx + c1 * (radius - thickness * 0.5f);
            float z1i = cz + s1 * (radius - thickness * 0.5f);
            float x1o = cx + c1 * (radius + thickness * 0.5f);
            float z1o = cz + s1 * (radius + thickness * 0.5f);
            float x2o = cx + c2 * (radius + thickness * 0.5f);
            float z2o = cz + s2 * (radius + thickness * 0.5f);
            float x2i = cx + c2 * (radius - thickness * 0.5f);
            float z2i = cz + s2 * (radius - thickness * 0.5f);

            buf.vertex(mat, x1i, y, z1i).color(r, g, b, 0f);
            buf.vertex(mat, x1o, y, z1o).color(r, g, b, a);
            buf.vertex(mat, x2o, y, z2o).color(r, g, b, a);

            buf.vertex(mat, x1i, y, z1i).color(r, g, b, 0f);
            buf.vertex(mat, x2o, y, z2o).color(r, g, b, a);
            buf.vertex(mat, x2i, y, z2i).color(r, g, b, 0f);
        }
    }

    private void addHealthBar(BufferBuilder buf, Matrix4f mat,
                              float cx, float baseY, float cz,
                              float width, float hpRatio) {
        float len = (float) Math.sqrt(cx * cx + cz * cz);
        float rightX = (len > 0.001f) ? (-cz / len) : 1.0f;
        float rightZ = (len > 0.001f) ? (cx / len) : 0.0f;
        float halfW = width * 0.5f;
        float barHeight = 0.07f;
        float xLeft = cx - rightX * halfW;
        float zLeft = cz - rightZ * halfW;
        float xRight = cx + rightX * halfW;
        float zRight = cz + rightZ * halfW;

        buf.vertex(mat, xLeft, baseY, zLeft).color(0.05f, 0.05f, 0.05f, 0.65f);
        buf.vertex(mat, xRight, baseY, zRight).color(0.05f, 0.05f, 0.05f, 0.65f);
        buf.vertex(mat, xRight, baseY + barHeight, zRight).color(0.05f, 0.05f, 0.05f, 0.65f);
        buf.vertex(mat, xLeft, baseY + barHeight, zLeft).color(0.05f, 0.05f, 0.05f, 0.65f);

        float fillW = width * hpRatio;
        float xFill = xLeft + rightX * fillW;
        float zFill = zLeft + rightZ * fillW;
        float hr = 1.0f - hpRatio;
        float hg = hpRatio;
        float hb = 0.1f;
        buf.vertex(mat, xLeft, baseY + 0.005f, zLeft).color(hr, hg, hb, 0.9f);
        buf.vertex(mat, xFill, baseY + 0.005f, zFill).color(hr, hg, hb, 0.9f);
        buf.vertex(mat, xFill, baseY + barHeight - 0.005f, zFill).color(hr, hg, hb, 0.9f);
        buf.vertex(mat, xLeft, baseY + barHeight - 0.005f, zLeft).color(hr, hg, hb, 0.9f);
    }

    private void line(BufferBuilder buf, Matrix4f mat,
                      float x1, float y1, float z1,
                      float x2, float y2, float z2,
                      float r, float g, float b, float a) {
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
    }

    private static final class JumpCircle {
        final double x, y, z;
        final long spawnTimeMs;
        JumpCircle(double x, double y, double z, long spawnTimeMs) {
            this.x = x; this.y = y; this.z = z; this.spawnTimeMs = spawnTimeMs;
        }
    }

    private static final class TrailPoint {
        final double x, y, z;
        final long timeMs;
        TrailPoint(double x, double y, double z, long timeMs) {
            this.x = x; this.y = y; this.z = z; this.timeMs = timeMs;
        }
    }

    public void renderHud(DrawContext context, MinecraftClient mc) { }
}
