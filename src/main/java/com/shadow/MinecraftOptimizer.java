package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.particle.ParticlesMode;

public class MinecraftOptimizer extends Module {
    public int renderDistance = 6;
    public int simulationDistance = 5;
    public int maxFps = 60;
    public boolean disableClouds = true;
    public boolean disableShadows = true;
    public boolean disableParticles = true;
    public boolean lowGraphics = true;
    public int memLimitMb = 1400;

    private int savedRenderDistance = -1;
    private int savedSimulationDistance = -1;
    private int savedMaxFps = -1;
    private CloudRenderMode savedClouds = CloudRenderMode.FANCY;
    private boolean savedShadows = true;
    private ParticlesMode savedParticles = ParticlesMode.ALL;
    private GraphicsMode savedGraphics = GraphicsMode.FANCY;
    private long lastGc = 0L;

    public MinecraftOptimizer() { super("MinecraftOptimizer", false); }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;

        savedRenderDistance = mc.options.getViewDistance().getValue();
        savedSimulationDistance = mc.options.getSimulationDistance().getValue();
        savedMaxFps = mc.options.getMaxFps().getValue();
        savedClouds = mc.options.getCloudRenderMode().getValue();
        savedShadows = mc.options.getEntityShadows().getValue();
        savedParticles = mc.options.getParticles().getValue();
        savedGraphics = mc.options.getGraphicsMode().getValue();

        mc.options.getViewDistance().setValue(renderDistance);
        mc.options.getSimulationDistance().setValue(simulationDistance);
        mc.options.getMaxFps().setValue(maxFps);

        if (disableClouds) mc.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        if (disableShadows) mc.options.getEntityShadows().setValue(false);
        if (disableParticles) mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
        if (lowGraphics) mc.options.getGraphicsMode().setValue(GraphicsMode.FAST);
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;

        if (savedRenderDistance > 0) mc.options.getViewDistance().setValue(savedRenderDistance);
        if (savedSimulationDistance > 0) mc.options.getSimulationDistance().setValue(savedSimulationDistance);
        if (savedMaxFps > 0) mc.options.getMaxFps().setValue(savedMaxFps);
        if (disableClouds) mc.options.getCloudRenderMode().setValue(savedClouds);
        if (disableShadows) mc.options.getEntityShadows().setValue(savedShadows);
        if (disableParticles) mc.options.getParticles().setValue(savedParticles);
        if (lowGraphics) mc.options.getGraphicsMode().setValue(savedGraphics);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.options == null) return;

        if (mc.options.getViewDistance().getValue() != renderDistance) {
            mc.options.getViewDistance().setValue(renderDistance);
        }
        if (mc.options.getMaxFps().getValue() != maxFps) {
            mc.options.getMaxFps().setValue(maxFps);
        }
        if (disableParticles && mc.options.getParticles().getValue() != ParticlesMode.MINIMAL) {
            mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
        }

        long now = System.currentTimeMillis();
        if (now - lastGc > 5000) {
            lastGc = now;
            Runtime rt = Runtime.getRuntime();
            long usedMb = (rt.totalMemory() - rt.freeMemory()) / 1024L / 1024L;
            if (usedMb > memLimitMb) rt.gc();
        }
    }
}
