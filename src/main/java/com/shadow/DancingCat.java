package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class DancingCat extends Module {
    private static final Identifier CAT_TEXTURE =
            Identifier.of("shadowclient", "textures/cat.png");

    private Vec3d catPos = null;
    private long spawnTime = 0;
    private float anim = 0f;
    private float lastYaw = 0f;
    private int respawnTimer = 0;

    public DancingCat() {
        super("DancingCat", false);
    }

    @Override
    public void onDisable() {
        catPos = null;
        respawnTimer = 0;
    }

    private void spawnCat() {
        if (mc.player == null) return;
        Vec3d p = mc.player.getPos();
        float yaw = mc.player.getYaw();

        // Сбоку (вправо) на 2 чанка (~32 блока)
        double angle = Math.toRadians(yaw + 90);
        double dist = 32.0;
        double x = p.x + Math.cos(angle) * dist;
        double z = p.z + Math.sin(angle) * dist;

        catPos = new Vec3d(x, p.y, z);
        spawnTime = System.currentTimeMillis();
        lastYaw = yaw;
    }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        long now = System.currentTimeMillis();

        // Первый спавн
        if (catPos == null) {
            spawnCat();
            return;
        }

        // Если прошло 5 секунд и игрок изменил взгляд — респавн
        float currentYaw = mc.player.getYaw();
        if (now - spawnTime > 5000 && Math.abs(currentYaw - lastYaw) > 10f) {
            spawnCat();
        }

        // Если кот далеко (> 48 блоков) — респавн
        if (mc.player.getPos().squaredDistanceTo(catPos) > 48 * 48) {
            spawnCat();
        }

        // Анимация танца
        anim += tickDelta * 0.15f;
        float bounce = (float) (Math.sin(anim * 2.0) * 0.15);
        float sway = (float) (Math.sin(anim) * 10.0);

        Vec3d camPos = camera.getPos();
        double x = catPos.x - camPos.x;
        double y = catPos.y - camPos.y + 0.02 + bounce;
        double z = catPos.z - camPos.z;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem.setShaderTexture(0, CAT_TEXTURE);

        float size = 2.0f;
        float half = size / 2f;

        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sway));
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buffer = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        buffer.vertex(matrix, -half, 0, 0).texture(0, 1).color(255, 255, 255, 220);
        buffer.vertex(matrix, half, 0, 0).texture(1, 1).color(255, 255, 255, 220);
        buffer.vertex(matrix, half, size, 0).texture(1, 0).color(255, 255, 255, 220);
        buffer.vertex(matrix, -half, size, 0).texture(0, 0).color(255, 255, 255, 220);
        BufferRenderer.drawWithGlobalProgram(buffer.endNullable());

        matrices.pop();

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
