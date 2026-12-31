package com.shadow;

import net.minecraft.client.MinecraftClient;

public class TexturesManager {
    private static int savedMipmap = -1;

    public static void enableLowTextures() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;
        savedMipmap = mc.options.getMipmapLevels().getValue();
        mc.options.getMipmapLevels().setValue(0);
    }

    public static void disableLowTextures() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;
        if (savedMipmap >= 0) mc.options.getMipmapLevels().setValue(savedMipmap);
    }
}
