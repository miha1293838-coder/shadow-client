package com.shadow.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shadow.HandShader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void shadow$beforeRenderItem(net.minecraft.entity.LivingEntity entity, ItemStack stack,
                                         net.minecraft.client.render.model.json.ModelTransformationMode mode,
                                         boolean leftHanded, MatrixStack matrices,
                                         net.minecraft.client.render.VertexConsumerProvider vertexConsumers,
                                         int light, CallbackInfo ci) {
        if (!HandShader.isActive()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity != mc.player) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;

        Identifier id = HandShader.current();
        if (id == null) return;

        try {
            ShaderProgram program = mc.getShaderLoader().getOrCreateProgram(id);
            if (program != null) RenderSystem.setShader(() -> program);
        } catch (Throwable ignored) {}
    }
}
