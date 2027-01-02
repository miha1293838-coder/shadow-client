package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class HudPanel {
    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.options.hudHidden) return;

        int fps = mc.getCurrentFps();
        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        int x = mc.player.getBlockX();
        int y = mc.player.getBlockY();
        int z = mc.player.getBlockZ();

        String line1 = mc.player.getName().getString() + "  " + fps + " FPS  " + ping + " MS";
        String line2 = "x" + x + " y" + y + " z" + z + "  " + (mc.isInSingleplayer() ? "Singleplayer" : "Multiplayer");

        int w = Math.max(mc.textRenderer.getWidth(line1), mc.textRenderer.getWidth(line2)) + 16;
        int sw = mc.getWindow().getScaledWidth();
        int px = (sw - w) / 2;
        int py = 6;

        ctx.fill(px, py, px + w, py + 28, 0xCC0A0D14);
        ctx.drawBorder(px, py, w, 28, 0xFF3A3F55);
        ctx.drawTextWithShadow(mc.textRenderer, line1, px + 8, py + 4, 0xFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, line2, px + 8, py + 15, 0xAAAAAA);
    }
}
