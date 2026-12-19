package com.shadow;

import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;

public class Criticals extends Module {
    public Criticals() {
        super("Criticals", false); // не опасный (легитный)
    }

    // Вызывается из LegitAura перед ударом
    public void doCrit(Entity target) {
        if (!isEnabled() || mc.player == null || mc.world == null) return;
        
        // Условия для крита: на земле, не в воде, не на лестнице
        if (mc.player.isOnGround() && !mc.player.isTouchingWater() && !mc.player.isClimbing()) {
            mc.player.jump();
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.fallDistance = 0;
        }
    }
}
