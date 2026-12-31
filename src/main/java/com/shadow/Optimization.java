package com.shadow;

import net.minecraft.client.MinecraftClient;

public class Optimization extends Module {
    public static boolean cullOffscreen = true;
    public static boolean lowTextures = true;
    public static int memLimitMb = 1400;

    private long lastGc = 0L;

    public Optimization() { super("Optimization", false); }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.options != null) {
            mc.options.getViewDistance().setValue(6);
            mc.options.getSimulationDistance().setValue(5);
            mc.options.getMaxFps().setValue(60);
        }
        if (lowTextures) TexturesManager.enableLowTextures();
    }

    @Override
    public void onDisable() {
        if (lowTextures) TexturesManager.disableLowTextures();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        long now = System.currentTimeMillis();
        if (now - lastGc > 5000) {
            lastGc = now;
            Runtime rt = Runtime.getRuntime();
            long usedMb = (rt.totalMemory() - rt.freeMemory()) / 1024L / 1024L;
            if (usedMb > memLimitMb) rt.gc();
        }
    }
}
