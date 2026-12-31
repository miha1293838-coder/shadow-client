package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import java.awt.Color;

public class HandOutline extends Module {
    private static long lastAttackTime = 0L;
    private static final int MASK = 16;

    private long lastColorTime = 0;
    private int cachedColor = 0xFFFFFFFF;

    public HandOutline() { super("HandOutline", false); }

    public static void onAttack() { lastAttackTime = System.currentTimeMillis(); }

    private int getColor() {
        long now = System.currentTimeMillis();
        if (now - lastColorTime < 50) return cachedColor;
        lastColorTime = now;

        int mode = HandShader.mode;
        if (mode == 0) {
            float f = 0.5f + 0.5f * (float) Math.sin(now / 160.0);
            cachedColor = Color.HSBtoRGB(0.03f + f * 0.08f, 1f, 1f);
        } else if (mode == 1) {
            float f = 0.5f + 0.5f * (float) Math.sin(now / 280.0);
            cachedColor = Color.HSBtoRGB(0.52f + f * 0.08f, 1f, 1f);
        } else if (mode == 2) {
            cachedColor = Color.HSBtoRGB((now % 3000L) / 3000f, 1f, 1f);
        } else if (mode == 3) {
            float p = 0.5f + 0.5f * (float) Math.sin(now / 180.0);
            cachedColor = Color.HSBtoRGB(0.6f, 0.5f + p * 0.4f, 1f);
        } else {
            cachedColor = Color.HSBtoRGB(MainClient.hue, 1f, 1f);
        }
        return cachedColor;
    }

    public void renderHud(DrawContext ctx, MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        if (!HandShader.isActive()) return;

        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty()) return;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();

        float ui = Math.min(sw / 480f, sh / 270f);
        int scale = Math.max(3, (int) (6 * ui));
        int w = MASK * scale;
        int h = MASK * scale;
        int x = sw - w - (int) (24 * ui);
        int y = sh - h - (int) (24 * ui);

        float inten = Math.max(0.2f, Math.min(1.5f, HandShader.intensity));
        int col = getColor();
        int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, b = col & 0xFF;

        long now = System.currentTimeMillis();
        float sinceAttack = (now - lastAttackTime) / 1000f;
        float flash = sinceAttack < 0.25f ? (1f - sinceAttack / 0.25f) : 0f;

        int alpha = Math.max(0, Math.min(255, (int) ((180 + flash * 75) * inten)));
        int t = Math.max(1, (int) ((1.5f + flash * 2f) * ui));

        boolean[][] mask = buildMask(stack);

        // контур по границе маски
        for (int py = 0; py < MASK; py++) {
            for (int px = 0; px < MASK; px++) {
                if (!mask[py][px]) continue;
                boolean edge =
                        px == 0 || py == 0 || px == MASK - 1 || py == MASK - 1 ||
                        !mask[py][px - 1] || !mask[py][px + 1] ||
                        !mask[py - 1][px] || !mask[py + 1][px];
                if (!edge) continue;

                int rx = x + px * scale;
                int ry = y + py * scale;

                // свечение при ударе
                if (flash > 0.01f) {
                    int fr = Math.min(255, r + 120), fg = Math.min(255, g + 120), fb = Math.min(255, b + 120);
                    int fcol = ((int) (flash * 170) << 24) | (fr << 16) | (fg << 8) | fb;
                    ctx.fill(rx - t - 1, ry - t - 1, rx + scale + t + 1, ry + scale + t + 1, fcol);
                }

                int colMain = (alpha << 24) | (r << 16) | (g << 8) | b;
                ctx.fill(rx - t, ry - t, rx + scale + t, ry + scale + t, colMain);
            }
        }
    }

    private boolean[][] buildMask(ItemStack stack) {
        boolean[][] mask = new boolean[MASK][MASK];
        String name = stack.getItem().toString().toLowerCase();

        if (name.contains("sword") || name.contains("axe") || name.contains("trident") || name.contains("mace") || name.contains("spear")) {
            // меч/топор — диагональ с рукоятью
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    boolean blade = Math.abs(x - y) <= 1 && x < 12 && y < 12;
                    boolean guard = (x >= 10 && x <= 14 && y >= 2 && y <= 6);
                    boolean handle = (x >= 12 && y >= 12) || (y >= 12 && x >= 10 && x <= 13);
                    mask[y][x] = blade || guard || handle;
                }
            }
        } else if (name.contains("apple") || name.contains("pear") || name.contains("melon") || name.contains("berry") || name.contains("chorus")) {
            // округлый предмет
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    int dx = x - 8, dy = y - 8;
                    mask[y][x] = dx * dx + dy * dy <= 30;
                }
            }
        } else if (name.contains("bow") || name.contains("crossbow")) {
            // лук — дуга
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    int dx = x - 4, dy = y - 8;
                    int dist = (int) Math.sqrt(dx * dx + dy * dy);
                    mask[y][x] = dist >= 5 && dist <= 7 && x >= 3;
                }
            }
        } else if (name.contains("block") || name.contains("planks") || name.contains("stone") || name.contains("dirt") || name.contains("cobble")) {
            // блок — квадрат
            for (int y = 2; y < MASK - 2; y++) {
                for (int x = 2; x < MASK - 2; x++) {
                    mask[y][x] = true;
                }
            }
        } else {
            // дефолт — ромб
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    int dx = Math.abs(x - 8), dy = Math.abs(y - 8);
                    mask[y][x] = dx + dy <= 8;
                }
            }
        }
        return mask;
    }
}package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import java.awt.Color;

public class HandOutline extends Module {
    private static long lastAttackTime = 0L;
    private static final int MASK = 16;

    private long lastColorTime = 0;
    private int cachedColor = 0xFFFFFFFF;

    public HandOutline() { super("HandOutline", false); }

    public static void onAttack() { lastAttackTime = System.currentTimeMillis(); }

    private int getColor() {
        long now = System.currentTimeMillis();
        if (now - lastColorTime < 50) return cachedColor;
        lastColorTime = now;

        int mode = HandShader.mode;
        if (mode == 0) {
            float f = 0.5f + 0.5f * (float) Math.sin(now / 160.0);
            cachedColor = Color.HSBtoRGB(0.03f + f * 0.08f, 1f, 1f);
        } else if (mode == 1) {
            float f = 0.5f + 0.5f * (float) Math.sin(now / 280.0);
            cachedColor = Color.HSBtoRGB(0.52f + f * 0.08f, 1f, 1f);
        } else if (mode == 2) {
            cachedColor = Color.HSBtoRGB((now % 3000L) / 3000f, 1f, 1f);
        } else if (mode == 3) {
            float p = 0.5f + 0.5f * (float) Math.sin(now / 180.0);
            cachedColor = Color.HSBtoRGB(0.6f, 0.5f + p * 0.4f, 1f);
        } else {
            cachedColor = Color.HSBtoRGB(MainClient.hue, 1f, 1f);
        }
        return cachedColor;
    }

    public void renderHud(DrawContext ctx, MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        if (!HandShader.isActive()) return;

        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty()) return;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();

        float ui = Math.min(sw / 480f, sh / 270f);
        int scale = Math.max(3, (int) (6 * ui));
        int w = MASK * scale;
        int h = MASK * scale;
        int x = sw - w - (int) (24 * ui);
        int y = sh - h - (int) (24 * ui);

        float inten = Math.max(0.2f, Math.min(1.5f, HandShader.intensity));
        int col = getColor();
        int r = (col >> 16) & 0xFF, g = (col >> 8) & 0xFF, b = col & 0xFF;

        long now = System.currentTimeMillis();
        float sinceAttack = (now - lastAttackTime) / 1000f;
        float flash = sinceAttack < 0.25f ? (1f - sinceAttack / 0.25f) : 0f;

        int alpha = Math.max(0, Math.min(255, (int) ((180 + flash * 75) * inten)));
        int t = Math.max(1, (int) ((1.5f + flash * 2f) * ui));

        boolean[][] mask = buildMask(stack);

        // контур по границе маски
        for (int py = 0; py < MASK; py++) {
            for (int px = 0; px < MASK; px++) {
                if (!mask[py][px]) continue;
                boolean edge =
                        px == 0 || py == 0 || px == MASK - 1 || py == MASK - 1 ||
                        !mask[py][px - 1] || !mask[py][px + 1] ||
                        !mask[py - 1][px] || !mask[py + 1][px];
                if (!edge) continue;

                int rx = x + px * scale;
                int ry = y + py * scale;

                // свечение при ударе
                if (flash > 0.01f) {
                    int fr = Math.min(255, r + 120), fg = Math.min(255, g + 120), fb = Math.min(255, b + 120);
                    int fcol = ((int) (flash * 170) << 24) | (fr << 16) | (fg << 8) | fb;
                    ctx.fill(rx - t - 1, ry - t - 1, rx + scale + t + 1, ry + scale + t + 1, fcol);
                }

                int colMain = (alpha << 24) | (r << 16) | (g << 8) | b;
                ctx.fill(rx - t, ry - t, rx + scale + t, ry + scale + t, colMain);
            }
        }
    }

    private boolean[][] buildMask(ItemStack stack) {
        boolean[][] mask = new boolean[MASK][MASK];
        String name = stack.getItem().toString().toLowerCase();

        if (name.contains("sword") || name.contains("axe") || name.contains("trident") || name.contains("mace") || name.contains("spear")) {
            // меч/топор — диагональ с рукоятью
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    boolean blade = Math.abs(x - y) <= 1 && x < 12 && y < 12;
                    boolean guard = (x >= 10 && x <= 14 && y >= 2 && y <= 6);
                    boolean handle = (x >= 12 && y >= 12) || (y >= 12 && x >= 10 && x <= 13);
                    mask[y][x] = blade || guard || handle;
                }
            }
        } else if (name.contains("apple") || name.contains("pear") || name.contains("melon") || name.contains("berry") || name.contains("chorus")) {
            // округлый предмет
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    int dx = x - 8, dy = y - 8;
                    mask[y][x] = dx * dx + dy * dy <= 30;
                }
            }
        } else if (name.contains("bow") || name.contains("crossbow")) {
            // лук — дуга
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    int dx = x - 4, dy = y - 8;
                    int dist = (int) Math.sqrt(dx * dx + dy * dy);
                    mask[y][x] = dist >= 5 && dist <= 7 && x >= 3;
                }
            }
        } else if (name.contains("block") || name.contains("planks") || name.contains("stone") || name.contains("dirt") || name.contains("cobble")) {
            // блок — квадрат
            for (int y = 2; y < MASK - 2; y++) {
                for (int x = 2; x < MASK - 2; x++) {
                    mask[y][x] = true;
                }
            }
        } else {
            // дефолт — ромб
            for (int y = 0; y < MASK; y++) {
                for (int x = 0; x < MASK; x++) {
                    int dx = Math.abs(x - 8), dy = Math.abs(y - 8);
                    mask[y][x] = dx + dy <= 8;
                }
            }
        }
        return mask;
    }
}
