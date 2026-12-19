package com.shadow;

import net.minecraft.client.MinecraftClient;

public abstract class Module {
    private final String name;
    private boolean enabled;
    private final boolean dangerous; // флаг "палевный"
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
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    public boolean isEnabled() { return enabled; }
    public boolean isDangerous() { return dangerous; }
    public String getName() { return name; }
}
