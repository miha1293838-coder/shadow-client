package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public class TargetHUD {
    public static void render(DrawContext context, MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        if (mc.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity target = hitResult.getEntity();
            if (target instanceof LivingEntity livingEntity) {
                String name = target.getName().getString();
                float health = livingEntity.getHealth();
                float maxHealth = livingEntity.getMaxHealth();
                
                int screenWidth = mc.getWindow().getScaledWidth();
                int screenHeight = mc.getWindow().getScaledHeight();
                int x = screenWidth / 2 - 50;
                int y = screenHeight / 2 + 30;

                context.fill(x - 2, y - 2, x + 102, y + 24, 0x90000000);
                context.drawBorder(x - 2, y - 2, 104, 26, 0xFFAA00AA);
                context.drawTextWithShadow(mc.textRenderer, name, x, y, 0xFFFFFF);

                int barWidth = (int) (100 * (health / maxHealth));
                context.fill(x, y + 10, x + barWidth, y + 16, 0xFFFF0000);
                context.fill(x + barWidth, y + 10, x + 100, y + 16, 0xFF333333);
                context.drawTextWithShadow(mc.textRenderer, (int)health + " / " + (int)maxHealth + " HP", x + 2, y + 10, 0xFFFFFF);
            }
        }
    }
}
