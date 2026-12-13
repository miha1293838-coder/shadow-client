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
    
    // Таймер для анимации входа (появление надписи)
    public static int introTimer = 0;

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
            // Логика модулей
            for (Module m : modules) { if (m.isEnabled()) m.onTick(); }
            
            // Открытие меню
            while (menuKey.wasPressed()) {
                if (client.player != null) client.setScreen(new ClickGUI());
            }
            
            // Логика таймера входа
            if (client.player != null) {
                if (introTimer < 100) introTimer++;
            } else {
                introTimer = 0; // Сброс при выходе в главное меню
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;

            // ==========================================
            // 1. КРАСИВАЯ НАДПИСЬ ПО ЦЕНТРУ ПРИ ВХОДЕ
            // ==========================================
            if (introTimer > 0 && introTimer < 80) {
                String text = "SHADOW";
                int width = mc.textRenderer.getWidth(text);
                int centerX = (mc.getWindow().getScaledWidth() / 2) - (width / 2);
                int centerY = mc.getWindow().getScaledHeight() / 2;

                // Плавное исчезновение
                int alpha = 255;
                if (introTimer > 60) {
                    alpha = 255 - (introTimer - 60) * 12;
                    if (alpha < 0) alpha = 0;
                }

                // Цвет (фиолетовый с прозрачностью)
                int color = (alpha << 24) | 0xAA00AA;
                int shadowColor = (alpha << 24) | 0x550055;

                // Рисуем тень и сам текст
                drawContext.drawTextWithShadow(mc.textRenderer, text, centerX + 2, centerY + 2, shadowColor);
                drawContext.drawTextWithShadow(mc.textRenderer, text, centerX, centerY, color);
                
                // Подпись
                drawContext.drawTextWithShadow(mc.textRenderer, "§7v1.0", centerX + (width/2) - 10, centerY + 15, (alpha << 24) | 0xAAAAAA);
            }

            // ==========================================
            // 2. КРАСИВЫЙ HUD (ВОДЯНОЙ ЗНАК И СПИСОК)
            // ==========================================
            // Фон для водяного знака
            drawContext.fill(5, 5, 115, 18, 0x60000000); 
            drawContext.drawTextWithShadow(mc.textRenderer, "§d§lShadow §fClient", 8, 8, 0xFFFFFF);

            // Список включенных модулей
            int y = 25;
            for (Module m : modules) {
                if (m.isEnabled()) {
                    // Фон под каждый модуль
                    drawContext.fill(5, y - 1, 75, y + 9, 0x60000000); 
                    drawContext.drawTextWithShadow(mc.textRenderer, "§7" + m.getName(), 8, y, 0xFFAA00);
                    y += 12;
                }
            }

            // Отрисовка радара
            if (radarHack.isEnabled()) {
                radarHack.render(drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
            }
        });

        // Отрисовка линий
        WorldRenderEvents.END.register((context) -> {
            if (lineRadar.isEnabled()) {
                lineRadar.render(context.matrixStack(), context.camera(), context.tickDelta());
            }
        });
    }
}
