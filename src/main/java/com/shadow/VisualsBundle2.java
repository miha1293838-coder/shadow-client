package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public class VisualsBundle2 extends Module {
    public boolean pulseESP = true;
    public boolean targetESP = true;
    public boolean chinaHat = true;
    public boolean pulseHalo = true;
    public boolean jumpCircles = true;
    public boolean healthBar = true;
    public boolean targetRing = true;
    public boolean outlineESP = true;
    public boolean handGlow = true;
    public boolean rainbow = true;
    public boolean heldGlow = true;
    public boolean trail = true;
    public float pulseSpeed = 1.0f;
    public float maxDistance = 50.0f;

    public VisualsBundle2() { super("VisualsBundle2", false); }

    private int getColor(float offset) {
        if (!rainbow) return Color.HSBtoRGB(MainClient.hue, 1f, 1f);
        float hue = ((System.currentTimeMillis() % 3000L) / 3000f + offset) % 1.0f;
        if (hue < 0) hue += 1.0f;
        return Color.HSBtoRGB(hue, 1f, 1f);
    }

    private int handColor() {
        long now = System.currentTimeMillis();
        int mode = HandShader.mode;
        if (mode == 0) { // fire
            float f = 0.5f + 0.5f * (float) Math.sin(now / 180.0);
            return Color.HSBtoRGB(0.08f - f * 0.05f, 1f, 1f);
        } else if (mode == 1) { // water
            float f = 0.5f + 0.5f * (float) Math.sin(now / 300.0);
            return Color.HSBtoRGB(0.55f + f * 0.08f, 1f, 1f);
        } else if (mode == 2) { // rainbow
            return Color.HSBtoRGB((now % 3000L) / 3000f, 1f, 1f);
        } else if (mode == 3) { // pulse
            float p = 0.5f + 0.5f * (float) Math.sin(now / 200.0);
            return Color.HSBtoRGB(0.6f, 0.4f + p * 0.6f, 1f);
        }
        return Color.HSBtoRGB(MainClient.hue, 1f, 1f);
    }

    private Vec3d lerpPos(Entity e, float tickDelta) {
        return new Vec3d(
                MathHelper.lerp(tickDelta, e.prevX, e.getX()),
                MathHelper.lerp(tickDelta, e.prevY, e.getY()),
                MathHelper.lerp(tickDelta, e.prevZ, e.getZ())
        );
    }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        Vec3d cam = camera.getPos();
        Vec3d pPos = mc.player.getPos();
        Matrix4f mat = matrices.peek().getPositionMatrix();

        long now = System.currentTimeMillis();
        float speed = Math.max(0.1f, pulseSpeed);
        float pulse = (float) (Math.sin(now / (300.0 / speed)) * 0.5 + 0.5);
        int fillAlpha = 55 + (int) (pulse * 45);

        // === QUADS: кубы + хп ===
        BufferBuilder quads = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        if (pulseESP) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity && e != mc.player && e.isAlive()) {
                    if (e.getPos().squaredDistanceTo(pPos) > maxDistance * maxDistance) continue;
                    Box b = interpolatedBox(e, tickDelta);
                    box(quads, mat, b, cam, 0f, fillAlpha);
                }
            }
        }

        Entity target = null;
        if (targetESP && mc.crosshairTarget instanceof EntityHitResult hit) {
            Entity t = hit.getEntity();
            if (t instanceof LivingEntity && t != mc.player && t.isAlive()) {
                target = t;
                box(quads, mat, interpolatedBox(t, tickDelta), cam, 0.2f, 170);
            }
        }

        if (healthBar) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof LivingEntity living && e != mc.player && living.isAlive()) {
                    if (e.getPos().squaredDistanceTo(pPos) > maxDistance * maxDistance) continue;
                    drawHealthBar(quads, mat, living, lerpPos(living, tickDelta), cam);
                }
            }
        }

        BuiltBuffer qb = quads.endNullable();
        if (qb != null) BufferRenderer.drawWithGlobalProgram(qb);

        // === TRIANGLES: кольца + конус ===
        BufferBuilder tris = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        if (chinaHat) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity && e != mc.player && e.isAlive()) {
                    if (e.getPos().squaredDistanceTo(pPos) > maxDistance * maxDistance) continue;
                    Vec3d lp = lerpPos(e, tickDelta);
                    cone(tris, mat, lp.x - cam.x, lp.y - cam.y + e.getHeight() + 0.05, lp.z - cam.z, 0.5f, 0.3f);
                }
            }
        }

        if (pulseHalo) ring(tris, mat, pPos.x - cam.x, pPos.y - cam.y + 0.02, pPos.z - cam.z, 0.45f, 0.65f);
        if (jumpCircles && !mc.player.isOnGround()) ring(tris, mat, pPos.x - cam.x, pPos.y - cam.y + 0.01, pPos.z - cam.z, 0.5f, 0.85f);

        if (targetRing && target != null) {
            Vec3d lp = lerpPos(target, tickDelta);
            ring(tris, mat, lp.x - cam.x, lp.y - cam.y + 0.02, lp.z - cam.z, 0.55f, 0.75f);
        }

        BuiltBuffer tb = tris.endNullable();
        if (tb != null) BufferRenderer.drawWithGlobalProgram(tb);

        // === LINES: обводка ===
        BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        if (outlineESP) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity && e != mc.player && e.isAlive()) {
                    if (e.getPos().squaredDistanceTo(pPos) > maxDistance * maxDistance) continue;
                    outline(lines, mat, interpolatedBox(e, tickDelta), cam, 0f, 220);
                }
            }
        }

        BuiltBuffer lb = lines.endNullable();
        if (lb != null) BufferRenderer.drawWithGlobalProgram(lb);

        // === РУКА: шейдер-подобное свечение в view-space (без миксинов) ===
        if (handGlow && mc.options.getPerspective().isFirstPerson()) {
            renderHandGlow(tess);
        }

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private void renderHandGlow(Tessellator tess) {
        // Рисуем в view-space: отдельный батч с identity-матрицей,
        // координаты как у ванильной руки в первом лице.
        BufferBuilder hb = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f view = new Matrix4f();

        int col = handColor();
        int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, b = col & 0xFF;
        int a = 220;

        // Позиция руки/предмета в view-space (первое лицо)
        float cx = 0.56f, cy = -0.52f, cz = -0.80f;
        float sx = 0.26f, sy = 0.30f, sz = 0.26f;

        // внешний контур
        handBox(hb, view, cx, cy, cz, sx, sy, sz, r, g, b, a);
        // внутренний яркий контур
        int br = Math.min(255, r + 90), bg = Math.min(255, g + 90), bb = Math.min(255, b + 90);
        handBox(hb, view, cx, cy, cz, sx * 0.85f, sy * 0.85f, sz * 0.85f, br, bg, bb, 140);

        BuiltBuffer buf = hb.endNullable();
        if (buf != null) BufferRenderer.drawWithGlobalProgram(buf);
    }

    private void handBox(BufferBuilder b, Matrix4f m, float cx, float cy, float cz,
                         float sx, float sy, float sz, int r, int g, int bl, int a) {
        float x1 = cx - sx, x2 = cx + sx;
        float y1 = cy - sy, y2 = cy + sy;
        float z1 = cz - sz, z2 = cz + sz;

        line(b, m, x1, y1, z1, x2, y1, z1, r, g, bl, a);
        line(b, m, x2, y1, z1, x2, y1, z2, r, g, bl, a);
        line(b, m, x2, y1, z2, x1, y1, z2, r, g, bl, a);
        line(b, m, x1, y1, z2, x1, y1, z1, r, g, bl, a);

        line(b, m, x1, y2, z1, x2, y2, z1, r, g, bl, a);
        line(b, m, x2, y2, z1, x2, y2, z2, r, g, bl, a);
        line(b, m, x2, y2, z2, x1, y2, z2, r, g, bl, a);
        line(b, m, x1, y2, z2, x1, y2, z1, r, g, bl, a);

        line(b, m, x1, y1, z1, x1, y2, z1, r, g, bl, a);
        line(b, m, x2, y1, z1, x2, y2, z1, r, g, bl, a);
        line(b, m, x2, y1, z2, x2, y2, z2, r, g, bl, a);
        line(b, m, x1, y1, z2, x1, y2, z2, r, g, bl, a);
    }

    private Box interpolatedBox(Entity e, float tickDelta) {
        Vec3d lp = lerpPos(e, tickDelta);
        return e.getBoundingBox().offset(lp.x - e.getX(), lp.y - e.getY(), lp.z - e.getZ());
    }

    private void box(BufferBuilder b, Matrix4f m, Box box, Vec3d c, float phase, int a) {
        float x1 = (float)(box.minX - c.x), y1 = (float)(box.minY - c.y), z1 = (float)(box.minZ - c.z);
        float x2 = (float)(box.maxX - c.x), y2 = (float)(box.maxY - c.y), z2 = (float)(box.maxZ - c.z);
        int col = getColor(phase);
        int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, bl = col & 0xFF;

        // низ
        v(b, m, x1, y1, z1, r, g, bl, a); v(b, m, x2, y1, z1, r, g, bl, a);
        v(b, m, x2, y1, z2, r, g, bl, a); v(b, m, x1, y1, z2, r, g, bl, a);
        // верх
        v(b, m, x1, y2, z1, r, g, bl, a); v(b, m, x1, y2, z2, r, g, bl, a);
        v(b, m, x2, y2, z2, r, g, bl, a); v(b, m, x2, y2, z1, r, g, bl, a);
        // стороны
        v(b, m, x1, y1, z1, r, g, bl, a); v(b, m, x1, y2, z1, r, g, bl, a);
        v(b, m, x2, y2, z1, r, g, bl, a); v(b, m, x2, y1, z1, r, g, bl, a);

        v(b, m, x1, y1, z2, r, g, bl, a); v(b, m, x2, y1, z2, r, g, bl, a);
        v(b, m, x2, y2, z2, r, g, bl, a); v(b, m, x1, y2, z2, r, g, bl, a);

        v(b, m, x1, y1, z1, r, g, bl, a); v(b, m, x1, y1, z2, r, g, bl, a);
        v(b, m, x1, y2, z2, r, g, bl, a); v(b, m, x1, y2, z1, r, g, bl, a);

        v(b, m, x2, y1, z1, r, g, bl, a); v(b, m, x2, y2, z1, r, g, bl, a);
        v(b, m, x2, y2, z2, r, g, bl, a); v(b, m, x2, y1, z2, r, g, bl, a);
    }

    private void v(BufferBuilder b, Matrix4f m, float x, float y, float z, int r, int g, int bl, int a) {
        b.vertex(m, x, y, z).color(r, g, bl, a);
    }

    private void cone(BufferBuilder b, Matrix4f m, double x, double y, double z, float r, float h) {
        int seg = 24;
        int col = getColor(0.5f);
        int cr = (col >> 16) & 0xFF, cg = (col >> 8) & 0xFF, cb = col & 0xFF;
        for (int i = 0; i < seg; i++) {
            double a1 = Math.toRadians(i * 360.0 / seg), a2 = Math.toRadians((i + 1) * 360.0 / seg);
            float x1 = (float)(x + Math.cos(a1) * r), z1 = (float)(z + Math.sin(a1) * r);
            float x2 = (float)(x + Math.cos(a2) * r), z2 = (float)(z + Math.sin(a2) * r);
            b.vertex(m, (float)x, (float)(y + h), (float)z).color(cr, cg, cb, 140);
            b.vertex(m, x1, (float)y, z1).color(cr, cg, cb, 45);
            b.vertex(m, x2, (float)y, z2).color(cr, cg, cb, 45);
        }
    }

    private void ring(BufferBuilder b, Matrix4f m, double x, double y, double z, float in, float out) {
        int seg = 24;
        for (int i = 0; i < seg; i++) {
            double a1 = Math.toRadians(i * 360.0 / seg), a2 = Math.toRadians((i + 1) * 360.0 / seg);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float c2 = (float) Math.cos(a2), s2 = (float) Math.sin(a2);
            int col = getColor(i / (float) seg);
            int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, bl = col & 0xFF;
            b.vertex(m, (float)(x + c1 * in), (float)y, (float)(z + s1 * in)).color(r, g, bl, 0);
            b.vertex(m, (float)(x + c1 * out), (float)y, (float)(z + s1 * out)).color(r, g, bl, 130);
            b.vertex(m, (float)(x + c2 * out), (float)y, (float)(z + s2 * out)).color(r, g, bl, 130);
            b.vertex(m, (float)(x + c1 * in), (float)y, (float)(z + s1 * in)).color(r, g, bl, 0);
            b.vertex(m, (float)(x + c2 * out), (float)y, (float)(z + s2 * out)).color(r, g, bl, 130);
            b.vertex(m, (float)(x + c2 * in), (float)y, (float)(z + s2 * in)).color(r, g, bl, 0);
        }
    }

    private void outline(BufferBuilder b, Matrix4f m, Box box, Vec3d c, float phase, int a) {
        float x1 = (float)(box.minX - c.x), y1 = (float)(box.minY - c.y), z1 = (float)(box.minZ - c.z);
        float x2 = (float)(box.maxX - c.x), y2 = (float)(box.maxY - c.y), z2 = (float)(box.maxZ - c.z);
        int col = getColor(phase);
        int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, bl = col & 0xFF;
        line(b, m, x1, y1, z1, x2, y1, z1, r, g, bl, a);
        line(b, m, x2, y1, z1, x2, y1, z2, r, g, bl, a);
        line(b, m, x2, y1, z2, x1, y1, z2, r, g, bl, a);
        line(b, m, x1, y1, z2, x1, y1, z1, r, g, bl, a);
        line(b, m, x1, y2, z1, x2, y2, z1, r, g, bl, a);
        line(b, m, x2, y2, z1, x2, y2, z2, r, g, bl, a);
        line(b, m, x2, y2, z2, x1, y2, z2, r, g, bl, a);
        line(b, m, x1, y2, z2, x1, y2, z1, r, g, bl, a);
        line(b, m, x1, y1, z1, x1, y2, z1, r, g, bl, a);
        line(b, m, x2, y1, z1, x2, y2, z1, r, g, bl, a);
        line(b, m, x2, y1, z2, x2, y2, z2, r, g, bl, a);
        line(b, m, x1, y1, z2, x1, y2, z2, r, g, bl, a);
    }

    private void line(BufferBuilder b, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int bl, int a) {
        b.vertex(m, x1, y1, z1).color(r, g, bl, a);
        b.vertex(m, x2, y2, z2).color(r, g, bl, a);
    }

    private void drawHealthBar(BufferBuilder b, Matrix4f m, LivingEntity e, Vec3d lp, Vec3d cam) {
        float ratio = Math.max(0f, Math.min(1f, e.getHealth() / e.getMaxHealth()));
        double y = lp.y + e.getHeight() + 0.55;
        Vec3d toCam = new Vec3d(cam.x - lp.x, 0, cam.z - lp.z);
        if (toCam.lengthSquared() < 1e-4) return;
        toCam = toCam.normalize();
        Vec3d right = new Vec3d(-toCam.z, 0, toCam.x);
        float halfW = 0.42f, h = 0.07f;
        Vec3d left = new Vec3d(lp.x, 0, lp.z).add(right.multiply(-halfW));
        float by = (float)(y - cam.y);
        putQuad(b, m, left, right, 2 * halfW, h, by, cam, 0, 0, 0, 150);
        int r, g;
        if (ratio > 0.5f) { r = (int)((1f - ratio) * 2 * 255); g = 255; }
        else { r = 255; g = (int)(ratio * 2 * 255); }
        putQuad(b, m, left, right, 2 * halfW * ratio, h, by, cam, r, g, 0, 220);
    }

    private void putQuad(BufferBuilder b, Matrix4f m, Vec3d left, Vec3d right, float w, float h, float y, Vec3d cam, int r, int g, int bl, int a) {
        float x1 = (float)(left.x - cam.x), z1 = (float)(left.z - cam.z);
        float x2 = (float)(left.x + right.x * w - cam.x), z2 = (float)(left.z + right.z * w - cam.z);
        v(b, m, x1, y - h / 2, z1, r, g, bl, a); v(b, m, x2, y - h / 2, z2, r, g, bl, a);
        v(b, m, x2, y + h / 2, z2, r, g, bl, a); v(b, m, x1, y + h / 2, z1, r, g, bl, a);
    }

    public void renderHud(DrawContext context, MinecraftClient mc) { }
}
