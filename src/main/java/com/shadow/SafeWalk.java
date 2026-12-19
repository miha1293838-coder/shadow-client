package com.shadow;

public class SafeWalk extends Module {
    public SafeWalk() {
        super("SafeWalk", false); // легитный
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        // Если игрок на земле и под ногами пусто (край блока)
        if (mc.player.isOnGround()) {
            boolean edge = mc.world.getBlockState(mc.player.getBlockPos().down()).isAir();
            if (edge) {
                // Плавно гасим скорость (не в 0, а умножением на 0.5)
                mc.player.setVelocity(
                    mc.player.getVelocity().x * 0.5,
                    mc.player.getVelocity().y,
                    mc.player.getVelocity().z * 0.5
                );
            }
        }
    }
}
