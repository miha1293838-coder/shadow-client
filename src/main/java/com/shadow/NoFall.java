package com.shadow;

public class NoFall extends Module {
    public NoFall() {
        super("NoFall", false);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        mc.player.fallDistance = 0;
    }
}
