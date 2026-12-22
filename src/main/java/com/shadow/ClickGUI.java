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
        int panelWidth = 400;
        int panelHeight = 300;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        int tabY = startY + 5;
        int tabX = startX + 10;

        addTab("Combat", tabX, tabY);
        addTab("Visuals", tabX + 60, tabY);
        addTab("Visuals2", tabX + 120, tabY);
        addTab("Misc", tabX + 180, tabY);
        addTab("Movement", tabX + 240, tabY);

        int contentX = startX + 10;
        int contentY = startY + 35;
        int btnHeight = 18;
        int gap = 4;

        if (currentCategory.equals("Combat")) {
            addButton("KillAura: " + (MainClient.legitAura.isEnabled() ? "ON" : "OFF"), contentX, contentY, 110, () -> {
                MainClient.legitAura.toggle();
                this.clearAndInit();
            });
            addButton("Режим: " + MainClient.legitAura.mode, contentX, contentY + btnHeight + gap, 110, () -> {
                MainClient.legitAura.toggleMode();
                this.clearAndInit();
            });
            addButton("CombatBundle [BAN]: " + (MainClient.combatBundle.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.combatBundle.toggle();
                this.clearAndInit();
            });

            int sliderX = contentX + 140;
            this.addDrawableChild(new Slider(sliderX, contentY, 200, 18, "Радиус", 2.0f, 6.0f, (float) MainClient.legitAura.RANGE, value -> {
                MainClient.legitAura.RANGE = value;
            }));
            this.addDrawableChild(new Slider(sliderX, contentY + btnHeight + gap, 200, 18, "Задержка", 1.0f, 20.0f, (float) MainClient.legitAura.MIN_DELAY, value -> {
                MainClient.legitAura.MIN_DELAY = (int) (float) value;
                if (MainClient.legitAura.MAX_DELAY < MainClient.legitAura.MIN_DELAY) {
                    MainClient.legitAura.MAX_DELAY = MainClient.legitAura.MIN_DELAY + 3;
                }
            }));
        } else if (currentCategory.equals("Visuals")) {
            addButton("Line Radar: " + (MainClient.lineRadar.isEnabled() ? "ON" : "OFF"), contentX, contentY, 110, () -> {
                MainClient.lineRadar.toggle();
                this.clearAndInit();
            });
            addButton("2D Radar: " + (MainClient.radarHack.isEnabled() ? "ON" : "OFF"), contentX, contentY + btnHeight + gap, 110, () -> {
                MainClient.radarHack.toggle();
                this.clearAndInit();
            });
            addButton("TrapRadar: " + (MainClient.trapRadar.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 2, 110, () -> {
                MainClient.trapRadar.toggle();
                this.clearAndInit();
            });
            addButton("NoHurtCam: " + (MainClient.noHurtCam.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 3, 110, () -> {
                MainClient.noHurtCam.toggle();
                this.clearAndInit();
            });
            addButton("TargetESP: " + (MainClient.targetESP.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 4, 110, () -> {
                MainClient.targetESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseESP: " + (MainClient.pulseESP.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 5, 110, () -> {
                MainClient.pulseESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseTracers: " + (MainClient.pulseTracers.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 6, 110, () -> {
                MainClient.pulseTracers.toggle();
                this.clearAndInit();
            });
            addButton("PulseHalo: " + (MainClient.pulseHalo.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 7, 110, () -> {
                MainClient.pulseHalo.toggle();
                this.clearAndInit();
            });
            addButton("ChinaHat: " + (MainClient.chinaHat.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 8, 110, () -> {
                MainClient.chinaHat.toggle();
                this.clearAndInit();
            });
            addButton("VisualsBundle: " + (MainClient.visualsBundle.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 9, 130, () -> {
                MainClient.visualsBundle.toggle();
                this.clearAndInit();
            });
        } else if (currentCategory.equals("Visuals2")) {
            addButton("VisualsBundle2: " + (MainClient.visualsBundle2.isEnabled() ? "ON" : "OFF"), contentX, contentY, 130, () -> {
                MainClient.visualsBundle2.toggle();
                this.clearAndInit();
            });
        } else if (currentCategory.equals("Misc")) {
            addButton("AutoTotem: " + (MainClient.autoTotem.isEnabled() ? "ON" : "OFF"), contentX, contentY, 110, () -> {
                MainClient.autoTotem.toggle();
                this.clearAndInit();
            });
            addButton("AutoSprint: " + (MainClient.autoSprint.isEnabled() ? "ON" : "OFF"), contentX, contentY + btnHeight + gap, 110, () -> {
                MainClient.autoSprint.toggle();
                this.clearAndInit();
            });
            addButton("AutoArmor: " + (MainClient.autoArmor.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 2, 110, () -> {
                MainClient.autoArmor.toggle();
                this.clearAndInit();
            });
        } else if (currentCategory.equals("Movement")) {
            addButton("§cFly [BAN]§r: " + (MainClient.fly.isEnabled() ? "ON" : "OFF"), contentX, contentY, 110, () -> {
                MainClient.fly.toggle();
                this.clearAndInit();
            });
            addButton("NoFall: " + (MainClient.noFall.isEnabled() ? "ON" : "OFF"), contentX, contentY + btnHeight + gap, 110, () -> {
                MainClient.noFall.toggle();
                this.clearAndInit();
            });
            addButton("SafeWalk: " + (MainClient.safeWalk.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 2, 110, () -> {
                MainClient.safeWalk.toggle();
                this.clearAndInit();
            });
            addButton("§cJesus [BAN]§r: " + (MainClient.jesus.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 3, 110, () -> {
                MainClient.jesus.toggle();
                this.clearAndInit();
            });
            addButton("Bridging [BAN]: " + (MainClient.bridging.isEnabled() ? "ON" : "OFF"), contentX, contentY + (btnHeight + gap) * 4, 110, () -> {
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

        int panelWidth = 400;
        int panelHeight = 300;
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
