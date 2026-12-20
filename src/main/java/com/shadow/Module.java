package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;

public abstract class Module {
    private final String name;
    private boolean enabled;
    private final boolean dangerous;
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    public Module(String name) {
        this(name, false);
    }

    public Module(String name, boolean dangerous) {
        this.name = name;
        this.enabled = false;
        this.dangerous = dangerous;
    }

    public void toggle() {
        this.enabled = !this.enabled;
        if (enabled) onEnable(); else onDisable();

        // Звук при включении/выключении
        if (mc.player != null) {
            mc.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, enabled ? 1.2f : 0.8f);
        }
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    public boolean isEnabled() { return enabled; }
    public boolean isDangerous() { return dangerous; }
    public String getName() { return name; }
}
