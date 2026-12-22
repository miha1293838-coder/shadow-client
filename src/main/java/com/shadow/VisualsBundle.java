package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class VisualsBundle extends Module {
    public VisualsBundle() {
        super("VisualsBundle", false);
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

        // 1. PulseESP (кубы вокруг всех игроков)
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                Box box = entity.getBoundingBox();
                double minX = box.minX - cameraPos.x - 0.05;
                double minY = box.minY - cameraPos.y - 0.05;
                double minZ = box.minZ - cameraPos.z - 0.05;
                double maxX = box.maxX - cameraPos.x + 0.05;
                double maxY = box.maxY - cameraPos.y + 0.05;
                double maxZ = box.maxZ - cameraPos.z + 0.05;

                // Нижняя грань
                buffer.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(170, 0, 255, alpha);

                // Верхняя грань
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(170, 0, 255, alpha);

                // Вертикальные рёбра
                buffer.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(170, 0, 255, alpha);
            }
        }

        // 2. PulseTracers (линии от игрока к игрокам)
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                Vec3d targetPos = entity.getPos();
                double x1 = playerPos.x - cameraPos.x;
                double y1 = playerPos.y + mc.player.getEyeHeight(mc.player.getPose()) - cameraPos.y;
                double z1 = playerPos.z - cameraPos.z;
                double x2 = targetPos.x - cameraPos.x;
                double y2 = targetPos.y + entity.getHeight() / 2 - cameraPos.y;
                double z2 = targetPos.z - cameraPos.z;
                buffer.vertex(matrix, (float) x1, (float) y1, (float) z1).color(170, 0, 255, alpha);
                buffer.vertex(matrix, (float) x2, (float) y2, (float) z2).color(170, 0, 255, alpha);
            }
        }

        // 3. PulseHalo (круг под тобой)
        double haloRadius = 0.6 + pulse * 0.2;
        double hx = playerPos.x - cameraPos.x;
        double hy = playerPos.y - cameraPos.y + 0.05;
        double hz = playerPos.z - cameraPos.z;
        for (int i = 0; i < 16; i++) {
            double angle1 = Math.toRadians(i * 360.0 / 16);
            double angle2 = Math.toRadians((i + 1) * 360.0 / 16);
            double x1 = hx + Math.cos(angle1) * haloRadius;
            double z1 = hz + Math.sin(angle1) * haloRadius;
            double x2 = hx + Math.cos(angle2) * haloRadius;
            double z2 = hz + Math.sin(angle2) * haloRadius;
            buffer.vertex(matrix, (float) x1, (float) hy, (float) z1).color(170, 0, 255, alpha);
            buffer.vertex(matrix, (float) x2, (float) hy, (float) z2).color(170, 0, 255, alpha);
        }

        // 4. ChinaHat (шапка над игроками)
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                Vec3d pos = entity.getPos();
                double x = pos.x - cameraPos.x;
                double y = pos.y + entity.getHeight() + 0.3 - cameraPos.y;
                double z = pos.z - cameraPos.z;
                double radius = 0.4 + pulse * 0.1;
                for (int i = 0; i < 12; i++) {
                    double angle1 = Math.toRadians(i * 360.0 / 12);
                    double angle2 = Math.toRadians((i + 1) * 360.0 / 12);
                    double x1 = x + Math.cos(angle1) * radius;
                    double z1 = z + Math.sin(angle1) * radius;
                    double x2 = x + Math.cos(angle2) * radius;
                    double z2 = z + Math.sin(angle2) * radius;
                    buffer.vertex(matrix, (float) x1, (float) y, (float) z1).color(170, 0, 255, alpha);
                    buffer.vertex(matrix, (float) x2, (float) y, (float) z2).color(170, 0, 255, alpha);
                }
            }
        }

        // 5. JumpCircles (круги при прыжке)
        if (!mc.player.isOnGround()) {
            double jx = playerPos.x - cameraPos.x;
            double jy = playerPos.y - cameraPos.y;
            double jz = playerPos.z - cameraPos.z;
            double radius = 0.6;
            for (int i = 0; i < 16; i++) {
                double angle1 = Math.toRadians(i * 360.0 / 16);
                double angle2 = Math.toRadians((i + 1) * 360.0 / 16);
                double x1 = jx + Math.cos(angle1) * radius;
                double z1 = jz + Math.sin(angle1) * radius;
                double x2 = jx + Math.cos(angle2) * radius;
                double z2 = jz + Math.sin(angle2) * radius;
                buffer.vertex(matrix, (float) x1, (float) jy, (float) z1).color(170, 0, 255, 150);
                buffer.vertex(matrix, (float) x2, (float) jy, (float) z2).color(170, 0, 255, 150);
            }
        }

        // 6. DamageIndicator (красные кресты над ранеными)
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity living && entity != mc.player && living.isAlive() && living.hurtTime > 0) {
                Vec3d pos = living.getPos();
                double x = pos.x - cameraPos.x;
                double y = pos.y + living.getHeight() + 0.5 - cameraPos.y;
                double z = pos.z - cameraPos.z;
                buffer.vertex(matrix, (float) (x - 0.1), (float) y, (float) z).color(255, 0, 0, 200);
                buffer.vertex(matrix, (float) (x + 0.1), (float) y, (float) z).color(255, 0, 0, 200);
                buffer.vertex(matrix, (float) x, (float) y, (float) (z - 0.1)).color(255, 0, 0, 200);
                buffer.vertex(matrix, (float) x, (float) y, (float) (z + 0.1)).color(255, 0, 0, 200);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
