package com.shadow;

public class Jesus extends Module {
    public Jesus() {
        super("Jesus", true); // опасный (палевный)
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        // Если игрок в воде (или касается воды)
        if (mc.player.isTouchingWater()) {
            // Поднимаем его чуть-чуть, чтобы не утонул
            if (mc.player.getVelocity().y < 0) {
                mc.player.setVelocity(
                    mc.player.getVelocity().x,
                    0.1,
                    mc.player.getVelocity().z
                );
            }
        }
    }
}
