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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class VisualsBundle2 extends Module {
    public boolean pulseESP = true;
    public boolean targetESP = true;
    public boolean chinaHat = true;
    public boolean pulseHalo = true;
    public boolean jumpCircles = true;
    public boolean damageIndicator = true;
    public boolean heldGlow = true;
    public boolean rainbow = true;
    public boolean outlineESP = true;
    public boolean healthBar = true;
    public boolean targetRing = true;
    public boolean trail = true;

    public float pulseSpeed = 1.0f;
    public float maxDistance = 50.0f;

    private long lastCpsTime = 0;
    private int cps = 0;
    private final List<TrailPoint> trailPoints = new ArrayList<>();

    private static class TrailPoint {
        final double x, y, z;
        final long time;

        TrailPoint(double x, double y, double z, long time) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.time = time;
        }
    }

    public VisualsBundle2() {
        super("VisualsBundle2", false);
    }

    private int getGradientColor(float offset) {
        if (!rainbow) return Color.HSBtoRGB(MainClient.hue, 1f, 1f);
        float hue = ((System.currentTimeMillis() % 3000L) / 3000f + offset) % 1.0f;
        if (hue < 0) hue += 1.0f;
        return Color.HSBtoRGB(hue, 1f, 1f);
    }

    private static int cR(int c) { return (c >> 16) & 0xFF; }
    private static int cG(int c) { return (c >> 8) & 0xFF; }
    private static int cB(int c) { return c & 0xFF; }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tessellator = Tessellator.getInstance();
        Vec3d cameraPos = camera.getPos();
        Vec3d playerLerp = mc.player.getLerpedPos(tickDelta);
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        long now = System.currentTimeMillis();

        float speed = Math.max(0.1f, pulseSpeed);
        float pulse = (float) (Math.sin(now / (300.0 / speed)) * 0.5 + 0.5);
        int fillAlpha = 55 + (int) (pulse * 45);
        int outlineAlpha = 170 + (int) (pulse * 70);

        BufferBuilder quadBuffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        if (pulseESP) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                    Vec3d ep = entity.getLerpedPos(tickDelta);
                    if (ep.squaredDistanceTo(playerLerp) > maxDistance * maxDistance) continue;
                    drawGradientBox(quadBuffer, matrix, lerpedBox(entity, tickDelta), cameraPos, 0f, fillAlpha);
                }
            }
        }

        Entity target = null;
        if (targetESP && mc.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity t = hitResult.getEntity();
            if (t instanceof LivingEntity && t != mc.player && t.isAlive()) {
                target = t;
                drawGradientBox(quadBuffer, matrix, lerpedBox(t, tickDelta), cameraPos, 0.15f, 90);
            }
        }

        if (heldGlow) {
            Vec3d look = mc.player.getRotationVec(tickDelta);
            Vec3d right = look.crossProduct(new Vec3d(0, 1, 0));
            if (right.lengthSquared() > 1e-4) right = right.normalize().multiply(0.32);
            Vec3d hand = new Vec3d(playerLerp.x, playerLerp.y + mc.player.getEyeHeight(mc.player.getPose()), playerLerp.z)
                    .add(look.multiply(0.55)).add(right).add(0, -0.25, 0);
            Box handBox = new Box(hand.x - 0.12, hand.y - 0.12, hand.z - 0.12,
                    hand.x + 0.12, hand.y + 0.12, hand.z + 0.12);
            drawGradientBox(quadBuffer, matrix, handBox, cameraPos, 0.4f, 80);
        }

        if (healthBar) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity living && entity != mc.player && living.isAlive()) {
                    Vec3d ep = living.getLerpedPos(tickDelta);
                    if (ep.squaredDistanceTo(playerLerp) > maxDistance * maxDistance) continue;
                    float ratio = Math.max(0f, Math.min(1f, living.getHealth() / living.getMaxHealth()));
                    drawHealthBar(quadBuffer, matrix, living, ep, cameraPos, ratio);
                }
            }
        }

        BuiltBuffer builtQuads = quadBuffer.endNullable();
        if (builtQuads != null) BufferRenderer.drawWithGlobalProgram(builtQuads);

        BufferBuilder triBuffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        if (chinaHat) {
            for (Entity entity : mc.world.getEntities()) {
                if (!(entity instanceof PlayerEntity) || !entity.isAlive()) continue;
                boolean selfFirstPerson = (entity == mc.player && mc.options.getPerspective().isFirstPerson());
                if (selfFirstPerson) continue;
                Vec3d ep = entity.getLerpedPos(tickDelta);
                if (ep.squaredDistanceTo(playerLerp) > maxDistance * maxDistance) continue;
                drawGradientCone(triBuffer, matrix,
                        ep.x - cameraPos.x, ep.y - cameraPos.y + entity.getHeight() + 0.05, ep.z - cameraPos.z,
                        0.55f, 0.32f, 145);
            }
        }

        if (pulseHalo) {
            drawGradientRing(triBuffer, matrix,
                    playerLerp.x - cameraPos.x, playerLerp.y - cameraPos.y + 0.02, playerLerp.z - cameraPos.z,
                    0.45f + pulse * 0.15f, 0.65f + pulse * 0.15f, 0.0f, 125);
        }

        if (jumpCircles && !mc.player.isOnGround()) {
            drawGradientRing(triBuffer, matrix,
                    playerLerp.x - cameraPos.x, playerLerp.y - cameraPos.y + 0.01, playerLerp.z - cameraPos.z,
                    0.5f, 0.85f, 0.35f, 140);
        }

        if (targetRing && target != null) {
            Vec3d ep = target.getLerpedPos(tickDelta);
            drawGradientRing(triBuffer, matrix,
                    ep.x - cameraPos.x, ep.y - cameraPos.y + 0.02, ep.z - cameraPos.z,
                    0.55f + pulse * 0.2f, 0.75f + pulse * 0.2f, 0.5f, 160);
        }

        if (trail) {
            if (trailPoints.isEmpty() || now - trailPoints.get(trailPoints.size() - 1).time > 60) {
                trailPoints.add(new TrailPoint(playerLerp.x, playerLerp.y, playerLerp.z, now));
            }
            trailPoints.removeIf(p -> now - p.time > 1200);
            for (int i = 0; i < trailPoints.size(); i++) {
                TrailPoint p = trailPoints.get(i);
                float life = 1f - (now - p.time) / 1200f;
                if (life <= 0) continue;
                int trailAlpha = (int) (life * 90);
                float r = 0.45f * life + 0.15f;
                drawGradientRing(triBuffer, matrix,
                        p.x - cameraPos.x, p.y - cameraPos.y + 0.01, p.z - cameraPos.z,
                        r * 0.7f, r, i * 0.1f, trailAlpha);
            }
        }

        BuiltBuffer builtTris = triBuffer.endNullable();
        if (builtTris != null) BufferRenderer.drawWithGlobalProgram(builtTris);

        BufferBuilder lineBuffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        if (outlineESP) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                    Vec3d ep = entity.getLerpedPos(tickDelta);
                    if (ep.squaredDistanceTo(playerLerp) > maxDistance * maxDistance) continue;
                    drawBoxOutline(lineBuffer, matrix, lerpedBox(entity, tickDelta), cameraPos, 0f, outlineAlpha);
                }
            }
        }

        if (targetESP && target != null) {
            drawBoxOutline(lineBuffer, matrix, lerpedBox(target, tickDelta), cameraPos, 0.5f, 255);
        }

        if (damageIndicator) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity living && entity != mc.player && living.isAlive() && living.hurtTime > 0) {
                    Vec3d ep = living.getLerpedPos(tickDelta);
                    double x = ep.x - cameraPos.x;
                    double y = ep.y + living.getHeight() + 0.35 - cameraPos.y;
                    double z = ep.z - cameraPos.z;
                    line(lineBuffer, matrix, (float)(x - 0.12), (float)y, (float)z, (float)(x + 0.12), (float)y, (float)z, 255, 30, 30, 220);
                    line(lineBuffer, matrix, (float)x, (float)(y - 0.12), (float)z, (float)x, (float)(y + 0.12), (float)z, 255, 30, 30, 220);
                    line(lineBuffer, matrix, (float)x, (float)y, (float)(z - 0.12), (float)x, (float)y, (float)(z + 0.12), 255, 30, 30, 220);
                }
            }
        }

        BuiltBuffer builtLines = lineBuffer.endNullable();
        if (builtLines != null) BufferRenderer.drawWithGlobalProgram(builtLines);

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private Box lerpedBox(Entity entity, float tickDelta) {
        Vec3d ep = entity.getLerpedPos(tickDelta);
        return entity.getBoundingBox().offset(ep.x - entity.getX(), ep.y - entity.getY(), ep.z - entity.getZ());
    }

    private void line(BufferBuilder buf, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
        buf.vertex(m, x1, y1, z1).color(r, g, b, a);
        buf.vertex(m, x2, y2, z2).color(r, g, b, a);
    }

    private void drawBoxOutline(BufferBuilder buffer, Matrix4f matrix, Box box, Vec3d cam, float phase, int a) {
        float minX = (float)(box.minX - cam.x), minY = (float)(box.minY - cam.y), minZ = (float)(box.minZ - cam.z);
        float maxX = (float)(box.maxX - cam.x), maxY = (float)(box.maxY - cam.y), maxZ = (float)(box.maxZ - cam.z);
        int c = getGradientColor(phase);
        int r = cR(c), g = cG(c), b = cB(c);

        line(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
        line(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    private void drawHealthBar(BufferBuilder buffer, Matrix4f matrix, LivingEntity entity, Vec3d lerpedPos, Vec3d camPos, float ratio) {
        double y = lerpedPos.y + entity.getHeight() + 0.55;
        Vec3d toCam = new Vec3d(camPos.x - lerpedPos.x, 0, camPos.z - lerpedPos.z);
        if (toCam.lengthSquared() < 1e-4) return;
        toCam = toCam.normalize();
        Vec3d right = new Vec3d(-toCam.z, 0, toCam.x);
        float halfW = 0.42f;
        float h = 0.07f;
        Vec3d left = new Vec3d(lerpedPos.x, 0, lerpedPos.z).add(right.multiply(-halfW));
        float by = (float) (y - camPos.y);

        putQuadH(buffer, matrix, left, right, 2 * halfW, h, by, camPos, 0, 0, 0, 150);

        int r, g;
        if (ratio > 0.5f) {
            r = (int)((1f - ratio) * 2 * 255);
            g = 255;
        } else {
            r = 255;
            g = (int)(ratio * 2 * 255);
        }
        putQuadH(buffer, matrix, left, right, 2 * halfW * ratio, h, by, camPos, r, g, 0, 220);
    }

    private void putQuadH(BufferBuilder buf, Matrix4f m, Vec3d left, Vec3d right, float width, float h, float y, Vec3d cam, int r, int g, int b, int a) {
        float x1 = (float)(left.x - cam.x);
        float z1 = (float)(left.z - cam.z);
        float x2 = (float)(left.x + right.x * width - cam.x);
        float z2 = (float)(left.z + right.z * width - cam.z);

        buf.vertex(m, x1, y - h / 2, z1).color(r, g, b, a);
        buf.vertex(m, x2, y - h / 2, z2).color(r, g, b, a);
        buf.vertex(m, x2, y + h / 2, z2).color(r, g, b, a);
        buf.vertex(m, x1, y + h / 2, z1).color(r, g, b, a);
    }

    private void drawGradientBox(BufferBuilder buffer, Matrix4f matrix, Box box, Vec3d cam, float phaseOffset, int a) {
        float minX = (float)(box.minX - cam.x), minY = (float)(box.minY - cam.y), minZ = (float)(box.minZ - cam.z);
        float maxX = (float)(box.maxX - cam.x), maxY = (float)(box.maxY - cam.y), maxZ = (float)(box.maxZ - cam.z);

        int bottomCol = getGradientColor(phaseOffset);
        int topCol = getGradientColor(phaseOffset + 0.25f);
        int bR = cR(bottomCol), bG = cG(bottomCol), bB = cB(bottomCol);
        int tR = cR(topCol), tG = cG(topCol), tB = cB(topCol);

        buffer.vertex(matrix, minX, minY, minZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(bR, bG, bB, a);

        buffer.vertex(matrix, minX, maxY, minZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(tR, tG, tB, a);

        buffer.vertex(matrix, minX, minY, minZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(bR, bG, bB, a);

        buffer.vertex(matrix, minX, minY, maxZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(tR, tG, tB, a);

        buffer.vertex(matrix, minX, minY, minZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(tR, tG, tB, a);

        buffer.vertex(matrix, maxX, minY, minZ).color(bR, bG, bB, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(tR, tG, tB, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(bR, bG, bB, a);
    }

    private void drawGradientCone(BufferBuilder buffer, Matrix4f matrix, double x, double y, double z, float radius, float height, int a) {
        int segments = 32;
        float tipX = (float) x, tipY = (float)(y + height), tipZ = (float) z;
        int tipCol = getGradientColor(0.5f);
        int tR = cR(tipCol), tG = cG(tipCol), tB = cB(tipCol);

        for (int i = 0; i < segments; i++) {
            double a1 = Math.toRadians(i * 360.0 / segments);
            double a2 = Math.toRadians((i + 1) * 360.0 / segments);
            int baseCol = getGradientColor(i / (float) segments);
            int bR = cR(baseCol), bG = cG(baseCol), bB = cB(baseCol);

            float x1 = (float)(x + Math.cos(a1) * radius), z1 = (float)(z + Math.sin(a1) * radius);
            float x2 = (float)(x + Math.cos(a2) * radius), z2 = (float)(z + Math.sin(a2) * radius);

            buffer.vertex(matrix, tipX, tipY, tipZ).color(tR, tG, tB, a);
            buffer.vertex(matrix, x1, (float) y, z1).color(bR, bG, bB, a / 3);
            buffer.vertex(matrix, x2, (float) y, z2).color(bR, bG, bB, a / 3);
        }
    }

    private void drawGradientRing(BufferBuilder buffer, Matrix4f matrix, double x, double y, double z, float innerR, float outerR, float phaseOffset, int a) {
        int segments = 36;
        for (int i = 0; i < segments; i++) {
            double a1 = Math.toRadians(i * 360.0 / segments);
            double a2 = Math.toRadians((i + 1) * 360.0 / segments);
            float cos1 = (float) Math.cos(a1), sin1 = (float) Math.sin(a1);
            float cos2 = (float) Math.cos(a2), sin2 = (float) Math.sin(a2);

            float inX1 = (float)(x + cos1 * innerR), inZ1 = (float)(z + sin1 * innerR);
            float outX1 = (float)(x + cos1 * outerR), outZ1 = (float)(z + sin1 * outerR);
            float inX2 = (float)(x + cos2 * innerR), inZ2 = (float)(z + sin2 * innerR);
            float outX2 = (float)(x + cos2 * outerR), outZ2 = (float)(z + sin2 * outerR);

            int col1 = getGradientColor(phaseOffset + i / (float) segments);
            int col2 = getGradientColor(phaseOffset + (i + 1) / (float) segments);
            int r1 = cR(col1), g1 = cG(col1), b1 = cB(col1);
            int r2 = cR(col2), g2 = cG(col2), b2 = cB(col2);

            buffer.vertex(matrix, inX1, (float) y, inZ1).color(r1, g1, b1, 0);
            buffer.vertex(matrix, outX1, (float) y, outZ1).color(r1, g1, b1, a);
            buffer.vertex(matrix, outX2, (float) y, outZ2).color(r2, g2, b2, a);

            buffer.vertex(matrix, inX1, (float) y, inZ1).color(r1, g1, b1, 0);
            buffer.vertex(matrix, outX2, (float) y, outZ2).color(r2, g2, b2, a);
            buffer.vertex(matrix, inX2, (float) y, inZ2).color(r2, g2, b2, 0);
        }
    }

    public void renderHud(DrawContext context, MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;

        String title = "SHADOW CLIENT";
        int charX = 10;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            int charCol = getGradientColor(i * 0.06f);
            context.drawTextWithShadow(mc.textRenderer, "§l" + ch, charX, 10, charCol);
            charX += mc.textRenderer.getWidth("§l" + ch);
        }

        context.drawTextWithShadow(mc.textRenderer, "§dShadow §fClient §7v1.0", 10, 22, 0xFFFFFF);
        context.drawTextWithShadow(mc.textRenderer, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), 10, 34, 0xFFFFFF);
        context.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), 10, 46, 0xFFFFFF);

        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        context.drawTextWithShadow(mc.textRenderer, "Ping: " + ping + " ms", 10, 58, 0xFFFFFF);

        for (int i = 0; i < 4; i++) {
            ItemStack armor = mc.player.getInventory().
            ItemStack armor = mc.player.getInventory().getArmorStack(i);
            if (!armor.isEmpty()) context.drawItem(armor, 10 + i * 20, 70);
        }
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) context.drawItem(stack, 10 + i * 20, 100);
        }

        int totems = 0;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) totems++;
        }
        context.drawTextWithShadow(mc.textRenderer, "Totems: " + totems, 10, 125, 0xFFAA00);

        if (mc.options.attackKey.isPressed() && System.currentTimeMillis() - lastCpsTime > 50) {
            cps++;
            lastCpsTime = System.currentTimeMillis();
        }
        if (System.currentTimeMillis() - lastCpsTime > 1000) cps = 0;
        context.drawTextWithShadow(mc.textRenderer, "CPS: " + cps, 10, 137, 0xFFFFFF);
    }
}
