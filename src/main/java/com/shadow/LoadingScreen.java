package com.shadow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.awt.Color;
import java.util.Random;

public class LoadingScreen extends Screen {
    public static boolean enabled = true;

    private long startTime;
    private boolean done;
    private final Random rnd = new Random();

    private final float[] sx = new float[80];
    private final float[] sy = new float[80];
    private final float[] sp = new float[80];
    private final float[] ss = new float[80];

    public LoadingScreen() {
        super(Text.literal("Загрузка"));
        for (int i = 0; i < 80; i++) {
            sx[i] = rnd.nextFloat();
            sy[i] = rnd.nextFloat();
            sp[i] = 0.0004f + rnd.nextFloat() * 0.0012f;
            ss[i] = 1.5f + rnd.nextFloat() * 2.5f;
        }
    }

    @Override
    protected void init() {
        startTime = System.currentTimeMillis();
        done = false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!enabled) {
            if (this.client != null) this.client.setScreen(null);
            return;
        }

        int w = this.width;
        int h = this.height;
        long now = System.currentTimeMillis();

        // Небо: тёмно-синий -> синий -> снег
        for (int y = 0; y < h; y++) {
            float t = (float) y / h;
            int col = t < 0.6f
                    ? lerp(0xFF0B1A2E, 0xFF1E3A5F, t / 0.6f)
                    : lerp(0xFF1E3A5F, 0xFFE8F4FF, (t - 0.6f) / 0.4f);
            ctx.fill(0, y, w, y + 1, col);
        }

        // Горы
        int baseY = (int) (h * 0.58);
        for (int x = 0; x < w; x++) {
            float fx = (float) x / w;
            int mh = (int) (Math.sin(fx * Math.PI * 2.2) * 40 + Math.sin(fx * 7.0) * 18);
            int top = baseY - Math.abs(mh) - 20;
            ctx.fill(x, top, x + 1, h, 0xFF13243A);
        }

        // Ёлки
        int treeCount = 12;
        for (int i = 0; i < treeCount; i++) {
            int tx = (int) ((i + 0.5f) / treeCount * w);
            int th = 50 + (i % 3) * 20;
            int ty = (int) (h * 0.62) - th;
            drawTree(ctx, tx, ty, 20, th);
        }

        // Снежинки
        for (int i = 0; i < sx.length; i++) {
            float y = (sy[i] + (now % 100000L) * sp[i]) % 1f;
            float x = (sx[i] + (float) Math.sin(now * 0.001 + i) * 0.01f) % 1f;
            int px = (int) (x * w);
            int py = (int) (y * h);
            int s = (int) ss[i];
            ctx.fill(px, py, px + s, py + s, 0xCCFFFFFF);
        }

        // Затемнение
        ctx.fill(0, 0, w, h, 0x33000000);

        // Заголовок
        String title = "ТЕНЕВОЙ КЛИЕНТ";
        int tw = this.textRenderer.getWidth(title);
        ctx.drawTextWithShadow(this.textRenderer, title, (w - tw) / 2, h / 2 - 40, 0xFFFFFF);

        // Прогресс
        float progress = Math.min(1f, (now - startTime) / 3500f);
        int barW = Math.min(420, w - 80);
        int barH = 8;
        int barX = (w - barW) / 2;
        int barY = h / 2 + 10;

        ctx.fill(barX - 2, barY - 2, barX + barW + 2, barY + barH + 2, 0xAA000000);

        int fillW = (int) (barW * progress);
        for (int i = 0; i < fillW; i++) {
            float hue = ((now % 3000L) / 3000f + (float) i / barW) % 1f;
            int col = 0xFF000000 | Color.HSBtoRGB(hue, 1f, 1f);
            ctx.fill(barX + i, barY, barX + i + 1, barY + barH, col);
        }

        String pct = (int) (progress * 100) + "%";
        int pw = this.textRenderer.getWidth(pct);
        ctx.drawTextWithShadow(this.textRenderer, pct, (w - pw) / 2, barY + barH + 8, 0xFFFFFF);

        String sub = "Shadow Client 1.21.4";
        int sw = this.textRenderer.getWidth(sub);
        ctx.drawTextWithShadow(this.textRenderer, sub, (w - sw) / 2, barY + barH + 22, 0xAAAAAA);

        if (progress >= 1f && !done) {
            done = true;
            this.client.setScreen(null);
        }
    }

    private void drawTree(DrawContext ctx, int cx, int topY, int halfW, int height) {
        int layers = 4;
        for (int l = 0; l < layers; l++) {
            int y0 = topY + (height * l) / layers;
            int y1 = topY + (height * (l + 1)) / layers;
            int w = halfW * (l + 1) / layers + 4;
            ctx.fill(cx - w, y0, cx + w, y1, 0xFF0A1A12);
        }
        ctx.fill(cx - 3, topY + height, cx + 3, topY + height + 12, 0xFF2A1A10);
    }

    private int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    @Override
    public boolean shouldPause() { return false; }
}
