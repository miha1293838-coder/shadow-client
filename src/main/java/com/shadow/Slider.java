package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class Slider extends ButtonWidget {
    private final float min;
    private final float max;
    private float value;
    private final java.util.function.Consumer<Float> onChange;
    private boolean dragging = false;

    public Slider(int x, int y, int width, int height, String text, float min, float max, float initialValue, java.util.function.Consumer<Float> onChange) {
        super(x, y, width, height, Text.literal(text + ": " + String.format("%.1f", initialValue)), b -> {}, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
        this.min = min;
        this.max = max;
        this.value = initialValue;
        this.onChange = onChange;
    }

    // В 1.21.4 вместо render() используется renderWidget()
    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        if (this.dragging) {
            this.setValueFromMouse(mouseX);
        }

        // Фон кнопки
        context.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, 0xFF333333);
        
        // Заполнение (ползунок)
        float percent = (value - min) / (max - min);
        int fillWidth = (int) (this.width * percent);
        context.fill(this.getX(), this.getY(), this.getX() + fillWidth, this.getY() + this.height, 0xFFAA00AA);

        // Текст по центру
        String text = this.getMessage().getString();
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text, this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.isMouseOver(mouseX, mouseY)) {
            this.dragging = true;
            this.setValueFromMouse(mouseX);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void setValueFromMouse(double mouseX) {
        float percent = (float) ((mouseX - this.getX()) / this.width);
        percent = Math.max(0, Math.min(1, percent));
        this.value = min + (max - min) * percent;
        
        String baseText = this.getMessage().getString().split(":")[0];
        this.setMessage(Text.literal(baseText + ": " + String.format("%.1f", value)));
        this.onChange.accept(value);
    }
}
