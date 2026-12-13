package com.shadow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClickGUI extends Screen {
    public ClickGUI() { 
        super(Text.literal("Shadow Menu")); 
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 100;

        // Кнопки модулей
        addButton("KillAura [" + (MainClient.legitAura.isEnabled() ? "ON" : "OFF") + "]", x, y, () -> {
            MainClient.legitAura.toggle();
            this.clearAndInit();
        });
        
        addButton("Режим: " + MainClient.legitAura.mode, x, y + 25, () -> {
            MainClient.legitAura.toggleMode();
            this.clearAndInit(); 
        });
        
        addButton("AutoTotem [" + (MainClient.autoTotem.isEnabled() ? "ON" : "OFF") + "]", x, y + 50, () -> {
            MainClient.autoTotem.toggle();
            this.clearAndInit();
        });
        
        addButton("AutoSprint [" + (MainClient.autoSprint.isEnabled() ? "ON" : "OFF") + "]", x, y + 75, () -> {
            MainClient.autoSprint.toggle();
            this.clearAndInit();
        });
        
        addButton("AutoArmor [" + (MainClient.autoArmor.isEnabled() ? "ON" : "OFF") + "]", x, y + 100, () -> {
            MainClient.autoArmor.toggle();
            this.clearAndInit();
        });
        
        addButton("Line Radar [" + (MainClient.lineRadar.isEnabled() ? "ON" : "OFF") + "]", x, y + 125, () -> {
            MainClient.lineRadar.toggle();
            this.clearAndInit();
        });
        
        addButton("2D Radar [" + (MainClient.radarHack.isEnabled() ? "ON" : "OFF") + "]", x, y + 150, () -> {
            MainClient.radarHack.toggle();
            this.clearAndInit();
        });
        
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
                .dimensions(x, y + 185, 200, 20).build());
    }

    private void addButton(String name, int x, int y, Runnable action) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(x, y, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемняем фон
        this.renderBackground(context, mouseX, mouseY, delta);
        
        // Красивая рамка меню (квадрат)
        int x = this.width / 2 - 110;
        int y = this.height / 2 - 120;
        context.fill(x, y, x + 220, y + 330, 0x90000000); // Темный полупрозрачный фон
        context.drawBorder(x, y, 220, 330, 0xFFAA00AA); // Фиолетовая рамка

        // Заголовок
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lShadow §fClient", this.width / 2, y + 10, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "§7v1.0.0", this.width / 2, y + 25, 0xAAAAAA);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean shouldPause() { return false; }
}
