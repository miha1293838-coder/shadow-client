package com.shadow;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;

public class KillSound extends Module {
    private final java.util.Set<Integer> killedEntities = new java.util.HashSet<>();

    public KillSound() {
        super("KillSound", false);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity && entity != mc.player) {
                int id = entity.getId();
                if (!entity.isAlive() && !killedEntities.contains(id)) {
                    killedEntities.add(id);
                    mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.5f);
                } else if (entity.isAlive()) {
                    killedEntities.remove(id);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        killedEntities.clear();
    }
}
