 package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class LineRadar extends Module {
    public LineRadar() {
        super("LineRadar", false); // не опасный
    }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        // Включаем прозрачность и отключаем тест глубины (сквозь стены)
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        Vec3d cameraPos = camera.getPos();
        Vec3d playerPos = mc.player.getPos();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                Vec3d targetPos = entity.getPos();
                
                double x1 = playerPos.x - cameraPos.x;
                double y1 = playerPos.y + mc.player.getHeight() / 2 - cameraPos.y;
                double z1 = playerPos.z - cameraPos.z;

                double x2 = targetPos.x - cameraPos.x;
                double y2 = targetPos.y + entity.getHeight() / 2 - cameraPos.y;
                double z2 = targetPos.z - cameraPos.z;

                buffer.vertex(matrix, (float) x1, (float) y1, (float) z1).color(255, 0, 0, 150);
                buffer.vertex(matrix, (float) x2, (float) y2, (float) z2).color(255, 0, 0, 150);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
