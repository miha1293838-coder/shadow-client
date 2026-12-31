package com.shadow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.awt.Color;

public class ClickGUI extends Screen {
    private String currentCategory = "Combat";
    private long openTime = 0;

    public ClickGUI() { super(Text.literal("Shadow Client")); }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();

        int panelWidth = Math.min(680, this.width - 40);
        int panelHeight = Math.min(420, this.height - 40);
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        float ui = Math.min(panelWidth / 680f, panelHeight / 420f);
        int sidebarW = (int) (130 * ui);
        int tabH = (int) (22 * ui);
        int tabY = startY + (int) (45 * ui);
        int tabX = startX + (int) (12 * ui);
        int tabW = sidebarW - (int) (12 * ui);

        addTab("Combat", tabX, tabY, tabW, tabH);
        addTab("Visuals", tabX, tabY + tabH + 4, tabW, tabH);
        addTab("Visuals2", tabX, tabY + (tabH + 4) * 2, tabW, tabH);
        addTab("Misc", tabX, tabY + (tabH + 4) * 3, tabW, tabH);
        addTab("Movement", tabX, tabY + (tabH + 4) * 4, tabW, tabH);

        int col1X = startX + sidebarW + (int) (15 * ui);
        int col2X = col1X + (int) (170 * ui);
        int col3X = col1X + (int) (350 * ui);
        int contentY = startY + (int) (55 * ui);
        int btnHeight = (int) (18 * ui);
        int gap = (int) (5 * ui);
        int btnW = (int) (150 * ui);
        int sliderW = (int) (180 * ui);

        if (currentCategory.equals("Combat")) {
            addButton("KillAura: " + (MainClient.legitAura.isEnabled() ? "ON" : "OFF"), col1X, contentY, btnW, btnHeight, () -> {
                MainClient.legitAura.toggle(); this.clearAndInit();
            });
            addButton("Режим: " + MainClient.legitAura.mode, col1X, contentY + (btnHeight + gap), btnW, btnHeight, () -> {
                MainClient.legitAura.toggleMode(); this.clearAndInit();
            });
            addButton("CombatBundle: " + (MainClient.combatBundle.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> {
                MainClient.combatBundle.toggle(); this.clearAndInit();
            });
            addButton("AutoClicker: " + (MainClient.combatBundle.autoClicker ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> {
                MainClient.combatBundle.autoClicker = !MainClient.combatBundle.autoClicker; this.clearAndInit();
            });
            addButton("Criticals: " + (MainClient.combatBundle.criticals ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, btnW, btnHeight, () -> {
                MainClient.combatBundle.criticals = !MainClient.combatBundle.criticals; this.clearAndInit();
            });
            addButton("Velocity: " + (MainClient.combatBundle.velocity ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 5, btnW, btnHeight, () -> {
                MainClient.combatBundle.velocity = !MainClient.combatBundle.velocity; this.clearAndInit();
            });

            addButton("AutoTotem: " + (MainClient.combatBundle.autoTotem ? "ON" : "OFF"), col2X, contentY, btnW, btnHeight, () -> {
                MainClient.combatBundle.autoTotem = !MainClient.combatBundle.autoTotem; this.clearAndInit();
            });
            addButton("AutoHeal: " + (MainClient.combatBundle.autoHeal ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), btnW, btnHeight, () -> {
                MainClient.combatBundle.autoHeal = !MainClient.combatBundle.autoHeal; this.clearAndInit();
            });
            addButton("AutoTool: " + (MainClient.combatBundle.autoTool ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> {
                MainClient.combatBundle.autoTool = !MainClient.combatBundle.autoTool; this.clearAndInit();
            });
            addButton("AutoRespawn: " + (MainClient.combatBundle.autoRespawn ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> {
                MainClient.combatBundle.autoRespawn = !MainClient.combatBundle.autoRespawn; this.clearAndInit();
            });

            this.addDrawableChild(new Slider(col3X, contentY, sliderW, btnHeight, "Радиус", 2.0f, 6.0f, (float) MainClient.legitAura.RANGE, v -> MainClient.legitAura.RANGE = v));
            this.addDrawableChild(new Slider(col3X, contentY + (btnHeight + gap), sliderW, btnHeight, "Задержка", 1.0f, 20.0f, (float) MainClient.legitAura.MIN_DELAY, v -> {
                MainClient.legitAura.MIN_DELAY = (int) (float) v;
                if (MainClient.legitAura.MAX_DELAY < MainClient.legitAura.MIN_DELAY) MainClient.legitAura.MAX_DELAY = MainClient.legitAura.MIN_DELAY + 3;
            }));

        } else if (currentCategory.equals("Visuals")) {
            addButton("2D Radar: " + (MainClient.radarHack.isEnabled() ? "ON" : "OFF"), col1X, contentY, btnW, btnHeight, () -> { MainClient.radarHack.toggle(); this.clearAndInit(); });
            addButton("TrapRadar: " + (MainClient.trapRadar.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), btnW, btnHeight, () -> { MainClient.trapRadar.toggle(); this.clearAndInit(); });
            addButton("NoHurtCam: " + (MainClient.noHurtCam.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.noHurtCam.toggle(); this.clearAndInit(); });
            addButton("TargetESP: " + (MainClient.targetESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> { MainClient.targetESP.toggle(); this.clearAndInit(); });
            addButton("PulseESP: " + (MainClient.pulseESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, btnW, btnHeight, () -> { MainClient.pulseESP.toggle(); this.clearAndInit(); });
            addButton("PulseHalo: " + (MainClient.pulseHalo.isEnabled() ? "ON" : "OFF"), col2X, contentY, btnW, btnHeight, () -> { MainClient.pulseHalo.toggle(); this.clearAndInit(); });
            addButton("ChinaHat: " + (MainClient.chinaHat.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), btnW, btnHeight, () -> { MainClient.chinaHat.toggle(); this.clearAndInit(); });
            addButton("DancingCat: " + (MainClient.dancingCat.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.dancingCat.toggle(); this.clearAndInit(); });
            addButton("Tracers: " + (MainClient.tracers.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> { MainClient.tracers.toggle(); this.clearAndInit(); });

        } else if (currentCategory.equals("Visuals2")) {
            addButton("VisualsBundle2: " + (MainClient.visualsBundle2.isEnabled() ? "ON" : "OFF"), col1X, contentY, btnW, btnHeight, () -> { MainClient.visualsBundle2.toggle(); this.clearAndInit(); });
            addButton("PulseESP: " + (MainClient.visualsBundle2.pulseESP ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), btnW, btnHeight, () -> { MainClient.visualsBundle2.pulseESP = !MainClient.visualsBundle2.pulseESP; this.clearAndInit(); });
            addButton("TargetESP: " + (MainClient.visualsBundle2.targetESP ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.visualsBundle2.targetESP = !MainClient.visualsBundle2.targetESP; this.clearAndInit(); });
            addButton("ChinaHat: " + (MainClient.visualsBundle2.chinaHat ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> { MainClient.visualsBundle2.chinaHat = !MainClient.visualsBundle2.chinaHat; this.clearAndInit(); });
            addButton("PulseHalo: " + (MainClient.visualsBundle2.pulseHalo ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, btnW, btnHeight, () -> { MainClient.visualsBundle2.pulseHalo = !MainClient.visualsBundle2.pulseHalo; this.clearAndInit(); });

            addButton("JumpCircles: " + (MainClient.visualsBundle2.jumpCircles ? "ON" : "OFF"), col2X, contentY, btnW, btnHeight, () -> { MainClient.visualsBundle2.jumpCircles = !MainClient.visualsBundle2.jumpCircles; this.clearAndInit(); });
            addButton("DamageInd: OFF", col2X, contentY + (btnHeight + gap), btnW, btnHeight, () -> this.clearAndInit());
            addButton("HeldGlow: " + (MainClient.visualsBundle2.heldGlow ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.visualsBundle2.heldGlow = !MainClient.visualsBundle2.heldGlow; this.clearAndInit(); });
            addButton("Rainbow: " + (MainClient.visualsBundle2.rainbow ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> { MainClient.visualsBundle2.rainbow = !MainClient.visualsBundle2.rainbow; this.clearAndInit(); });
            addButton("HandOutline: " + (MainClient.handOutline.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 4, btnW, btnHeight, () -> { MainClient.handOutline.toggle(); this.clearAndInit(); });

            addButton("OutlineESP: " + (MainClient.visualsBundle2.outlineESP ? "ON" : "OFF"), col3X, contentY, btnW, btnHeight, () -> { MainClient.visualsBundle2.outlineESP = !MainClient.visualsBundle2.outlineESP; this.clearAndInit(); });
            addButton("HealthBar: " + (MainClient.visualsBundle2.healthBar ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap), btnW, btnHeight, () -> { MainClient.visualsBundle2.healthBar = !MainClient.visualsBundle2.healthBar; this.clearAndInit(); });
            addButton("TargetRing: " + (MainClient.visualsBundle2.targetRing ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.visualsBundle2.targetRing = !MainClient.visualsBundle2.targetRing; this.clearAndInit(); });
            addButton("Trail: " + (MainClient.visualsBundle2.trail ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> { MainClient.visualsBundle2.trail = !MainClient.visualsBundle2.trail; this.clearAndInit(); });
            addButton("HandShader: " + HandShader.modeName(HandShader.mode), col3X, contentY + (btnHeight + gap) * 4, btnW, btnHeight, () -> { HandShader.mode = (HandShader.mode + 1) % 5; this.clearAndInit(); });

            this.addDrawableChild(new Slider(col1X, contentY + (btnHeight + gap) * 5, sliderW, btnHeight, "Скорость пульса", 0.5f, 2.0f, MainClient.visualsBundle2.pulseSpeed, v -> MainClient.visualsBundle2.pulseSpeed = v));
            this.addDrawableChild(new Slider(col2X, contentY + (btnHeight + gap) * 5, sliderW, btnHeight, "Дистанция", 20.0f, 100.0f, MainClient.visualsBundle2.maxDistance, v -> MainClient.visualsBundle2.maxDistance = v));
            this.addDrawableChild(new Slider(col3X, contentY + (btnHeight + gap) * 5, sliderW, btnHeight, "Сила руки", 0.2f, 1.5f, HandShader.intensity, v -> HandShader.intensity = v));
            this.addDrawableChild(new Slider(col1X, contentY + (btnHeight + gap) * 6, sliderW, btnHeight, "Цвет", 0.0f, 1.0f, MainClient.hue, v -> MainClient.hue = v));

        } else if (currentCategory.equals("Misc")) {
            addButton("AutoTotem: " + (MainClient.autoTotem.isEnabled() ? "ON" : "OFF"), col1X, contentY, btnW, btnHeight, () -> { MainClient.autoTotem.toggle(); this.clearAndInit(); });
            addButton("AutoSprint: " + (MainClient.autoSprint.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), btnW, btnHeight, () -> { MainClient.autoSprint.toggle(); this.clearAndInit(); });
            addButton("AutoArmor: " + (MainClient.autoArmor.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.autoArmor.toggle(); this.clearAndInit(); });
            addButton("MinecraftOpt: " + (MainClient.minecraftOptimizer.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> { MainClient.minecraftOptimizer.toggle(); this.clearAndInit(); });
            addButton("LoadingScreen: " + (LoadingScreen.enabled ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, btnW, btnHeight, () -> {
                LoadingScreen.enabled = !LoadingScreen.enabled;
                this.clearAndInit();
            });

            addButton("KillEffects: " + (MainClient.killEffects.isEnabled() ? "ON" : "OFF"), col2X, contentY, btnW, btnHeight, () -> { MainClient.killEffects.toggle(); this.clearAndInit(); });
            addButton("KillSound: " + (MainClient.killSound.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), btnW, btnHeight, () -> { MainClient.killSound.toggle(); this.clearAndInit(); });
            addButton("Optimization: " + (MainClient.optimization.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.optimization.toggle(); this.clearAndInit(); });
            addButton("Textures 1x2: " + (Optimization.lowTextures ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> {
                Optimization.lowTextures = !Optimization.lowTextures;
                if (Optimization.lowTextures) TexturesManager.enableLowTextures();
                else TexturesManager.disableLowTextures();
                this.clearAndInit();
            });

            this.addDrawableChild(new Slider(col3X, contentY, sliderW, btnHeight, "Чанки", 2f, 12f, (float) MainClient.minecraftOptimizer.renderDistance, v -> MainClient.minecraftOptimizer.renderDistance = (int) (float) v));
            this.addDrawableChild(new Slider(col3X, contentY + (btnHeight + gap), sliderW, btnHeight, "Лимит FPS", 30f, 120f, (float) MainClient.minecraftOptimizer.maxFps, v -> MainClient.minecraftOptimizer.maxFps = (int) (float) v));
            this.addDrawableChild(new Slider(col3X, contentY + (btnHeight + gap) * 2, sliderW, btnHeight, "Лимит ОЗУ (МБ)", 800f, 2048f, Optimization.memLimitMb, v -> Optimization.memLimitMb = (int) (float) v));

        } else if (currentCategory.equals("Movement")) {
            addButton("§cFly [BAN]§r: " + (MainClient.fly.isEnabled() ? "ON" : "OFF"), col1X, contentY, btnW, btnHeight, () -> { MainClient.fly.toggle(); this.clearAndInit(); });
            addButton("NoFall: " + (MainClient.noFall.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), btnW, btnHeight, () -> { MainClient.noFall.toggle(); this.clearAndInit(); });
            addButton("SafeWalk: " + (MainClient.safeWalk.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, btnW, btnHeight, () -> { MainClient.safeWalk.toggle(); this.clearAndInit(); });
            addButton("§cJesus [BAN]§r: " + (MainClient.jesus.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, btnW, btnHeight, () -> { MainClient.jesus.toggle(); this.clearAndInit(); });
            addButton("Bridging [BAN]: " + (MainClient.bridging.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, btnW, btnHeight, () -> { MainClient.bridging.toggle(); this.clearAndInit(); });
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
                .dimensions(this.width / 2 - 50, startY + panelHeight - 30, 100, 20).build());
    }

    private void addTab(String name, int x, int y, int w, int h) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> {
            currentCategory = name;
            this.clearAndInit();
        }).dimensions(x, y, w, h).build());
    }

    private void addButton(String name, int x, int y, int w, int h, Runnable action) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(x, y, w, h).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int panelWidth = Math.min(680, this.width - 40);
        int panelHeight = Math.min(420, this.height - 40);
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;
        int sidebarW = (int) (Math.min(130f, panelWidth / 5.2f));

        float hue = (System.currentTimeMillis() % 3000) / 3000f;
        int r = (int) (Math.sin(hue * Math.PI * 2) * 127 + 128);
        int g = (int) (Math.sin((hue + 0.33f) * Math.PI * 2) * 127 + 128);
        int b = (int) (Math.sin((hue + 0.66f) * Math.PI * 2) * 127 + 128);
        int border = 0xFF000000 | (r << 16) | (g << 8) | b;

        context.fill(startX + 6, startY + 6, startX + panelWidth + 6, startY + panelHeight + 6, 0x55000000);
        context.fill(startX, startY, startX + panelWidth, startY + panelHeight, 0xD0101018);
        context.fill(startX + 12, startY + 3, startX + panelWidth - 12, startY + 7, 0x40FFFFFF);
        context.drawBorder(startX, startY, panelWidth, panelHeight, border);

        context.fill(startX + 6, startY + 35, startX + sidebarW, startY + panelHeight - 10, 0x70101018);
        context.drawBorder(startX + 6, startY + 35, sidebarW - 6, panelHeight - 45, 0x50FFFFFF);

        String title = "SHADOW CLIENT";
        int titleWidth = this.textRenderer.getWidth(title);
        int titleX = startX + (panelWidth - titleWidth) / 2;
        int titleY = startY + 12;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            context.drawTextWithShadow(this.textRenderer, ch, titleX, titleY, Color.HSBtoRGB((hue + i * 0.06f) % 1f, 1f, 1f));
            titleX += this.textRenderer.getWidth(ch);
        }

        context.drawTextWithShadow(this.textRenderer, "§c[!] Модули с [BAN] палятся на серверах",
                startX + 10, startY + panelHeight - 12, 0xFF5555);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
