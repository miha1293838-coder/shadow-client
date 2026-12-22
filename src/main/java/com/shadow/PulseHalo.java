package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class PulseHalo extends Module {
    public PulseHalo() { super("PulseHalo", false); }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        Vec3d cameraPos = camera.getPos();
        Vec3d pos = mc.player.getPos();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float pulse = (float) (Math.sin(System.currentTimeMillis() / 300.0) * 0.5 + 0.5);
        int alpha = 100 + (int) (pulse * 100);
        double radius = 0.6 + pulse * 0.2;

        double x = pos.x - cameraPos.x;
        double y = pos.y - cameraPos.y + 0.05;
        double z = pos.z - cameraPos.z;

        int segments = 16;
        for (int i = 0; i < segments; i++) {
            double angle1 = Math.toRadians(i * 360.0 / segments);
            double angle2 = Math.toRadians((i + 1) * 360.0 / segments);
            double x1 = x + Math.cos(angle1) * radius;
            double z1 = z + Math.sin(angle1) * radius;
            double x2 = x + Math.cos(angle2) * radius;
            double z2 = z + Math.sin(angle2) * radius;
            buffer.vertex(matrix, (float) x1, (float) y, (float) z1).color(170, 0, 255, alpha);
            buffer.vertex(matrix, (float) x2, (float) y, (float) z2).color(170, 0, 255, alpha);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
