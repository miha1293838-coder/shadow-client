package com.shadow;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import java.util.Random;

public class LegitAura extends Module {
    private final Random random = new Random();
    private int delayTicks = 0;
    
    // ТЕПЕРЬ ЭТИ ПЕРЕМЕННЫЕ МОЖНО МЕНЯТЬ ИЗ МЕНЮ
    public int MIN_DELAY = 5;
    public int MAX_DELAY = 10;
    public double RANGE = 3.1;
    
    public String mode = "Legit";

    public LegitAura() { super("KillAura"); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        Entity target = null;
        double closest = RANGE;

        for (Entity e : mc.world.getEntities()) {
            if (e instanceof LivingEntity && e != mc.player && e.isAlive() && mc.player.canSee(e)) {
                double dist = mc.player.distanceTo(e);
                if (dist < closest) { closest = dist; target = e; }
            }
        }

        if (target != null) {
            if (mode.equals("Aim")) {
                faceEntityInstant(target);
            }

            if (delayTicks <= 0) {
                boolean shouldAttack = false;
                if (mode.equals("Legit")) {
                    if (mc.crosshairTarget instanceof EntityHitResult hitResult && hitResult.getEntity() == target) shouldAttack = true;
                } else if (mode.equals("Aim")) {
                    shouldAttack = true;
                }

                if (shouldAttack) {
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    delayTicks = MIN_DELAY + random.nextInt(MAX_DELAY - MIN_DELAY + 1);
                }
            } else {
                delayTicks--;
            }
        } else {
            delayTicks = 0;
        }
    }

    public void toggleMode() {
        mode = mode.equals("Legit") ? "Aim" : "Legit";
    }

    private void faceEntityInstant(Entity target) {
        double dx = target.getX() - mc.player.getX();
        double dz = target.getZ() - mc.player.getZ();
        double dy = (target.getY() + target.getHeight() / 2) - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) -(Math.atan2(dy, dist) * 180.0 / Math.PI);

        mc.player.setYaw(yaw);
        mc.player.setPitch(Math.max(-90, Math.min(90, pitch)));
    }
}
