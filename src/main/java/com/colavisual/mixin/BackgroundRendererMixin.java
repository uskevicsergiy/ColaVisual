package com.colavisual.mixin;

import com.colavisual.module.ModuleManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("RETURN"))
    private static void onApplyFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (ModuleManager.isEnabled("Custom Fog")) {
            RenderSystem.setShaderFogColor(0.28f, 0.12f, 0.08f);
            RenderSystem.setShaderFogStart(8.0f);
            RenderSystem.setShaderFogEnd(48.0f);
        }
    }
}
