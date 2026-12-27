package dev.nivora.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.nivora.modules.SkyTime;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyRenderingMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"), require = 0)
    private void nivora$sky(CallbackInfo ci, @Local(argsOnly = true) SkyRenderState state) {
        SkyTime s = SkyTime.I;
        if (s != null && s.enabled && s.paint.get()) state.skyColor = s.sky.get();
    }
}
