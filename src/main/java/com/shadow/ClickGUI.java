package com.shadow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClickGUI extends Screen {
    private String currentCategory = "Combat";

    public ClickGUI() { super(Text.literal("Shadow Client")); }

    @Override
    protected void init() {
        int panelWidth = 620;
        int panelHeight = 420;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        int tabY = startY + 5;
        int tabX = startX + 10;

        addTab("Combat", tabX, tabY);
        addTab("Visuals", tabX + 60, tabY);
        addTab("Visuals2", tabX + 120, tabY);
        addTab("Misc", tabX + 180, tabY);
        addTab("Movement", tabX + 240, tabY);

        int col1X = startX + 10;
        int col2X = startX + 220;
        int contentY = startY + 35;
        int btnHeight = 18;
        int gap = 4;

        if (currentCategory.equals("Combat")) {
            addButton("KillAura: " + (MainClient.legitAura.isEnabled() ? "ON" : "OFF"), col1X, contentY, 130, () -> {
                MainClient.legitAura.toggle();
                this.clearAndInit();
            });
            addButton("Режим: " + MainClient.legitAura.mode, col1X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.legitAura.toggleMode();
                this.clearAndInit();
            });
            addButton("CombatBundle: " + (MainClient.combatBundle.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.combatBundle.toggle();
                this.clearAndInit();
            });
            addButton("AutoClicker: " + (MainClient.combatBundle.autoClicker ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.combatBundle.autoClicker = !MainClient.combatBundle.autoClicker;
                this.clearAndInit();
            });
            addButton("Criticals: " + (MainClient.combatBundle.criticals ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 130, () -> {
                MainClient.combatBundle.criticals = !MainClient.combatBundle.criticals;
                this.clearAndInit();
            });
            addButton("Velocity: " + (MainClient.combatBundle.velocity ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 5, 130, () -> {
                MainClient.combatBundle.velocity = !MainClient.combatBundle.velocity;
                this.clearAndInit();
            });
            addButton("AutoTotem: " + (MainClient.combatBundle.autoTotem ? "ON" : "OFF"), col2X, contentY, 130, () -> {
                MainClient.combatBundle.autoTotem = !MainClient.combatBundle.autoTotem;
                this.clearAndInit();
            });
            addButton("AutoHeal: " + (MainClient.combatBundle.autoHeal ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.combatBundle.autoHeal = !MainClient.combatBundle.autoHeal;
                this.clearAndInit();
            });
            addButton("AutoTool: " + (MainClient.combatBundle.autoTool ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.combatBundle.autoTool = !MainClient.combatBundle.autoTool;
                this.clearAndInit();
            });
            addButton("AutoRespawn: " + (MainClient.combatBundle.autoRespawn ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.combatBundle.autoRespawn = !MainClient.combatBundle.autoRespawn;
                this.clearAndInit();
            });
        } else if (currentCategory.equals("Visuals")) {
            addButton("Line Radar: " + (MainClient.lineRadar.isEnabled() ? "ON" : "OFF"), col1X, contentY, 130, () -> {
                MainClient.lineRadar.toggle();
                this.clearAndInit();
            });
            addButton("2D Radar: " + (MainClient.radarHack.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.radarHack.toggle();
                this.clearAndInit();
            });
            addButton("TrapRadar: " + (MainClient.trapRadar.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.trapRadar.toggle();
                this.clearAndInit();
            });
            addButton("NoHurtCam: " + (MainClient.noHurtCam.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.noHurtCam.toggle();
                this.clearAndInit();
            });
            addButton("TargetESP: " + (MainClient.targetESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 130, () -> {
                MainClient.targetESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseESP: " + (MainClient.pulseESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 5, 130, () -> {
                MainClient.pulseESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseTracers: " + (MainClient.pulseTracers.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 6, 130, () -> {
                MainClient.pulseTracers.toggle();
                this.clearAndInit();
            });
            addButton("PulseHalo: " + (MainClient.pulseHalo.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 7, 130, () -> {
                MainClient.pulseHalo.toggle();
                this.clearAndInit();
            });
            addButton("ChinaHat: " + (MainClient.chinaHat.isEnabled() ? "ON" : "OFF"), col2X, contentY, 130, () -> {
                MainClient.chinaHat.toggle();
                this.clearAndInit();
            });
            addButton("VisualsBundle: " + (MainClient.visualsBundle.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.visualsBundle.toggle();
                this.clearAndInit();
            });
        } else if (currentCategory.equals("Visuals2")) {
            addButton("VisualsBundle2: " + (MainClient.visualsBundle2.isEnabled() ? "ON" : "OFF"), col1X, contentY, 130, () -> {
                MainClient.visualsBundle2.toggle();
                this.clearAndInit();
            });
            addButton("PulseESP: " + (MainClient.visualsBundle2.pulseESP ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.visualsBundle2.pulseESP = !MainClient.visualsBundle2.pulseESP;
                this.clearAndInit();
            });
            addButton("TargetESP: " + (MainClient.visualsBundle2.targetESP ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.visualsBundle2.targetESP = !MainClient.visualsBundle2.targetESP;
                this.clearAndInit();
            });
            addButton("ChinaHat: " + (MainClient.visualsBundle2.chinaHat ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.visualsBundle2.chinaHat = !MainClient.visualsBundle2.chinaHat;
                this.clearAndInit();
            });
            addButton("PulseHalo: " + (MainClient.visualsBundle2.pulseHalo ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 130, () -> {
                MainClient.visualsBundle2.pulseHalo = !MainClient.visualsBundle2.pulseHalo;
                this.clearAndInit();
            });
            addButton("JumpCircles: " + (MainClient.visualsBundle2.jumpCircles ? "ON" : "OFF"), col2X, contentY, 130, () -> {
                MainClient.visualsBundle2.jumpCircles = !MainClient.visualsBundle2.jumpCircles;
                this.clearAndInit();
            });
            addButton("DamageInd: " + (MainClient.visualsBundle2.damageIndicator ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.visualsBundle2.damageIndicator = !MainClient.visualsBundle2.damageIndicator;
                this.clearAndInit();
            });
            addButton("HeldGlow: " + (MainClient.visualsBundle2.heldGlow ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.visualsBundle2.heldGlow = !MainClient.visualsBundle2.heldGlow;
                this.clearAndInit();
            });
            addButton("Rainbow: " + (MainClient.visualsBundle2.rainbow ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.visualsBundle2.rainbow = !MainClient.visualsBundle2.rainbow;
                this.clearAndInit();
            });

            // Слайдер цвета
            this.addDrawableChild(new Slider(col1X, contentY + (btnHeight + gap) * 5, 200, 18, "Цвет", 0.0f, 1.0f, MainClient.hue, value -> {
                MainClient.hue = value;
            }));
        } else if (currentCategory.equals("Misc")) {
            addButton("AutoTotem: " + (MainClient.autoTotem.isEnabled() ? "ON" : "OFF"), col1X, contentY, 130, () -> {
                MainClient.autoTotem.toggle();
                this.clearAndInit();
            });
            addButton("AutoSprint: " + (MainClient.autoSprint.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.autoSprint.toggle();
                this.clearAndInit();
            });
            addButton("AutoArmor: " + (MainClient.autoArmor.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.autoArmor.toggle();
                this.clearAndInit();
            });
        } else if (currentCategory.equals("Movement")) {
            addButton("§cFly [BAN]§r: " + (MainClient.fly.isEnabled() ? "ON" : "OFF"), col1X, contentY, 130, () -> {
                MainClient.fly.toggle();
                this.clearAndInit();
            });
            addButton("NoFall: " + (MainClient.noFall.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.noFall.toggle();
                this.clearAndInit();
            });
            addButton("SafeWalk: " + (MainClient.safeWalk.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.safeWalk.toggle();
                this.clearAndInit();
            });
            addButton("§cJesus [BAN]§r: " + (MainClient.jesus.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.jesus.toggle();
                this.clearAndInit();
            });
            addButton("Bridging [BAN]: " + (MainClient.bridging.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 130, () -> {
                MainClient.bridging.toggle();
                this.clearAndInit();
            });
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
                .dimensions(this.width / 2 - 50, startY + panelHeight - 25, 100, 20).build());
    }

    private void addTab(String name, int x, int y) {
        ButtonWidget tab = ButtonWidget.builder(Text.literal(name), b -> {
            currentCategory = name;
            this.clearAndInit();
        }).dimensions(x, y, 55, 16).build();
        this.addDrawableChild(tab);
    }

    private void addButton(String name, int x, int y, int width, Runnable action) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(x, y, width, 18).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int panelWidth = 620;
        int panelHeight = 420;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        context.fill(startX, startY, startX + panelWidth, startY + panelHeight, 0x90000000);
        context.drawBorder(startX, startY, panelWidth, panelHeight, 0xFFAA00AA);
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lSHADOW §fCLIENT", this.width / 2, startY + 8, 0xFFFFFF);

        context.drawTextWithShadow(this.textRenderer, "§c[!] Модули с [BAN] палятся на серверах", startX + 10, startY + panelHeight - 12, 0xFF5555);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
