package com.shadow.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shadow.HandShader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Set;

@Mixin(value = HeldItemRenderer.class, priority = 2000)
public class HeldItemRendererMixin {

    private static final Defines EMPTY_DEFINES = new Defines(Map.of(), Set.of());

    private static final ShaderProgramKey FIRE_KEY =
            new ShaderProgramKey(Identifier.of("shadowclient", "hand_fire"), VertexFormats.POSITION_COLOR_TEXTURE, EMPTY_DEFINES);
    private static final ShaderProgramKey WATER_KEY =
            new ShaderProgramKey(Identifier.of("shadowclient", "hand_water"), VertexFormats.POSITION_COLOR_TEXTURE, EMPTY_DEFINES);
    private static final ShaderProgramKey RAINBOW_KEY =
            new ShaderProgramKey(Identifier.of("shadowclient", "hand_rainbow"), VertexFormats.POSITION_COLOR_TEXTURE, EMPTY_DEFINES);
    private static final ShaderProgramKey PULSE_KEY =
            new ShaderProgramKey(Identifier.of("shadowclient", "hand_pulse"), VertexFormats.POSITION_COLOR_TEXTURE, EMPTY_DEFINES);

    private static ShaderProgramKey currentKey() {
        if (!HandShader.isActive()) return null;
        return switch (HandShader.mode) {
            case 0 -> FIRE_KEY;
            case 1 -> WATER_KEY;
            case 2 -> RAINBOW_KEY;
            case 3 -> PULSE_KEY;
            default -> null;
        };
    }

    private static void applyShader() {
        ShaderProgramKey key = currentKey();
        if (key == null) return;
        RenderSystem.setShader(key);
        try {
            RenderSystem.setShaderUniform("GlowTime", (System.currentTimeMillis() % 100000L) / 1000f);
        } catch (Throwable ignored) {}
    }

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void shadow$beforeRenderItem(
            net.minecraft.entity.LivingEntity entity,
            ItemStack stack,
            ModelTransformationMode mode,
            boolean leftHanded,
            MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity != mc.player) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        applyShader();
    }

    @Inject(method = "renderArmHoldingItem", at = @At("HEAD"))
    private void shadow$beforeArm(MatrixStack matrices,
                                  net.minecraft.client.render.VertexConsumerProvider vertexConsumers,
                                  int light,
                                  float equipProgress,
                                  float swingProgress,
                                  Arm arm,
                                  CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        applyShader();
    }
}
