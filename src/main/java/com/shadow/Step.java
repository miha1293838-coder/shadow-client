package com.shadow;

public class Step extends Module {
    public Step() {
        super("Step", true);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) mc.player.setStepHeight(1.5f);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        mc.player.setStepHeight(1.5f);
    }

    @Override
    public void onDisable() {
        if (mc.player != null) mc.player.setStepHeight(0.6f);
    }
}
