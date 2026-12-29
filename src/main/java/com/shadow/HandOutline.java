package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class HandOutline extends Module {
    public float thickness = 2.5f;
    public float glowIntensity = 0.9f;

    private static long lastAttackTime = 0L;

    public HandOutline() { super("HandOutline", true); }

    public static void onAttack() {
        lastAttackTime = System.currentTimeMillis();
    }

    private int getColor() {
        long now = System.currentTimeMillis();
        int mode = HandShader.mode;
        if (mode == 0) { // fire
            float f = 0.5f + 0.5f * (float) Math.sin(now / 180.0);
            return java.awt.Color.HSBtoRGB(0.05f + f * 0.05f, 1f, 1f);
        } else if (mode == 1) { // water
            float f = 0.5f + 0.5f * (float) Math.sin(now / 300.0);
            return java.awt.Color.HSBtoRGB(0.55f + f * 0.08f, 1f, 1f);
        } else if (mode == 2) { // rainbow
            return java.awt.Color.HSBtoRGB((now % 3000L) / 3000f, 1f, 1f);
        } else if (mode == 3) { // pulse
            float p = 0.5f + 0.5f * (float) Math.sin(now / 200.0);
            return java.awt.Color.HSBtoRGB(0.6f, 0.5f + p * 0.5f, 1f);
        }
        return java.awt.Color.HSBtoRGB(MainClient.hue, 1f, 1f);
    }

    public void renderHud(DrawContext ctx, MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        if (HandShader.mode == 4) return; // off

        int col = getColor();
        int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, b = col & 0xFF;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();

        int w = 150, h = 170;
        int x = sw - w - 8;
        int y = sh - h - 8;

        long now = System.currentTimeMillis();
        float sinceAttack = (now - lastAttackTime) / 1000f;
        float flash = sinceAttack < 0.25f ? (1f - sinceAttack / 0.25f) : 0f;

        int alpha = (int) ((180 + flash * 75) * glowIntensity);
        alpha = Math.max(0, Math.min(255, alpha));

        int t = (int) Math.max(2, thickness + flash * 3);

        // внешнее свечение
        for (int i = 5; i >= 1; i--) {
            int a = alpha / (i + 1);
            if (a < 5) continue;
            int c = (a << 24) | (r << 16) | (g << 8) | b;
            int ii = i * 2;
            ctx.fill(x - ii, y - ii, x + w + ii, y + ii + t, c);
            ctx.fill(x - ii, y + h - t - ii, x + w + ii, y + h + ii, c);
            ctx.fill(x - ii, y - ii, x + ii + t, y + h + ii, c);
            ctx.fill(x + w - t - ii, y - ii, x + w + ii, y + h + ii, c);
        }

        // основная рамка
        int mainCol = (alpha << 24) | (r << 16) | (g << 8) | b;
        ctx.fill(x, y, x + w, y + t, mainCol);
        ctx.fill(x, y + h - t, x + w, y + h, mainCol);
        ctx.fill(x, y, x + t, y + h, mainCol);
        ctx.fill(x + w - t, y, x + w, y + h, mainCol);
    }
}
