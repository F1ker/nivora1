package dev.nivora.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.nivora.modules.HandPosition;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), require = 0)
    private void nivora$move(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices, @Local(argsOnly = true) Hand hand) {
        HandPosition p = HandPosition.I;
        if (p == null || !p.enabled) return;
        matrices.push();
        float side = hand == Hand.MAIN_HAND ? 1 : -1;
        matrices.translate(side * p.x.get().floatValue() * 0.05f, p.y.get().floatValue() * 0.05f,
                p.z.get().floatValue() * 0.05f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"), require = 0)
    private void nivora$restore(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices) {
        if (HandPosition.I != null && HandPosition.I.enabled) matrices.pop();
    }
}
