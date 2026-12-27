package dev.nivora.mixin;

import dev.nivora.modules.DamageShake;
import dev.nivora.modules.Zoom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void nivora$zoom(Camera camera, float progress, boolean changing, CallbackInfoReturnable<Float> cir) {
        if (changing && Zoom.I != null) cir.setReturnValue(Zoom.I.apply(cir.getReturnValue()));
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void nivora$shake(MatrixStack matrices, float progress, CallbackInfo ci) {
        var player = MinecraftClient.getInstance().player;
        if (DamageShake.I == null || !DamageShake.I.enabled || player == null || player.isDead()) return;
        ci.cancel();
        float left = player.hurtTime - progress;
        if (left <= 0 || player.maxHurtTime == 0) return;
        float t = left / player.maxHurtTime;
        float power = DamageShake.I.power.get().floatValue() / 100f;
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(t * Math.PI * 3) * 8 * t * power));
        matrices.translate((float) Math.sin(t * 40) * 0.03f * t * power, 0f, 0f);
    }
}
