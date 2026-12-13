package com.shadow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClickGUI extends Screen {
    private String currentCategory = "Combat"; // Текущая вкладка

    public ClickGUI() { super(Text.literal("Shadow Client")); }

    @Override
    protected void init() {
        int panelWidth = 400;
        int panelHeight = 250;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        // --- ВЕРХНЯЯ ПАНЕЛЬ С ВКЛАДКАМИ ---
        int tabY = startY + 5;
        int tabX = startX + 10;
        
        addTab("Combat", tabX, tabY);
        addTab("Visuals", tabX + 60, tabY);
        addTab("Misc", tabX + 120, tabY);

        // --- КОНТЕНТ (ЗАВИСИТ ОТ ВКЛАДКИ) ---
        int contentX = startX + 10;
        int contentY = startY + 30;
        int colWidth = 120;
        int btnHeight = 18;
        int gap = 4;

        if (currentCategory.equals("Combat")) {
            // Кнопка включения ауры
            addButton("KillAura: " + (MainClient.legitAura.isEnabled() ? "ON" : "OFF"), contentX, contentY, 110, () -> {
                MainClient.legitAura.toggle();
                this.clearAndInit();
            });
            
            // Кнопка режима
            addButton("Режим: " + MainClient.legitAura.mode, contentX, contentY + btnHeight + gap, 110, () -> {
                MainClient.legitAura.toggleMode();
                this.clearAndInit();
            });

            // Слайдеры (справа от кнопок)
            int sliderX = contentX + 130;
            this.addDrawableChild(new Slider(sliderX, contentY, 200, 18, "Радиус", 2.0f, 6.0f, (float) MainClient.legitAura.RANGE, value -> {
                MainClient.legitAura.RANGE = value;
            }));
            
            this.addDrawableChild(new Slider(sliderX, contentY + btnHeight + gap, 200, 18, "Задержка", 1.0f, 15.0f, (float) MainClient.legitAura.MIN_DELAY, value -> {
                MainClient.legitAura.MIN_DELAY = (int) value;
                if (MainClient.legitAura.MAX_DELAY < MainClient.legitAura.MIN_DELAY) {
                    MainClient.legitAura.MAX_DELAY = MainClient.legitAura.MIN_DELAY + 5;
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
        }

        // Кнопка закрытия внизу
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
                .dimensions(this.width / 2 - 50, startY + panelHeight - 25, 100, 20).build());
    }

    // Вспомогательный метод для создания вкладок
    private void addTab(String name, int x, int y) {
        // Если вкладка активна, делаем ее фиолетовой, иначе серой
        int color = currentCategory.equals(name) ? 0xFFAA00AA : 0xFF555555;
        
        ButtonWidget tab = ButtonWidget.builder(Text.literal(name), b -> {
            currentCategory = name;
            this.clearAndInit(); // Перезагружаем меню
        }).dimensions(x, y, 50, 16).build();
        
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
        int panelHeight = 250;
        int startX = (this.width - panelWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        // Рисуем основную панель
        context.fill(startX, startY, startX + panelWidth, startY + panelHeight, 0x90000000);
        context.drawBorder(startX, startY, panelWidth, panelHeight, 0xFFAA00AA);

        // Заголовок
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lSHADOW §fCLIENT", this.width / 2, startY + 5, 0xFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean shouldPause() { return false; }
}
