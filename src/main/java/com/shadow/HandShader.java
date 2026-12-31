package com.shadow;

public class HandShader extends Module {
    public static int mode = 0;          // 0 fire, 1 water, 2 rainbow, 3 pulse, 4 off
    public static float intensity = 1.0f;

    public HandShader() { super("HandShader", false); }

    public static boolean isActive() {
        return mode >= 0 && mode <= 3;
    }

    public static String modeName(int m) {
        return switch (m) {
            case 0 -> "Fire";
            case 1 -> "Water";
            case 2 -> "Rainbow";
            case 3 -> "Pulse";
            default -> "Off";
        };
    }
}
