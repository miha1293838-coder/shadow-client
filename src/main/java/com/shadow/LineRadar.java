package com.shadow;

import net.minecraft.client.util.math.MatrixStack;

public class LineRadar extends Module {
    public LineRadar() { super("LineRadar"); }

    // Временно отключено из-за изменений в рендере 1.21.4
    public void render(MatrixStack matrices, Object camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;
        // Тут будет новый код для линий, когда разберемся с API
    }
}
