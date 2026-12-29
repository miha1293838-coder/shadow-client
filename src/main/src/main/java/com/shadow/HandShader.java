package com.shadow;

public class HandShader extends Module {
    public static int mode = 0;          // 0 fire, 1 water, 2 lava, 3 galaxy, 4 rainbow, 5 pulse, 6 off
    public static float intensity = 1.0f; // сила 0.2..1.5

    public HandShader() { super("HandShader", false); }

    public static boolean isActive() {
        return mode >= 0 && mode <= 5;
    }

    public static String modeName(int m) {
        return switch (m) {
            case 0 -> "Fire";
            case 1 -> "Water";
            case 2 -> "Lava";
            case 3 -> "Galaxy";
            case 4 -> "Rainbow";
            case 5 -> "Pulse";
            default -> "Off";
        };
    }
}
