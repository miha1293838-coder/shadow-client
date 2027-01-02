package com.shadow;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class LegitBridging extends Module {
    public boolean autoSneak = true;
    public boolean smooth = true;

    private int cooldown = 0;
    private boolean sneaking = false;

    public LegitBridging() { super("LegitBridging", false); }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.setSneaking(false);
            mc.options.sneakKey.setPressed(false);
        }
        sneaking = false;
        cooldown = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) return;
        if (cooldown > 0) { cooldown--; return; }

        if (!mc.player.isOnGround()) return;
        if (!mc.options.forwardKey.isPressed()) return;

        BlockPos under = mc.player.getBlockPos().down();
        boolean edge = mc.world.isAir(under);

        if (edge && autoSneak) {
            if (!sneaking) {
                mc.options.sneakKey.setPressed(true);
                sneaking = true;
            }
        } else if (sneaking) {
            mc.options.sneakKey.setPressed(false);
            sneaking = false;
        }

        if (smooth && mc.player.isSneaking()) {
            Vec3d v = mc.player.getVelocity();
            if (v.horizontalLength() > 0.15) {
                mc.player.setVelocity(v.x * 0.92, v.y, v.z * 0.92);
            }
        }

        cooldown = 2;
    }
}
