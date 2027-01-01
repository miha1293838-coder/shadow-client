package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class HandOutline extends Module {
    public HandOutline() { super("HandOutline", false); }

    public static void onAttack() { }

    public void renderHud(DrawContext ctx, MinecraftClient mc) {
        // 2D-обводка отключена — используется 3D-шейдер руки (HandShader + HeldItemRendererMixin)
    }
}
