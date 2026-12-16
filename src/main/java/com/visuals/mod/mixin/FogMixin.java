package com.visuals.mod.mixin;

import com.visuals.mod.Cfg;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.render.fog.FogRenderer")
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private static void visuals$fog(CallbackInfoReturnable<Vector4f> cir) {
        if (Cfg.I.customFog) {
            cir.setReturnValue(new Vector4f(Cfg.I.fogR / 255f, Cfg.I.fogG / 255f, Cfg.I.fogB / 255f, 1f));
        }
    }
}
