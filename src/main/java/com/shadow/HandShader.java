package com.shadow;

import net.minecraft.util.Identifier;

public class HandShader extends Module {
    public static int mode = 0;          // 0 fire, 1 water, 2 rainbow, 3 pulse, 4 off
    public static float intensity = 1.0f;

    private static final Identifier FIRE    = Identifier.of("shadowclient", "hand_fire");
    private static final Identifier WATER   = Identifier.of("shadowclient", "hand_water");
    private static final Identifier RAINBOW = Identifier.of("shadowclient", "hand_rainbow");
    private static final Identifier PULSE   = Identifier.of("shadowclient", "hand_pulse");

    public HandShader() { super("HandShader", false); }

    public static boolean isActive() {
        return mode >= 0 && mode <= 3;
    }

    public static Identifier current() {
        return switch (mode) {
            case 0 -> FIRE;
            case 1 -> WATER;
            case 2 -> RAINBOW;
            case 3 -> PULSE;
            default -> null;
        };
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
