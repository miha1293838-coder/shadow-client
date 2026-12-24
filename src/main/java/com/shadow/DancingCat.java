package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class DancingCat extends Module {
    private Vec3d catPos = null;
    private long spawnTime = 0;
    private float anim = 0f;
    private float lastYaw = 0f;

    // 16x16 пиксель-арт кота (0 — прозрачный, 1 — белый, 2 — оранжевый, 3 — чёрный, 4 — розовый)
    private static final int[][] CAT_PIXELS = {
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,2,0,0,0,0,0,0,0,0,0,2,0,0},
            {0,0,2,2,2,0,0,0,0,0,0,2,2,2,0,0},
            {0,0,2,2,2,2,2,2,2,2,2,2,2,2,0,0},
            {0,2,2,2,2,2,2,2,2,2,2,2,2,2,2,0},
            {0,2,2,3,2,2,2,2,2,2,2,3,2,2,2,0},
            {0,2,2,2,2,2,2,2,2,2,2,2,2,2,2,0},
            {0,2,2,2,2,2,2,4,2,2,2,2,2,2,2,0},
            {0,2,2,2,2,2,2,2,2,2,2,2,2,2,2,0},
            {0,0,2,2,2,2,2,2,2,2,2,2,2,2,0,0},
            {0,0,0,2,2,2,2,2,2,2,2,2,2,0,0,0},
            {0,0,0,0,1,1,1,1,1,1,1,1,0,0,0,0},
            {0,0,0,0,1,1,1,1,1,1,1,1,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}
    };

    private static final int[] PALETTE = {
            0x00000000, // прозрачный
            0xFFFFFFFF, // белый
            0xFFCC7722, // оранжевый
            0xFF000000, // чёрный
            0xFFFF9999  // розовый
    };

    public DancingCat() {
        super("DancingCat", false);
    }

    @Override
    public void onDisable() {
        catPos = null;
    }

    private void spawnCat() {
        if (mc.player == null) return;
        Vec3d p = mc.player.getPos();
        float yaw = mc.player.getYaw();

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

        if (catPos == null) {
            spawnCat();
            return;
        }

        float currentYaw = mc.player.getYaw();
        if (now - spawnTime > 5000 && Math.abs(currentYaw - lastYaw) > 10f) {
            spawnCat();
        }

        if (mc.player.getPos().squaredDistanceTo(catPos) > 48 * 48) {
            spawnCat();
        }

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
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        float pixelSize = 0.125f; // 16 пикселей = 2 блока
        float totalSize = pixelSize * 16;

        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sway));
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buffer = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        for (int row = 0; row < 16; row++) {
            for (int col = 0; col < 16; col++) {
                int colorIndex = CAT_PIXELS[row][col];
                if (colorIndex == 0) continue;

                int argb = PALETTE[colorIndex];
                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                float px1 = -totalSize / 2f + col * pixelSize;
                float px2 = px1 + pixelSize;
                float py1 = totalSize - row * pixelSize;
                float py2 = py1 - pixelSize;

                buffer.vertex(matrix, px1, py2, 0).color(r, g, b, a);
                buffer.vertex(matrix, px2, py2, 0).color(r, g, b, a);
                buffer.vertex(matrix, px2, py1, 0).color(r, g, b, a);
                buffer.vertex(matrix, px1, py1, 0).color(r, g, b, a);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.endNullable());

        matrices.pop();

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
