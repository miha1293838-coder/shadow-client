package com.shadow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class VisualsBundle extends Module {
    private long lastCpsTime = 0;
    private int cps = 0;

    public VisualsBundle() {
        super("VisualsBundle", false);
    }

    public void render(MatrixStack matrices, Camera camera, float tickDelta) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        Vec3d cameraPos = camera.getPos();
        Vec3d playerPos = mc.player.getPos();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float pulse = (float) (Math.sin(System.currentTimeMillis() / 300.0) * 0.5 + 0.5);
        int alpha = 100 + (int) (pulse * 100);

        // 1-6: визуалы по игрокам
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive()) {
                drawBox(buffer, matrix, entity.getBoundingBox(), cameraPos, 170, 0, 255, alpha); // PulseESP
                drawLine(buffer, matrix, playerPos, entity.getPos().add(0, entity.getHeight()/2, 0), cameraPos, 170, 0, 255, alpha); // PulseTracers
                drawCircle(buffer, matrix, entity.getX() - cameraPos.x, entity.getY() - cameraPos.y + 0.05, entity.getZ() - cameraPos.z, 0.5f + pulse * 0.1f, 170, 0, 255, alpha); // PlayerCircles
                drawCircle(buffer, matrix, entity.getX() - cameraPos.x, entity.getY() - cameraPos.y + entity.getHeight() + 0.3, entity.getZ() - cameraPos.z, 0.4f + pulse * 0.1f, 170, 0, 255, alpha); // ChinaHat
                drawLine(buffer, matrix, entity.getPos().add(0, entity.getHeight() + 0.5, 0), entity.getPos().add(0, entity.getHeight() + 3.5, 0), cameraPos, 170, 0, 255, alpha); // VerticalBeam
                drawLine(buffer, matrix, entity.getPos().add(0, 1.5, 0), entity.getPos().add(0, 2.5, 0), cameraPos, 255, 0, 0, alpha); // HealthRings (упрощенно)
                // DirectionLines
                Vec3d look = entity.getRotationVec(1.0f);
                drawLine(buffer, matrix, entity.getEyePos(), entity.getEyePos().add(look.multiply(2.0)), cameraPos, 0, 255, 255, alpha);
                // VelocityLines
                Vec3d vel = entity.getVelocity();
                drawLine(buffer, matrix, entity.getPos(), entity.getPos().add(vel.multiply(5.0)), cameraPos, 255, 255, 0, alpha);
            }
        }

        // 7-8: TargetESP + TargetLine
        if (mc.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity target = hitResult.getEntity();
            if (target instanceof LivingEntity && target != mc.player) {
                drawBox(buffer, matrix, target.getBoundingBox(), cameraPos, 170, 0, 255, 200);
                drawLine(buffer, matrix, playerPos, target.getPos().add(0, target.getHeight()/2, 0), cameraPos, 170, 0, 255, 200);
                drawLine(buffer, matrix, target.getPos(), target.getPos().add(0, 3, 0), cameraPos, 170, 0, 255, 200); // TargetBeam
            }
        }

        // 9-10: MobESP + MobCircles + TracersMobs
        Box mobBox = mc.player.getBoundingBox().expand(30);
        for (MobEntity mob : mc.world.getEntitiesByClass(MobEntity.class, mobBox, e -> e.isAlive())) {
            drawBox(buffer, matrix, mob.getBoundingBox(), cameraPos, 255, 100, 0, alpha);
            drawCircle(buffer, matrix, mob.getX() - cameraPos.x, mob.getY() - cameraPos.y + 0.05, mob.getZ() - cameraPos.z, 0.4f, 255, 100, 0, alpha);
            drawLine(buffer, matrix, playerPos, mob.getPos().add(0, mob.getHeight()/2, 0), cameraPos, 255, 100, 0, alpha);
        }

        // 11: ItemESP + TracersItems
        for (ItemEntity item : mc.world.getEntitiesByClass(ItemEntity.class, mobBox, e -> true)) {
            drawBox(buffer, matrix, item.getBoundingBox(), cameraPos, 255, 255, 0, alpha);
            drawLine(buffer, matrix, playerPos, item.getPos().add(0, 0.2, 0), cameraPos, 255, 255, 0, alpha);
        }

        // 12: ChestESP (радиус 4)
        BlockPos ppos = mc.player.getBlockPos();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos pos = ppos.add(dx, dy, dz);
                    if (mc.world.getBlockState(pos).isOf(Blocks.CHEST) || mc.world.getBlockState(pos).isOf(Blocks.TRAPPED_CHEST)) {
                        drawBox(buffer, matrix, new Box(pos), cameraPos, 0, 255, 0, alpha);
                    }
                }
            }
        }

        // 13: PulseHalo (круг под собой)
        drawCircle(buffer, matrix, playerPos.x - cameraPos.x, playerPos.y - cameraPos.y + 0.05, playerPos.z - cameraPos.z, 0.6f + pulse * 0.2f, 170, 0, 255, alpha);

        // 14: JumpCircles
        if (!mc.player.isOnGround()) {
            drawCircle(buffer, matrix, playerPos.x - cameraPos.x, playerPos.y - cameraPos.y, playerPos.z - cameraPos.z, 0.6f, 170, 0, 255, 150);
        }

        // 15: FootstepCircles
        if (mc.player.isOnGround() && (mc.player.getVelocity().x != 0 || mc.player.getVelocity().z != 0)) {
            drawCircle(buffer, matrix, playerPos.x - cameraPos.x, playerPos.y - cameraPos.y + 0.02, playerPos.z - cameraPos.z, 0.3f, 0, 255, 255, 120);
        }

        // 16: HaloRing (кольцо над собой)
        drawCircle(buffer, matrix, playerPos.x - cameraPos.x, playerPos.y - cameraPos.y + 2.2, playerPos.z - cameraPos.z, 0.5f, 255, 0, 255, alpha);

        // 17: GroundRing (кольцо на земле)
        drawCircle(buffer, matrix, playerPos.x - cameraPos.x, playerPos.y - cameraPos.y + 0.01, playerPos.z - cameraPos.z, 0.8f, 0, 255, 0, alpha);

        // 18: DamageIndicator (кресты над ранеными)
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity living && entity != mc.player && living.isAlive() && living.hurtTime > 0) {
                double x = living.getX() - cameraPos.x;
                double y = living.getY() + living.getHeight() + 0.5 - cameraPos.y;
                double z = living.getZ() - cameraPos.z;
                buffer.vertex(matrix, (float) (x - 0.1), (float) y, (float) z).color(255, 0, 0, 200);
                buffer.vertex(matrix, (float) (x + 0.1), (float) y, (float) z).color(255, 0, 0, 200);
                buffer.vertex(matrix, (float) x, (float) y, (float) (z - 0.1)).color(255, 0, 0, 200);
                buffer.vertex(matrix, (float) x, (float) y, (float) (z + 0.1)).color(255, 0, 0, 200);
            }
        }

        // 19: RadarLines (радиус 20)
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity && entity != mc.player && entity.isAlive() && mc.player.distanceTo(entity) <= 20) {
                drawLine(buffer, matrix, playerPos, entity.getPos().add(0, entity.getHeight()/2, 0), cameraPos, 255, 0, 255, alpha);
            }
        }

        // 20: EntityBoxes (все сущности в радиусе 15)
        Box entBox = mc.player.getBoundingBox().expand(15);
        for (Entity entity : mc.world.getEntitiesByClass(Entity.class, entBox, e -> e != mc.player && e.isAlive())) {
            drawBox(buffer, matrix, entity.getBoundingBox(), cameraPos, 0, 255, 255, 120);
        }

        // 21: EntityLines (линии ко всем сущностям в радиусе 15)
        for (Entity entity : mc.world.getEntitiesByClass(Entity.class, entBox, e -> e != mc.player && e.isAlive())) {
            drawLine(buffer, matrix, playerPos, entity.getPos(), cameraPos, 0, 255, 255, 120);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    // ---------- HUD-визуалы (8 штук) ----------
    public void renderHud(DrawContext context, MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;

        // 22: RainbowHUD
        float hue = (System.currentTimeMillis() % 3000) / 3000f;
        int rainbow = java.awt.Color.HSBtoRGB(hue, 1f, 1f);
        context.drawTextWithShadow(mc.textRenderer, "§lSHADOW CLIENT", 10, 10, rainbow);

        // 23: Watermark
        context.drawTextWithShadow(mc.textRenderer, "§dShadow §fClient §7v1.0", 10, 22, 0xFFFFFF);

        // 24: Coords
        context.drawTextWithShadow(mc.textRenderer, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), 10, 34, 0xFFFFFF);

        // 25: FPS
        context.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), 10, 46, 0xFFFFFF);

        // 26: Ping
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        context.drawTextWithShadow(mc.textRenderer, "Ping: " + ping + " ms", 10, 58, 0xFFFFFF);

        // 27: ArmorHUD
        for (int i = 0; i < 4; i++) {
            ItemStack armor = mc.player.getInventory().getArmorStack(i);
            if (!armor.isEmpty()) context.drawItem(armor, 10 + i * 20, 70);
        }

        // 28: InventoryHUD
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) context.drawItem(stack, 10 + i * 20, 100);
        }

        // 29: TotemCounter
        int totems = 0;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) totems++;
        }
        context.drawTextWithShadow(mc.textRenderer, "Totems: " + totems, 10, 125, 0xFFAA00);

        // 30: CPS (упрощенно)
        if (mc.options.attackKey.isPressed() && System.currentTimeMillis() - lastCpsTime > 50) {
            cps++;
            lastCpsTime = System.currentTimeMillis();
        }
        if (System.currentTimeMillis() - lastCpsTime > 1000) cps = 0;
        context.drawTextWithShadow(mc.textRenderer, "CPS: " + cps, 10, 137, 0xFFFFFF);
    }

    // ---------- Вспомогательные методы ----------
    private void drawBox(BufferBuilder buffer, Matrix4f matrix, Box box, Vec3d cam, int r, int g, int b, int a) {
        double minX = box.minX - cam.x, minY = box.minY - cam.y, minZ = box.minZ - cam.z;
        double maxX = box.maxX - cam.x, maxY = box.maxY - cam.y, maxZ = box.maxZ - cam.z;
        // нижняя грань
        buffer.vertex(matrix, (float)minX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)minZ).color(r,g,b,a);
        // верхняя грань
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)minZ).color(r,g,b,a);
        // рёбра
        buffer.vertex(matrix, (float)minX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)minZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)maxX, (float)maxY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)minY, (float)maxZ).color(r,g,b,a);
        buffer.vertex(matrix, (float)minX, (float)maxY, (float)maxZ).color(r,g,b,a);
    }

    private void drawLine(BufferBuilder buffer, Matrix4f matrix, Vec3d from, Vec3d to, Vec3d cam, int r, int g, int b, int a) {
        buffer.vertex(matrix, (float)(from.x - cam.x), (float)(from.y - cam.y), (float)(from.z - cam.z)).color(r,g,b,a);
        buffer.vertex(matrix, (float)(to.x - cam.x), (float)(to.y - cam.y), (float)(to.z - cam.z)).color(r,g,b,a);
    }

    private void drawCircle(BufferBuilder buffer, Matrix4f matrix, double x, double y, double z, float radius, int r, int g, int b, int a) {
        int segments = 16;
        for (int i = 0; i < segments; i++) {
            double a1 = Math.toRadians(i * 360.0 / segments);
            double a2 = Math.toRadians((i + 1) * 360.0 / segments);
            buffer.vertex(matrix, (float)(x + Math.cos(a1) * radius), (float)y, (float)(z + Math.sin(a1) * radius)).color(r,g,b,a);
            buffer.vertex(matrix, (float)(x + Math.cos(a2) * radius), (float)y, (float)(z + Math.sin(a2) * radius)).color(r,g,b,a);
        }
    }
}
