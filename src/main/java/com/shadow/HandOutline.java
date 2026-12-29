package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class HandOutline extends Module {
    public static boolean enabled = true;
    public static float thickness = 2.0f;
    public static float glowIntensity = 0.9f;
    public static int rainbowSpeed = 1;

    private static long lastAttackTime = 0L;
    private static final int MASK_SIZE = 16;

    public HandOutline() { super("HandOutline", false); }

    public static void onAttack() {
        lastAttackTime = System.currentTimeMillis();
    }

    private int getColor(float offset) {
        float hue = ((System.currentTimeMillis() % 4000L) / 4000f * rainbowSpeed + offset) % 1.0f;
        if (hue < 0) hue += 1.0f;
        return java.awt.Color.HSBtoRGB(hue, 1f, 1f);
    }

    public void renderHud(DrawContext ctx, MinecraftClient mc) {
        if (!enabled || mc.player == null || mc.options.hudHidden) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;

        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty()) return;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();

        int scale = 6;
        int w = MASK_SIZE * scale;
        int h = MASK_SIZE * scale;
        int x = sw - w - 24;
        int y = sh - h - 24;

        long now = System.currentTimeMillis();
        float sinceAttack = (now - lastAttackTime) / 1000f;
        float flash = sinceAttack < 0.25f ? (1f - sinceAttack / 0.25f) : 0f;

        int base = getColor(0.5f);
        int r = (base >> 16) & 0xFF, g = (base >> 8) & 0xFF, b = base & 0xFF;

        int alpha = (int)((150 + flash * 105) * glowIntensity);
        alpha = Math.max(0, Math.min(255, alpha));

        boolean[][] mask = buildMask(stack);
        int t = (int)Math.max(1, thickness + flash * 2.0f);

        for (int py = 0; py < MASK_SIZE; py++) {
            for (int px = 0; px < MASK_SIZE; px++) {
                if (!mask[py][px]) continue;
                boolean edge =
                        px == 0 || py == 0 || px == MASK_SIZE - 1 || py == MASK_SIZE - 1 ||
                        !mask[py][px - 1] || !mask[py][px + 1] ||
                        !mask[py - 1][px] || !mask[py + 1][px];
                if (!edge) continue;

                int rx = x + px * scale;
                int ry = y + py * scale;

                int col = (alpha << 24) | (r << 16) | (g << 8) | b;
                ctx.fill(rx - t, ry - t, rx + scale + t, ry + scale + t, col);

                if (flash > 0.01f) {
                    int fr = Math.min(255, r + 120), fg = Math.min(255, g + 120), fb = Math.min(255, b + 120);
                    int fcol = ((int)(flash * 190) << 24) | (fr << 16) | (fg << 8) | fb;
                    ctx.fill(rx - t - 1, ry - t - 1, rx + scale + t + 1, ry + scale + t + 1, fcol);
                }
            }
        }
    }

    private boolean[][] buildMask(ItemStack stack) {
        boolean[][] mask = new boolean[MASK_SIZE][MASK_SIZE];
        String name = stack.getItem().toString().toLowerCase();

        if (name.contains("sword") || name.contains("axe") || name.contains("spear") || name.contains("trident")) {
            // меч: диагональ
            for (int y = 0; y < MASK_SIZE; y++) {
                for (int x = 0; x < MASK_SIZE; x++) {
                    mask[y][x] = Math.abs(x - y) <= 1 || (x > 10 && y < 5);
                }
            }
        } else if (name.contains("apple") || name.contains("pear") || name.contains("melon") || name.contains("berry")) {
            // круг
            for (int y = 0; y < MASK_SIZE; y++) {
                for (int x = 0; x < MASK_SIZE; x++) {
                    int dx = x - 8, dy = y - 8;
                    mask[y][x] = dx * dx + dy * dy <= 30;
                }
            }
        } else {
            // дефолт — ромб
            for (int y = 0; y < MASK_SIZE; y++) {
                for (int x = 0; x < MASK_SIZE; x++) {
                    int dx = Math.abs(x - 8), dy = Math.abs(y - 8);
                    mask[y][x] = dx + dy <= 8;
                }
            }
        }
        return mask;
    }
}
