package dev.nivora.mixin;

import dev.nivora.ui.Logo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    @Shadow @Final private ResourceReload reload;
    @Shadow private long reloadCompleteTime;
    @Unique private float nivora$shown;
    /** Цифры 3x5: шрифт игры во время загрузки ещё недоступен. */
    @Unique private static final String[] DIGITS = {"111101101101111", "010110010010111", "111001111100111",
            "111001111001111", "101101111001001", "111100111001111", "111100111101111", "111001001001001",
            "111101111101111", "111101111001111"};

    @Inject(method = "render", at = @At("TAIL"))
    private void nivora$draw(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        long now = Util.getMeasuringTimeMs();
        float since = reloadCompleteTime > -1 ? (now - reloadCompleteTime) / 1000f : 0;
        int a = (int) ((1 - Math.clamp(since - 1, 0f, 1f)) * 255) << 24;
        if (a == 0) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        ctx.fillGradient(0, 0, w, h, a | 0x101C2E, a | 0x060B16);

        for (int i = 0; i < 60; i++) {
            int x = (int) ((i * 97 + Math.sin(now / 900.0 + i) * 8 + w) % w);
            int y = (int) ((i * 53 + now / (20 + i % 5 * 8)) % h);
            ctx.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, a | 0x5A7F9F);
        }

        float scale = 5 + (float) Math.sin(now / 350.0) * 0.3f;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(w / 2f, h / 2f - 20);
        ctx.getMatrices().scale(scale, scale);
        Logo.draw(ctx, -5, -5, a | 0x9FD8FF);
        ctx.getMatrices().popMatrix();

        nivora$shown += (reload.getProgress() - nivora$shown) * 0.1f;
        float progress = reloadCompleteTime > -1 ? 1 : Math.clamp(nivora$shown, 0f, 1f);
        int left = w / 2 - 80, y = h / 2 + 30;
        ctx.fill(left, y, left + 160, y + 3, a | 0x24344D);
        ctx.fill(left, y, left + (int) (160 * progress), y + 3, a | 0x9FD8FF);

        String number = String.valueOf((int) (progress * 100));
        int x = w / 2 - number.length() * 4;
        for (char ch : number.toCharArray()) {
            String map = DIGITS[ch - '0'];
            for (int i = 0; i < 15; i++)
                if (map.charAt(i) == '1')
                    ctx.fill(x + i % 3 * 2, y + 10 + i / 3 * 2, x + i % 3 * 2 + 2, y + 12 + i / 3 * 2, a | 0xF2F8FF);
            x += 8;
        }
    }
}
