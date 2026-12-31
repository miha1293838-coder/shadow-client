package com.shadow;

import net.minecraft.client.MinecraftClient;

public class MinecraftOptimizer extends Module {
    public int renderDistance = 6;        // чанки
    public int simulationDistance = 5;    // симуляция
    public int maxFps = 60;               // лимит FPS
    public boolean disableClouds = true;
    public boolean disableShadows = true;
    public boolean disableParticles = true;
    public boolean lowGraphics = true;
    public int memLimitMb = 1400;

    private int savedRenderDistance = -1;
    private int savedSimulationDistance = -1;
    private int savedMaxFps = -1;
    private boolean savedClouds = true;
    private boolean savedShadows = true;
    private boolean savedParticles = true;
    private long lastGc = 0L;

    public MinecraftOptimizer() { super("MinecraftOptimizer", false); }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;

        savedRenderDistance = mc.options.getViewDistance().getValue();
        savedSimulationDistance = mc.options.getSimulationDistance().getValue();
        savedMaxFps = mc.options.getMaxFps().getValue();
        savedClouds = mc.options.getClouds().getValue();
        savedShadows = mc.options.getEntityShadows().getValue();
        savedParticles = mc.options.getParticles().getValue() != net.minecraft.client.option.ParticlesMode.MINIMAL;

        mc.options.getViewDistance().setValue(renderDistance);
        mc.options.getSimulationDistance().setValue(simulationDistance);
        mc.options.getMaxFps().setValue(maxFps);
        if (disableClouds) mc.options.getClouds().setValue(false);
        if (disableShadows) mc.options.getEntityShadows().setValue(false);
        if (disableParticles) mc.options.getParticles().setValue(net.minecraft.client.option.ParticlesMode.MINIMAL);

        applyGraphics(mc, lowGraphics);
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;

        if (savedRenderDistance > 0) mc.options.getViewDistance().setValue(savedRenderDistance);
        if (savedSimulationDistance > 0) mc.options.getSimulationDistance().setValue(savedSimulationDistance);
        if (savedMaxFps > 0) mc.options.getMaxFps().setValue(savedMaxFps);
        if (disableClouds) mc.options.getClouds().setValue(savedClouds);
        if (disableShadows) mc.options.getEntityShadows().setValue(savedShadows);
        if (disableParticles) {
            mc.options.getParticles().setValue(savedParticles
                    ? net.minecraft.client.option.ParticlesMode.ALL
                    : net.minecraft.client.option.ParticlesMode.MINIMAL);
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        // Держим настройки, если Minecraft сбросил их
        if (mc.options.getViewDistance().getValue() != renderDistance) {
            mc.options.getViewDistance().setValue(renderDistance);
        }
        if (mc.options.getMaxFps().getValue() != maxFps) {
            mc.options.getMaxFps().setValue(maxFps);
        }

        // GC при превышении лимита
        long now = System.currentTimeMillis();
        if (now - lastGc > 5000) {
            lastGc = now;
            Runtime rt = Runtime.getRuntime();
            long usedMb = (rt.totalMemory() - rt.freeMemory()) / 1024 / 1024;
            if (usedMb > memLimitMb) rt.gc();
        }
    }

    private void applyGraphics(MinecraftClient mc, boolean low) {
        if (low) {
            mc.options.getGraphicsMode().setValue(net.minecraft.client.option.GraphicsMode.FAST);
        }
    }
}
