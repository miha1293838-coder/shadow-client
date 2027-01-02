package com.shadow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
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
    public static RadarHack radarHack;
    public static NoHurtCam noHurtCam;
    public static TrapRadar trapRadar;
    public static Fly fly;
    public static NoFall noFall;
    public static SafeWalk safeWalk;
    public static Jesus jesus;
    public static Bridging bridging;
    public static LegitBridging legitBridging;
    public static KillEffects killEffects;
    public static KillSound killSound;
    public static TargetESP targetESP;
    public static PulseESP pulseESP;
    public static PulseHalo pulseHalo;
    public static ChinaHat chinaHat;
    public static VisualsBundle visualsBundle;
    public static VisualsBundle2 visualsBundle2;
    public static CombatBundle combatBundle;
    public static DancingCat dancingCat;
    public static HandOutline handOutline;
    public static HandShader handShader;
    public static Optimization optimization;
    public static MinecraftOptimizer minecraftOptimizer;
    public static Tracers tracers;
    public static CustomSky customSky;

    public static float hue = 0.75f;

    private static KeyBinding menuKey;
    public static int introTimer = 0;
    private static boolean prevSwing = false;
    private static boolean loadingShown = false;

    @Override
    public void onInitializeClient() {
        legitAura = new LegitAura();
        autoTotem = new AutoTotem();
        autoSprint = new AutoSprint();
        autoArmor = new AutoArmor();
        radarHack = new RadarHack();
        noHurtCam = new NoHurtCam();
        trapRadar = new TrapRadar();
        fly = new Fly();
        noFall = new NoFall();
        safeWalk = new SafeWalk();
        jesus = new Jesus();
        bridging = new Bridging();
        legitBridging = new LegitBridging();
        killEffects = new KillEffects();
        killSound = new KillSound();
        targetESP = new TargetESP();
        pulseESP = new PulseESP();
        pulseHalo = new PulseHalo();
        chinaHat = new ChinaHat();
        visualsBundle = new VisualsBundle();
        visualsBundle2 = new VisualsBundle2();
        combatBundle = new CombatBundle();
        dancingCat = new DancingCat();
        handOutline = new HandOutline();
        handShader = new HandShader();
        optimization = new Optimization();
        minecraftOptimizer = new MinecraftOptimizer();
        tracers = new Tracers();
        customSky = new CustomSky();

        if (!handOutline.isEnabled()) handOutline.toggle();

        modules.add(legitAura);
        modules.add(autoTotem);
        modules.add(autoSprint);
        modules.add(autoArmor);
        modules.add(radarHack);
        modules.add(noHurtCam);
        modules.add(trapRadar);
        modules.add(fly);
        modules.add(noFall);
        modules.add(safeWalk);
        modules.add(jesus);
        modules.add(bridging);
        modules.add(legitBridging);
        modules.add(killEffects);
        modules.add(killSound);
        modules.add(targetESP);
        modules.add(pulseESP);
        modules.add(pulseHalo);
        modules.add(chinaHat);
        modules.add(visualsBundle);
        modules.add(visualsBundle2);
        modules.add(combatBundle);
        modules.add(dancingCat);
        modules.add(handOutline);
        modules.add(handShader);
        modules.add(optimization);
        modules.add(minecraftOptimizer);
        modules.add(tracers);
        modules.add(customSky);

        ConfigManager.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shadow.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.shadow"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (Module m : modules) {
                if (m.isEnabled()) m.onTick();
            }

            if (noHurtCam != null && noHurtCam.isEnabled() && client.player != null) {
                client.player.hurtTime = 0;
            }

            if (client.player != null) {
                if (client.player.handSwinging && !prevSwing) {
                    HandOutline.onAttack();
                }
                prevSwing = client.player.handSwinging;
            }

            while (menuKey.wasPressed()) {
                if (client.player != null) client.setScreen(new ClickGUI());
            }

            if (client.player != null) {
                if (introTimer < 100) introTimer++;

                if (!loadingShown) {
                    loadingShown = true;
                    if (LoadingScreen.enabled) client.setScreen(new LoadingScreen());
                }
            } else {
                introTimer = 0;
            }

            ConfigManager.saveThrottled();
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ConfigManager.save();
            loadingShown = false;
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;

            HudPanel.render(drawContext, mc);

            if (introTimer > 0 && introTimer < 80) {
                String text = "ТЕНЕВОЙ КЛИЕНТ";
                int width = mc.textRenderer.getWidth(text);
                int centerX = (mc.getWindow().getScaledWidth() / 2) - (width / 2);
                int centerY = mc.getWindow().getScaledHeight() / 2;
                int alpha = 255;
                if (introTimer > 60) alpha = 255 - (introTimer - 60) * 12;
                int color = (alpha << 24) | 0xAA00AA;
                drawContext.drawTextWithShadow(mc.textRenderer, text, centerX + 2, centerY + 2, (alpha << 24) | 0x550055);
                drawContext.drawTextWithShadow(mc.textRenderer, text, centerX, centerY, color);
            }

            drawContext.fill(5, 5, 125, 18, 0x60000000);
            drawContext.drawTextWithShadow(mc.textRenderer, "§d§lТеневой §fКлиент", 8, 8, 0xFFFFFF);

            int y = 25;
            for (Module m : modules) {
                if (m.isEnabled()) {
                    drawContext.fill(5, y - 1, 85, y + 9, 0x60000000);
                    drawContext.drawTextWithShadow(mc.textRenderer, "§7" + m.getName(), 8, y, 0xFFAA00);
                    y += 12;
                }
            }

            if (radarHack.isEnabled()) {
                radarHack.render(drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
            }

            TargetHUD.render(drawContext, mc);

            if (trapRadar.isEnabled()) {
                String trapText = trapRadar.getTrapInfo();
                if (!trapText.isEmpty()) {
                    int trapY = 150;
                    for (String line : trapText.split("\n")) {
                        drawContext.drawTextWithShadow(mc.textRenderer, line, 10, trapY, 0xFFFFFF);
                        trapY += 10;
                    }
                }
            }

            if (visualsBundle2.isEnabled()) visualsBundle2.renderHud(drawContext, mc);
            if (handOutline.isEnabled()) handOutline.renderHud(drawContext, mc);
        });

        WorldRenderEvents.END.register((context) -> {
            float tick = context.tickCounter().getTickDelta(true);

            if (visualsBundle2.isEnabled()) {
                visualsBundle2.render(context.matrixStack(), context.camera(), tick);
            }
            if (dancingCat.isEnabled()) {
                dancingCat.render(context.matrixStack(), context.camera(), tick);
            }
            if (tracers.isEnabled()) {
                tracers.render(context.matrixStack(), context.camera(), tick);
            }
            if (customSky.isEnabled()) {
                customSky.render(context.matrixStack(), context.camera(), tick);
            }
        });
    }
}
