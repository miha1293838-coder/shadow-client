package com.shadow;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import java.util.Random;

public class LegitAura extends Module {
    private final Random random = new Random();
    private int delayTicks = 0;
    private int shakeTicks = 0;

    public int MIN_DELAY = 10;
    public int MAX_DELAY = 14;
    public double RANGE = 3.2;
    public String mode = "Legit"; // Legit / Aim

    public LegitAura() {
        super("LegitAura", false);
    }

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
                faceEntitySmooth(target);
            }

            if (delayTicks <= 0) {
                boolean shouldAttack = false;
                if (mode.equals("Legit")) {
                    if (mc.crosshairTarget instanceof EntityHitResult hitResult && hitResult.getEntity() == target) shouldAttack = true;
                } else if (mode.equals("Aim")) {
                    // В Aim бьём только если камера уже довернулась (разница < 10 градусов)
                    if (mc.crosshairTarget instanceof EntityHitResult hitResult && hitResult.getEntity() == target) shouldAttack = true;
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
            shakeTicks = 0;
        }
    }

    public void toggleMode() {
        mode = mode.equals("Legit") ? "Aim" : "Legit";
    }

    private void faceEntitySmooth(Entity target) {
        double dx = target.getX() - mc.player.getX();
        double dz = target.getZ() - mc.player.getZ();
        double dy = (target.getY() + target.getHeight() / 2) - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dist = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float targetPitch = (float) -(Math.atan2(dy, dist) * 180.0 / Math.PI);

        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();

        // Разница с учётом перехода через 360
        float yawDiff = targetYaw - currentYaw;
        while (yawDiff > 180) yawDiff -= 360;
        while (yawDiff < -180) yawDiff += 360;
        float pitchDiff = targetPitch - currentPitch;

        // Плавная скорость (как у человека, 5-8 град/тик)
        float yawSpeed = 6.0f;
        float pitchSpeed = 4.0f;

        float newYaw = currentYaw + Math.max(-yawSpeed, Math.min(yawSpeed, yawDiff));
        float newPitch = currentPitch + Math.max(-pitchSpeed, Math.min(pitchSpeed, pitchDiff));

        // Микро-дрожание (античит не видит идеальной наводки)
        shakeTicks++;
        newYaw += (float) (Math.sin(shakeTicks * 0.3) * 0.6);
        newPitch += (float) (Math.cos(shakeTicks * 0.4) * 0.4);

        mc.player.setYaw(newYaw);
        mc.player.setPitch(Math.max(-90, Math.min(90, newPitch)));
    }
}
