package dev.nivora.hud;

import dev.nivora.modules.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

public final class TargetHud extends Widget {
    private LivingEntity target;
    private long seen;
    private float bar;

    public TargetHud(Theme theme) { super("Target HUD", theme, 0.56, 0.58); }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int x, int y, boolean preview) {
        w = 130; h = 34;
        long now = System.currentTimeMillis();
        if (mc.targetedEntity instanceof LivingEntity e && !e.isInvisibleTo(mc.player)) {
            target = e;
            seen = now;
        }
        LivingEntity t = preview ? mc.player : target;
        if (t == null || (!preview && (!t.isAlive() || t.isInvisibleTo(mc.player) || now - seen > 1500))) return;
        float ratio = Math.clamp(t.getHealth() / t.getMaxHealth(), 0f, 1f);
        bar += (ratio - bar) * 0.15f;
        panel(ctx, x, y, w, h, theme.accent());
        ctx.drawTextWithShadow(mc.textRenderer, mc.textRenderer.trimToWidth(t.getName().getString(), 116), x + 8, y + 5, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer,
                String.format("%.1f HP   %.1f м", t.getHealth(), mc.player.distanceTo(t)), x + 8, y + 16, 0xFFC4D0DE);
        ctx.fill(x + 8, y + 28, x + 122, y + 30, theme.row());
        ctx.fill(x + 8, y + 28, x + 8 + (int) (114 * bar), y + 30, theme.accent());
    }
}
