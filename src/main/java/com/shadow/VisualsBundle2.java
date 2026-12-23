package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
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

public class VisualsBundle2 extends Module {
    public boolean pulseESP = true;
    public boolean targetESP = true;
    public boolean chinaHat = true;
    public boolean pulseHalo = true;
    public boolean jumpCircles = true;
    public boolean damageIndicator = true;
    public boolean heldGlow = true;
    public boolean rainbow = true;

    private long lastCpsTime = 0;
    private int cps = 0;

    public VisualsBundle2() {
        super("VisualsBundle2", false);
    }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        Vec3d cameraPos = camera.getPos();
        Vec3d playerPos = mc.player.getPos();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float pulse = (float) (Math.sin(System.currentTimeMillis() / 300.0) * 0.5 + 0.5);
        int alpha = 100 + (int) (pulse * 100);

        float hue = rainbow ? (System.currentTimeMillis() % 3000) / 3000f : MainClient.hue;
        int color = java.awt.Color.HSBtoRGB(hue, 1f, 1f);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        if (pulseESP) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                    drawBox(buffer, matrix, entity.getBoundingBox(), cameraPos, r, g, b, alpha);
                }
            }
        }

        if (targetESP && mc.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity target = hitResult.getEntity();
            if (target instanceof LivingEntity && target != mc.player) {
                drawBox(buffer, matrix, target.getBoundingBox(), cameraPos, r, g, b, 220);
                drawLine(buffer, matrix, playerPos, target.getPos().add(0, target.getHeight() / 2, 0), cameraPos, r, g, b, 220);
            }
        }

        if (chinaHat) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                    double baseX = entity.getX() - cameraPos.x;
                    double baseY = entity.getY() - cameraPos.y + entity.getHeight() + 0.3;
                    double baseZ = entity.getZ() - cameraPos.z;
                    float baseRadius = 0.4f + pulse * 0.1f;

                    for (int level = 0; level < 3; level++) {
                        float radius = baseRadius * (1.0f - level * 0.3f);
                        double y = baseY + level * 0.15;
                        drawCircle(buffer, matrix, baseX, y, baseZ, radius, r, g, b, alpha - level * 40);
                    }
                }
            }
        }

        if (pulseHalo) {
            drawCircle(buffer, matrix, playerPos.x - cameraPos.x, playerPos.y - cameraPos.y + 0.05,
                    playerPos.z - cameraPos.z, 0.6f + pulse * 0.2f, r, g, b, alpha);
        }

        if (jumpCircles && !mc.player.isOnGround()) {
            drawCircle(buffer, matrix, playerPos.x - cameraPos.x, playerPos.y - cameraPos.y,
                    playerPos.z - cameraPos.z, 0.6f, r, g, b, 150);
        }

        if (damageIndicator) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity living && entity != mc.player && living.isAlive() && living.hurtTime > 0) {
                    double x = living.getX() - cameraPos.x;
                    double y = living.getY() + living.getHeight() + 0.5 - cameraPos.y;
                    double z = living.getZ() - cameraPos.z;
                    buffer.vertex(matrix, (float) (x - 0.1), (float) y, (float) z).color(255, 0, 0, 200);
                    buffer.vertex(matrix, (float) (x + 0.1), (float) y, (float) z).color(255, 0, 0, 200);
                    buffer.vertex(matrix, (float) x, (float) y, (float) (z - 0.1)).color(255, 0, 0, 200);
                    buffer.vertex(matrix, (float) x, (float) y, (float) (z + 0.1)).color(255, 0, 0, 200);
                }
            }
        }

        if (heldGlow) {
            Vec3d look = mc.player.getRotationVec(1.0f);
            Vec3d right = look.crossProduct(new Vec3d(0, 1, 0)).normalize().multiply(0.3);
            Vec3d hand = playerPos.add(look.multiply(0.6)).add(right).add(0, -0.2, 0);
            Box handBox = new Box(hand.x - 0.15, hand.y - 0.15, hand.z - 0.15,
                    hand.x + 0.15, hand.y + 0.15, hand.z + 0.15);
            drawBox(buffer, matrix, handBox, cameraPos, r, g, b, 180);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public void renderHud(DrawContext context, MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;

        float hue = rainbow ? (System.currentTimeMillis() % 3000) / 3000f : MainClient.hue;
        int rainbowColor = java.awt.Color.HSBtoRGB(hue, 1f, 1f);
        context.drawTextWithShadow(mc.textRenderer, "§lSHADOW CLIENT", 10, 10, rainbowColor);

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

    private void drawBox(BufferBuilder buffer, Matrix4f matrix, Box box, Vec3d cam, int r, int g, int b, int a) {
        double minX = box.minX - cam.x, minY = box.minY - cam.y, minZ = box.minZ - cam.z;
        double maxX = box.maxX - cam.x, maxY = box.maxY - cam.y, maxZ = box.maxZ - cam.z;
        buffer.vertex(matrix, (float)minX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)maxZ).color(r,g,b,a);
    }

    private void drawLine(BufferBuilder buffer, Matrix4f matrix, Vec3d from, Vec3d to, Vec3d cam, int r, int g, int b, int a) {
        buffer.vertex(matrix, (float)(from.x - cam.x), (float)(from.y - cam.y), (float)(from.z - cam.z)).color(r,g,b,a);
        buffer.vertex(matrix, (float)(to.x - cam.x), (float)(to.y - cam.y), (float)(to.z - cam.z)).color(r,g,b,a);
    }

    private void drawCircle(BufferBuilder buffer, Matrix4f matrix, double x, double y, double z, float radius, int r, int g, int b, int a) {
        int segments = 16;
        for (int i = 0; i < segments; i++) {
            double a1 = Math.toRadians(i * 360.0 / segments);
            double a2 = Math.toRadians((i + 1) * 360.0 / segments);
            buffer.vertex(matrix, (float)(x + Math.cos(a1) * radius), (float)y, (float)(z + Math.sin(a1) * radius)).color(r,g,b,a);
            buffer.vertex(matrix, (float)(x + Math.cos(a2) * radius), (float)y, (float)(z + Math.sin(a2) * radius)).color(r,g,b,a);
        }
    }
}
