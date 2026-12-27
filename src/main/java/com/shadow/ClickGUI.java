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

        int panelWidth = 640;
        int panelHeight = 400;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        int tabY = startY + 10;
        int tabX = startX + 15;

        addTab("Combat", tabX, tabY);
        addTab("Visuals", tabX + 60, tabY);
        addTab("Visuals2", tabX + 120, tabY);
        addTab("Misc", tabX + 180, tabY);
        addTab("Movement", tabX + 240, tabY);

        int col1X = startX + 15;
        int col2X = startX + 185;
        int col3X = startX + 375;
        int contentY = startY + 45;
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

            int sliderX = col3X;
            this.addDrawableChild(new Slider(sliderX, contentY, 200, 18, "Радиус", 2.0f, 6.0f, (float) MainClient.legitAura.RANGE, value -> {
                MainClient.legitAura.RANGE = value;
            }));
            this.addDrawableChild(new Slider(sliderX, contentY + (btnHeight + gap), 200, 18, "Задержка", 1.0f, 20.0f, (float) MainClient.legitAura.MIN_DELAY, value -> {
                MainClient.legitAura.MIN_DELAY = (int) (float) value;
                if (MainClient.legitAura.MAX_DELAY < MainClient.legitAura.MIN_DELAY) {
                    MainClient.legitAura.MAX_DELAY = MainClient.legitAura.MIN_DELAY + 3;
                }
            }));

        } else if (currentCategory.equals("Visuals")) {
            addButton("2D Radar: " + (MainClient.radarHack.isEnabled() ? "ON" : "OFF"), col1X, contentY, 130, () -> {
                MainClient.radarHack.toggle();
                this.clearAndInit();
            });
            addButton("TrapRadar: " + (MainClient.trapRadar.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.trapRadar.toggle();
                this.clearAndInit();
            });
            addButton("NoHurtCam: " + (MainClient.noHurtCam.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.noHurtCam.toggle();
                this.clearAndInit();
            });
            addButton("TargetESP: " + (MainClient.targetESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.targetESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseESP: " + (MainClient.pulseESP.isEnabled() ? "ON" : "OFF"), col1X, contentY + (btnHeight + gap) * 4, 130, () -> {
                MainClient.pulseESP.toggle();
                this.clearAndInit();
            });
            addButton("PulseHalo: " + (MainClient.pulseHalo.isEnabled() ? "ON" : "OFF"), col2X, contentY, 130, () -> {
                MainClient.pulseHalo.toggle();
                this.clearAndInit();
            });
            addButton("ChinaHat: " + (MainClient.chinaHat.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.chinaHat.toggle();
                this.clearAndInit();
            });
            addButton("DancingCat: " + (MainClient.dancingCat.isEnabled() ? "ON" : "OFF"), col2X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.dancingCat.toggle();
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

            addButton("OutlineESP: " + (MainClient.visualsBundle2.outlineESP ? "ON" : "OFF"), col3X, contentY, 130, () -> {
                MainClient.visualsBundle2.outlineESP = !MainClient.visualsBundle2.outlineESP;
                this.clearAndInit();
            });
            addButton("HealthBar: " + (MainClient.visualsBundle2.healthBar ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap), 130, () -> {
                MainClient.visualsBundle2.healthBar = !MainClient.visualsBundle2.healthBar;
                this.clearAndInit();
            });
            addButton("TargetRing: " + (MainClient.visualsBundle2.targetRing ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap) * 2, 130, () -> {
                MainClient.visualsBundle2.targetRing = !MainClient.visualsBundle2.targetRing;
                this.clearAndInit();
            });
            addButton("Trail: " + (MainClient.visualsBundle2.trail ? "ON" : "OFF"), col3X, contentY + (btnHeight + gap) * 3, 130, () -> {
                MainClient.visualsBundle2.trail = !MainClient.visualsBundle2.trail;
                this.clearAndInit();
            });

            this.addDrawableChild(new Slider(col1X, contentY + (btnHeight + gap) * 5, 200, 18, "Скорость пульса", 0.5f, 2.0f, MainClient.visualsBundle2.pulseSpeed, value -> {
                MainClient.visualsBundle2.pulseSpeed = value;
            }));
            this.addDrawableChild(new Slider(col2X, contentY + (btnHeight + gap) * 5, 200, 18, "Дистанция", 20.0f, 100.0f, MainClient.visualsBundle2.maxDistance, value -> {
                MainClient.visualsBundle2.maxDistance = value;
            }));
            this.addDrawableChild(new Slider(col1X, contentY + (btnHeight + gap) * 6, 200, 18, "Цвет", 0.0f, 1.0f, MainClient.hue, value -> {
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
                .dimensions(this.width / 2 - 50, startY + panelHeight - 30, 100, 20).build());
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

    // === LIQUID GLASS РЕНДЕР ===
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнение фона
        this.renderBackground(context, mouseX, mouseY, delta);

        int panelWidth = 640;
        int panelHeight = 400;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        // Плавное появление (0..1 за 250мс)
        float appear = Math.min(1f, (System.currentTimeMillis() - openTime) / 250f);

        // Тень под панелью
        context.fill(startX + 4, startY + 4, startX + panelWidth + 4, startY + panelHeight + 4, 0x40000000);

        // Основной фон (стекло) — полупрозрачный тёмный
        context.fill(startX, startY, startX + panelWidth, startY + panelHeight, 0xB0000000);

        // Блик сверху (как у стекла) — полупрозрачная белая полоса
        context.fill(startX + 10, startY + 2, startX + panelWidth - 10, startY + 6, 0x30FFFFFF);

        // Переливающаяся рамка (радуга)
        float hue = (System.currentTimeMillis() % 3000) / 3000f;
        int r = (int)(Math.sin(hue * Math.PI * 2) * 127 + 128);
        int g = (int)(Math.sin((hue + 0.33f) * Math.PI * 2) * 127 + 128);
        int b = (int)(Math.sin((hue + 0.66f) * Math.PI * 2) * 127 + 128);
        int border = 0xFF000000 | (r << 16) | (g << 8) | b;
        context.drawBorder(startX, startY, panelWidth, panelHeight, border);

        // Заголовок (с градиентом/переливом)
        String title = "SHADOW CLIENT";
        int titleWidth = this.textRenderer.getWidth(title);
        int titleX = this.width / 2 - titleWidth / 2;
        int titleY = startY + 10;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            int col = java.awt.Color.HSBtoRGB((hue + i * 0.06f) % 1f, 1f, 1f);
            context.drawTextWithShadow(this.textRenderer, ch, titleX, titleY, col);
            titleX += this.textRenderer.getWidth(ch);
        }

        // Предупреждение [BAN] внизу
        context.drawTextWithShadow(this.textRenderer, "§c[!] Модули с [BAN] палятся на серверах", startX + 10, startY + panelHeight - 12, 0xFF5555);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
