package com.shadow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class RadarHack extends Module {
    private final int RADIUS = 80;

    public RadarHack() { super("Radar"); }

    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null || mc.world == null) return;

        int radarX = screenWidth - RADIUS - 10;
        int radarY = 10;
        int centerX = radarX + RADIUS;
        int centerY = radarY + RADIUS;

        context.fill(radarX, radarY, radarX + RADIUS * 2, radarY + RADIUS * 2, 0x80000000);
        context.drawBorder(radarX, radarY, RADIUS * 2, RADIUS * 2, 0xFF00FF00);
        context.fill(centerX - 2, centerY - 2, centerX + 2, centerY + 2, 0xFF00FF00);

        Vec3d playerPos = mc.player.getPos();
        float playerYaw = mc.player.getYaw();

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                Vec3d targetPos = entity.getPos();
                double dx = targetPos.x - playerPos.x;
                double dz = targetPos.z - playerPos.z;

                double rotX = dx * Math.cos(Math.toRadians(-playerYaw)) - dz * Math.sin(Math.toRadians(-playerYaw));
                double rotZ = dx * Math.sin(Math.toRadians(-playerYaw)) + dz * Math.cos(Math.toRadians(-playerYaw));

                int drawX = centerX + (int) rotX;
                int drawY = centerY + (int) rotZ;

                if (drawX > radarX && drawX < radarX + RADIUS * 2 && drawY > radarY && drawY < radarY + RADIUS * 2) {
                    context.fill(drawX - 2, drawY - 2, drawX + 2, drawY + 2, 0xFFFF0000);
                }
            }
        }
    }
}
