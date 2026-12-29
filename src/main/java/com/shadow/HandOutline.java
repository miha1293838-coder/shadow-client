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
        float inten = Math.max(0.2f, Math.min(1.5f, HandShader.intensity));
        int mode = HandShader.mode;

        if (mode == 0) { // fire
            float f = 0.5f + 0.5f * (float) Math.sin(now / 160.0);
            float hue = 0.03f + f * 0.08f;
            return Color.HSBtoRGB(hue, Math.min(1f, 0.8f + inten * 0.2f), 1f);
        } else if (mode == 1) { // water
            float f = 0.5f + 0.5f * (float) Math.sin(now / 280.0);
            float hue = 0.52f + f * 0.08f;
            return Color.HSBtoRGB(hue, Math.min(1f, 0.7f + inten * 0.2f), 1f);
        } else if (mode == 2) { // lava
            float f = 0.5f + 0.5f * (float) Math.sin(now / 120.0);
            float hue = 0.02f + f * 0.06f;
            return Color.HSBtoRGB(hue, 1f, 0.85f + inten * 0.15f);
        } else if (mode == 3) { // galaxy
            float t = (now % 4000L) / 4000f;
            float hue = (0.72f + t * 0.25f) % 1f;
            return Color.HSBtoRGB(hue, 0.85f, Math.min(1f, 0.6f + inten * 0.3f));
        } else if (mode == 4) { // rainbow
            return Color.HSBtoRGB((now % 3000L) / 3000f, 1f, 1f);
        } else if (mode == 5) { // pulse
            float p = 0.5f + 0.5f * (float) Math.sin(now / 180.0);
            return Color.HSBtoRGB(0.6f, 0.5f + p * 0.4f, Math.min(1f, 0.7f + inten * 0.3f));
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

        int w = 150, h = 170;
        int x = sw - w - 8;
        int y = sh - h - 8;

        long now = System.currentTimeMillis();
        float sinceAttack = (now - lastAttackTime) / 1000f;
        float flash = sinceAttack < 0.25f ? (1f - sinceAttack / 0.25f) : 0f;

        int alpha = (int) ((170 + flash * 85) * inten);
        alpha = Math.max(0, Math.min(255, alpha));
        int t = (int) Math.max(2, (2.5f + flash * 3f) * inten);

        // 1) внешнее свечение (несколько слоёв)
        for (int i = 6; i >= 1; i--) {
            int a = alpha / (i + 1);
            if (a < 4) continue;
            int c = (a << 24) | (r << 16) | (g << 8) | b;
            int ii = (int) (i * 2 * inten);
            ctx.fill(x - ii, y - ii, x + w + ii, y + ii + t, c);
            ctx.fill(x - ii, y + h - t - ii, x + w + ii, y + h + ii, c);
            ctx.fill(x - ii, y - ii, x + ii + t, y + h + ii, c);
            ctx.fill(x + w - t - ii, y - ii, x + w + ii, y + h + ii, c);
        }

        // 2) основная рамка
        int mainCol = (alpha << 24) | (r << 16) | (g << 8) | b;
        ctx.fill(x, y, x + w, y + t, mainCol);
        ctx.fill(x, y + h - t, x + w, y + h, mainCol);
        ctx.fill(x, y, x + t, y + h, mainCol);
        ctx.fill(x + w - t, y, x + w, y + h, mainCol);

        // 3) внутренний блик (для "стеклянности")
        int br = Math.min(255, r + 90), bg = Math.min(255, g + 90), bb = Math.min(255, b + 90);
        int hi = ((alpha / 3) << 24) | (br << 16) | (bg << 8) | bb;
        ctx.fill(x + t, y + t, x + w - t, y + t + 2, hi);
    }
}
