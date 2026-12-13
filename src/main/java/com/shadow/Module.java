package com.shadow;

import net.minecraft.client.MinecraftClient;

public abstract class Module {
    private final String name;
    private boolean enabled;
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    public Module(String name) {
        this.name = name;
        this.enabled = false;
    }

    public void toggle() {
        this.enabled = !this.enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    public boolean isEnabled() { return enabled; }
    public String getName() { return name; }
}
