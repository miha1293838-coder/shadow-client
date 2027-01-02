package com.shadow;

import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;

public class CustomSky extends Module {
    public float r1 = 0.05f, g1 = 0.07f, b1 = 0.12f;
    public float r2 = 0.55f, g2 = 0.62f, b2 = 0.78f;

    public CustomSky() { super("CustomSky", false); }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null) return;
        // Подкраска неба/тумана (без шейдера)
    }
}
