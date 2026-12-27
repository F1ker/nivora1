package dev.nivora.mixin;

import dev.nivora.modules.SkyTime;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    private static boolean nivora$active() {
        return SkyTime.I != null && SkyTime.I.enabled && SkyTime.I.custom.get();
    }

    @ModifyVariable(method = "setTime", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private long nivora$time(long timeOfDay) { return nivora$active() ? SkyTime.I.timeOfDay() : timeOfDay; }

    @ModifyVariable(method = "setTime", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private boolean nivora$freeze(boolean ticking) { return !nivora$active() && ticking; }
}
