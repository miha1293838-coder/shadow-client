package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class PulseESP extends Module {
    public PulseESP() { super("PulseESP", false); }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        Vec3d cameraPos = camera.getPos();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float pulse = (float) (Math.sin(System.currentTimeMillis() / 300.0) * 0.5 + 0.5);
        int alpha = 100 + (int) (pulse * 100);
        float expand = 0.05f + pulse * 0.05f;

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                Box box = entity.getBoundingBox();
                double minX = box.minX - cameraPos.x - expand;
                double minY = box.minY - cameraPos.y - expand;
                double minZ = box.minZ - cameraPos.z - expand;
                double maxX = box.maxX - cameraPos.x + expand;
                double maxY = box.maxY - cameraPos.y + expand;
                double maxZ = box.maxZ - cameraPos.z + expand;

                int r = 170, g = 0, b = 255;

                // Нижняя грань
                buffer.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, alpha);

                // Верхняя грань
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, alpha);

                // Вертикальные рёбра
                buffer.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, alpha);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
