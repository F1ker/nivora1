package dev.nivora.hud;

import dev.nivora.modules.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import java.util.ArrayList;
import java.util.List;

public final class EffectsWidget extends Widget {
    public EffectsWidget(Theme theme) { super("Эффекты", theme, 0.01, 0.45); }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int x, int y, boolean preview) {
        List<String> rows = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            int sec = e.getDuration() / 20;
            String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
            rows.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
        }
        if (!rows.isEmpty() || preview) listPanel(ctx, mc, x, y, "Эффекты", rows);
    }
}
