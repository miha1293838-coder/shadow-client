package com.shadow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.awt.Color;

public class ClickGUI extends Screen {
    private String currentCategory = "Combat";
    private long openTime = 0;

    public ClickGUI() {
        super(Text.literal("Shadow Client"));
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();

        int panelWidth = 680;
        int panelHeight = 420;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        int sidebarW = 130;
        int tabY = startY + 45;
        int tabX = startX + 12;

        addTab("Combat", tabX, tabY);
        addTab("Visuals", tabX, tabY + 26);
        addTab("Visuals2", tabX, tabY + 52);
        addTab("Misc", tabX, tabY + 78);
        addTab("Movement", tabX, tabY + 104);

        int col1X = startX + sidebarW + 15;
        int col2X = col1X + 170;
        int col3X = col1X + 350;
        int contentY = startY + 55;
        int btnHeight = 18;
        int gap = 5;

        if (currentCategory.equals("Combat")) {
            addButton("KillAura: " + (MainClient.legitAura.isEnabled() ? "ON" : "OFF"), col1X, contentY, 150, () -> {
                MainClient.legitAura.toggle();
                this.clearAndInit();
            });
            addButton("Режим: " + MainClient.legitAura.mode, col1X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.legitAura.toggleMode();
                this.clearAndInit();
            });
            addButton("CombatBundle: " + (MainClient.combatBundle.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.combatBundle.toggle();
                this.clearAndInit();
            });
            addButton("AutoClicker: " + (MainClient.combatBundle.autoClicker ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 150, () -> {
                MainClient.combatBundle.autoClicker = !MainClient.combatBundle.autoClicker;
                this.clearAndInit();
            });
            addButton("Criticals: " + (MainClient.combatBundle.criticals ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 150, () -> {
                MainClient.combatBundle.criticals = !MainClient.combatBundle.criticals;
                this.clearAndInit();
            });
            addButton("Velocity: " + (MainClient.combatBundle.velocity ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 5, 150, () -> {
                MainClient.combatBundle.velocity = !MainClient.combatBundle.velocity;
                this.clearAndInit();
            });

            addButton("AutoTotem: " + (MainClient.combatBundle.autoTotem ? "ON" : "OFF"), col2X, contentY, 150, () -> {
                MainClient.combatBundle.autoTotem = !MainClient.combatBundle.autoTotem;
                this.clearAndInit();
            });
            addButton("AutoHeal: " + (MainClient.combatBundle.autoHeal ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.combatBundle.autoHeal = !MainClient.combatBundle.autoHeal;
                this.clearAndInit();
            });
            addButton("AutoTool: " + (MainClient.combatBundle.autoTool ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.combatBundle.autoTool = !MainClient.combatBundle.autoTool;
                this.clearAndInit();
            });
            addButton("AutoRespawn: " + (MainClient.combatBundle.autoRespawn ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, 150, () -> {
                MainClient.combatBundle.autoRespawn = !MainClient.combatBundle.autoRespawn;
                this.clearAndInit();
            });

            this.addDrawableChild(new Slider(col3X, contentY, 180, 18, "Радиус", 2.0f, 6.0f, (float) MainClient.legitAura.RANGE, value -> {
                MainClient.legitAura.RANGE = value;
            }));
            this.addDrawableChild(new Slider(col3X, contentY + (btnHeight + gap), 180, 18, "Задержка", 1.0f, 20.0f, (float) MainClient.legitAura.MIN_DELAY, value -> {
                MainClient.legitAura.MIN_DELAY = (int) (float) value;
                if (MainClient.legitAura.MAX_DELAY < MainClient.legitAura.MIN_DELAY) {
                    MainClient.legitAura.MAX_DELAY = MainClient.legitAura.MIN_DELAY + 3;
                }
            }));

        } else if (currentCategory.equals("Visuals")) {
            addButton("2D Radar: " + (MainClient.radarHack.isEnabled() ? "ON" : "OFF"), col1X, contentY, 150, () -> {
                MainClient.radarHack.toggle();
                this.clearAndInit();
            });
            addButton("TrapRadar: " + (MainClient.trapRadar.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.trapRadar.toggle();
                this.clearAndInit();
            });
            addButton("NoHurtCam: " + (MainClient.noHurtCam.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.noHurtCam.toggle();
                this.clearAndInit();
            });
            addButton("TargetESP: " + (MainClient.targetESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 150, () -> {
                MainClient.targetESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseESP: " + (MainClient.pulseESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 150, () -> {
                MainClient.pulseESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseHalo: " + (MainClient.pulseHalo.isEnabled() ? "ON" : "OFF"), col2X, contentY, 150, () -> {
                MainClient.pulseHalo.toggle();
                this.clearAndInit();
            });
            addButton("ChinaHat: " + (MainClient.chinaHat.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.chinaHat.toggle();
                this.clearAndInit();
            });
            addButton("DancingCat: " + (MainClient.dancingCat.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.dancingCat.toggle();
                this.clearAndInit();
            });

        } else if (currentCategory.equals("Visuals2")) {
            addButton("VisualsBundle2: " + (MainClient.visualsBundle2.isEnabled() ? "ON" : "OFF"), col1X, contentY, 150, () -> {
                MainClient.visualsBundle2.toggle();
                this.clearAndInit();
            });
            addButton("PulseESP: " + (MainClient.visualsBundle2.pulseESP ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.visualsBundle2.pulseESP = !MainClient.visualsBundle2.pulseESP;
                this.clearAndInit();
            });
            addButton("TargetESP: " + (MainClient.visualsBundle2.targetESP ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.visualsBundle2.targetESP = !MainClient.visualsBundle2.targetESP;
                this.clearAndInit();
            });
            addButton("ChinaHat: " + (MainClient.visualsBundle2.chinaHat ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 150, () -> {
                MainClient.visualsBundle2.chinaHat = !MainClient.visualsBundle2.chinaHat;
                this.clearAndInit();
            });
            addButton("PulseHalo: " + (MainClient.visualsBundle2.pulseHalo ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 150, () -> {
                MainClient.visualsBundle2.pulseHalo = !MainClient.visualsBundle2.pulseHalo;
                this.clearAndInit();
            });

            addButton("JumpCircles: " + (MainClient.visualsBundle2.jumpCircles ? "ON" : "OFF"), col2X, contentY, 150, () -> {
                MainClient.visualsBundle2.jumpCircles = !MainClient.visualsBundle2.jumpCircles;
                this.clearAndInit();
            });
            addButton("DamageInd: OFF", col2X, contentY + (btnHeight + gap), 150, () -> {
                this.clearAndInit();
            });
            addButton("HeldGlow: " + (MainClient.visualsBundle2.heldGlow ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.visualsBundle2.heldGlow = !MainClient.visualsBundle2.heldGlow;
                this.clearAndInit();
            });
            addButton("Rainbow: " + (MainClient.visualsBundle2.rainbow ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 3, 150, () -> {
                MainClient.visualsBundle2.rainbow = !MainClient.visualsBundle2.rainbow;
                this.clearAndInit();
            });

            addButton("OutlineESP: " + (MainClient.visualsBundle2.outlineESP ? "ON" : "OFF"), col3X, contentY, 150, () -> {
                MainClient.visualsBundle2.outlineESP = !MainClient.visualsBundle2.outlineESP;
                this.clearAndInit();
            });
            addButton("HealthBar: " + (MainClient.visualsBundle2.healthBar ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.visualsBundle2.healthBar = !MainClient.visualsBundle2.healthBar;
                this.clearAndInit();
            });
            addButton("TargetRing: " + (MainClient.visualsBundle2.targetRing ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.visualsBundle2.targetRing = !MainClient.visualsBundle2.targetRing;
                this.clearAndInit();
            });
            addButton("Trail: " + (MainClient.visualsBundle2.trail ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap) * 3, 150, () -> {
                MainClient.visualsBundle2.trail = !MainClient.visualsBundle2.trail;
                this.clearAndInit();
            });

            addButton("HandShader: " + shaderName(HandShader.mode), col3X, contentY + (btnHeight + gap) * 4, 150, () -> {
                HandShader.mode = (HandShader.mode + 1) % 5;
                this.clearAndInit();
            });

            this.addDrawableChild(new Slider(col1X, contentY + (btnHeight + gap) * 5, 180, 18, "Скорость пульса", 0.5f, 2.0f, MainClient.visualsBundle2.pulseSpeed, value -> {
                MainClient.visualsBundle2.pulseSpeed = value;
            }));
            this.addDrawableChild(new Slider(col2X, contentY + (btnHeight + gap) * 5, 180, 18, "Дистанция", 20.0f, 100.0f, MainClient.visualsBundle2.maxDistance, value -> {
                MainClient.visualsBundle2.maxDistance = value;
            }));
            this.addDrawableChild(new Slider(col1X, contentY + (btnHeight + gap) * 6, 180, 18, "Цвет", 0.0f, 1.0f, MainClient.hue, value -> {
                MainClient.hue = value;
            }));

        } else if (currentCategory.equals("Misc")) {
            addButton("AutoTotem: " + (MainClient.autoTotem.isEnabled() ? "ON" : "OFF"), col1X, contentY, 150, () -> {
                MainClient.autoTotem.toggle();
                this.clearAndInit();
            });
            addButton("AutoSprint: " + (MainClient.autoSprint.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.autoSprint.toggle();
                this.clearAndInit();
            });
            addButton("AutoArmor: " + (MainClient.autoArmor.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.autoArmor.toggle();
                this.clearAndInit();
            });

            addButton("KillEffects: " + (MainClient.killEffects.isEnabled() ? "ON" : "OFF"), col2X, contentY, 150, () -> {
                MainClient.killEffects.toggle();
                this.clearAndInit();
            });
            addButton("KillSound: " + (MainClient.killSound.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.killSound.toggle();
                this.clearAndInit();
            });

        } else if (currentCategory.equals("Movement")) {
            addButton("§cFly [BAN]§r: " + (MainClient.fly.isEnabled() ? "ON" : "OFF"), col1X, contentY, 150, () -> {
                MainClient.fly.toggle();
                this.clearAndInit();
            });
            addButton("NoFall: " + (MainClient.noFall.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 150, () -> {
                MainClient.noFall.toggle();
                this.clearAndInit();
            });
            addButton("SafeWalk: " + (MainClient.safeWalk.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 150, () -> {
                MainClient.safeWalk.toggle();
                this.clearAndInit();
            });
            addButton("§cJesus [BAN]§r: " + (MainClient.jesus.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 150, () -> {
                MainClient.jesus.toggle();
                this.clearAndInit();
            });
            addButton("Bridging [BAN]: " + (MainClient.bridging.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 150, () -> {
                MainClient.bridging.toggle();
                this.clearAndInit();
            });
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
                .dimensions(this.width / 2 - 50, startY + panelHeight - 30, 100, 20).build());
    }

    private void addTab(String name, int x, int y) {
        ButtonWidget tab = ButtonWidget.builder(Text.literal(name), b -> {
            currentCategory = name;
            this.clearAndInit();
        }).dimensions(x, y, 110, 22).build();
        this.addDrawableChild(tab);
    }

    private void addButton(String name, int x, int y, int width, Runnable action) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(x, y, width, 18).build());
    }

    private String shaderName(int mode) {
        return switch (mode) {
            case 0 -> "Fire";
            case 1 -> "Water";
            case 2 -> "Rainbow";
            case 3 -> "Pulse";
            default -> "Off";
        };
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int panelWidth = 680;
        int panelHeight = 420;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;
        int sidebarW = 130;

        float hue = (System.currentTimeMillis() % 3000) / 3000f;
        int r = (int)(Math.sin(hue * Math.PI * 2) * 127 + 128);
        int g = (int)(Math.sin((hue + 0.33f) * Math.PI * 2) * 127 + 128);
        int b = (int)(Math.sin((hue + 0.66f) * Math.PI * 2) * 127 + 128);
        int border = 0xFF000000 | (r << 16) | (g << 8) | b;

        // Тень
        context.fill(startX + 6, startY + 6, startX + panelWidth + 6, startY + panelHeight + 6, 0x55000000);

        // Стекло (несколько слоёв для имитации блюра)
        context.fill(startX, startY, startX + panelWidth, startY + panelHeight, 0xC0101018);
        context.fill(startX + 2, startY + 2, startX + panelWidth - 2, startY + panelHeight - 2, 0x80161A22);
        context.fill(startX + 4, startY + 4, startX + panelWidth - 4, startY + panelHeight - 4, 0x401E242E);

        // Блик сверху
        context.fill(startX + 12, startY + 3, startX + panelWidth - 12, startY + 7, 0x40FFFFFF);
        context.fill(startX + 12, startY + 8, startX + panelWidth - 12, startY + 9, 0x20FFFFFF);

        // Радужная рамка
        context.drawBorder(startX, startY, panelWidth, panelHeight, border);

        // Сайдбар
        context.fill(startX + 6, startY + 35, startX + sidebarW, startY + panelHeight - 10, 0x70101018);
        context.drawBorder(startX + 6, startY + 35, sidebarW - 6, panelHeight - 45, 0x50FFFFFF);

        // Заголовок
        String title = "SHADOW CLIENT";
        int titleWidth = this.textRenderer.getWidth(title);
        int titleX = startX + (panelWidth - titleWidth) / 2;
        int titleY = startY + 12;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            int col = Color.HSBtoRGB((hue + i * 0.06f) % 1f, 1f, 1f);
            context.drawTextWithShadow(this.textRenderer, ch, titleX, titleY, col);
            titleX += this.textRenderer.getWidth(ch);
        }

        // Предупреждение
        context.drawTextWithShadow(this.textRenderer, "§c[!] Модули с [BAN] палятся на серверах", startX + 10, startY + panelHeight - 12, 0xFF5555);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
