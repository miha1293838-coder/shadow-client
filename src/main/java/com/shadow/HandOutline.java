package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.awt.Color;

public class HandOutline extends Module {
    private static long lastAttackTime = 0L;

    public HandOutline() { super("HandOutline", true); }

    public static void onAttack() { lastAttackTime = System.currentTimeMillis(); }

    private int getColor() {
        long now = System.currentTimeMillis();
        int mode = HandShader.mode;
        if (mode == 0) { // fire
            float f = 0.5f + 0.5f * (float) Math.sin(now / 160.0);
            return Color.HSBtoRGB(0.03f + f * 0.08f, 1f, 1f);
        } else if (mode == 1) { // water
            float f = 0.5f + 0.5f * (float) Math.sin(now / 280.0);
            return Color.HSBtoRGB(0.52f + f * 0.08f, 1f, 1f);
        } else if (mode == 2) { // rainbow
            return Color.HSBtoRGB((now % 3000L) / 3000f, 1f, 1f);
        } else if (mode == 3) { // pulse
            float p = 0.5f + 0.5f * (float) Math.sin(now / 180.0);
            return Color.HSBtoRGB(0.6f, 0.5f + p * 0.4f, 1f);
        }
        return Color.HSBtoRGB(MainClient.hue, 1f, 1f);
    }

    public void renderHud(DrawContext ctx, MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        if (!HandShader.isActive()) return;

        float inten = Math.max(0.2f, Math.min(1.5f, HandShader.intensity));
        int col = getColor();
        int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, b = col & 0xFF;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();

        // адаптивный размер под разрешение
        float ui = Math.min(sw / 480f, sh / 270f);
        int w = (int) (150 * ui), h = (int) (170 * ui);
        int x = sw - w - (int) (8 * ui);
        int y = sh - h - (int) (8 * ui);

        long now = System.currentTimeMillis();
        float sinceAttack = (now - lastAttackTime) / 1000f;
        float flash = sinceAttack < 0.25f ? (1f - sinceAttack / 0.25f) : 0f;

        int alpha = Math.max(0, Math.min(255, (int) ((170 + flash * 85) * inten)));
        int t = (int) Math.max(2, (2.5f + flash * 3f) * inten * ui);

        // свечение (2 слоя вместо 6 — оптимизация)
        int a1 = alpha / 3;
        if (a1 > 4) {
            int c1 = (a1 << 24) | (r << 16) | (g << 8) | b;
            int ii = (int) (6 * inten * ui);
            ctx.fill(x - ii, y - ii, x + w + ii, y + t + ii, c1);
            ctx.fill(x - ii, y + h - t - ii, x + w + ii, y + h + ii, c1);
            ctx.fill(x - ii, y - ii, x + t + ii, y + h + ii, c1);
            ctx.fill(x + w - t - ii, y - ii, x + w + ii, y + h + ii, c1);
        }

        // основная рамка
        int main = (alpha << 24) | (r << 16) | (g << 8) | b;
        ctx.fill(x, y, x + w, y + t, main);
        ctx.fill(x, y + h - t, x + w, y + h, main);
        ctx.fill(x, y, x + t, y + h, main);
        ctx.fill(x + w - t, y, x + w, y + h, main);
    }
}
