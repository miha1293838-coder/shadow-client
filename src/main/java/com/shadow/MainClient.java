package com.shadow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class MainClient implements ClientModInitializer {
    public static final List<Module> modules = new ArrayList<>();
    public static LegitAura legitAura;
    public static AutoTotem autoTotem;
    public static AutoSprint autoSprint;
    public static AutoArmor autoArmor;
    public static LineRadar lineRadar;
    public static RadarHack radarHack;

    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        legitAura = new LegitAura();
        autoTotem = new AutoTotem();
        autoSprint = new AutoSprint();
        autoArmor = new AutoArmor();
        lineRadar = new LineRadar();
        radarHack = new RadarHack();

        modules.add(legitAura);
        modules.add(autoTotem);
        modules.add(autoSprint);
        modules.add(autoArmor);
        modules.add(lineRadar);
        modules.add(radarHack);

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.shadow.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.shadow"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (Module m : modules) { if (m.isEnabled()) m.onTick(); }
            
            while (menuKey.wasPressed()) {
                if (client.player != null) client.setScreen(new ClickGUI());
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;

            drawContext.drawTextWithShadow(mc.textRenderer, "§c§lShadow §f1.21.4", 10, 10, 0xFFFFFF);
            int y = 22;
            for (Module m : modules) {
                if (m.isEnabled()) {
                    drawContext.drawTextWithShadow(mc.textRenderer, "§a" + m.getName(), 10, y, 0xFFFFFF);
                    y += 10;
                }
            }
            if (radarHack.isEnabled()) {
                radarHack.render(drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
            }
        });

        WorldRenderEvents.END.register((context) -> {
            if (lineRadar.isEnabled()) {
                lineRadar.render(context.matrixStack(), context.camera(), context.tickDelta());
            }
        });
    }
}
