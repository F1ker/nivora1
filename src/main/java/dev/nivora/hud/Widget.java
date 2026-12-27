package dev.nivora.hud;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;
import dev.nivora.modules.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.List;

public abstract class Widget extends Module {
    protected final Theme theme;
    private final double defX, defY;
    final Setting<Double> px, py;
    int lastX, lastY, w, h;

    protected Widget(String name, Theme theme, double x, double y) {
        super(name, Category.HUD);
        this.theme = theme; defX = x; defY = y;
        px = hidden("x", x);
        py = hidden("y", y);
    }

    void reset() { px.set(defX); py.set(defY); }

    public final void render(DrawContext ctx, MinecraftClient mc, boolean preview) {
        if (!enabled) return;
        lastX = Math.clamp((int) (px.get() * ctx.getScaledWindowWidth()), 0, Math.max(0, ctx.getScaledWindowWidth() - w));
        lastY = Math.clamp((int) (py.get() * ctx.getScaledWindowHeight()), 0, Math.max(0, ctx.getScaledWindowHeight() - h));
        draw(ctx, mc, lastX, lastY, preview);
    }

    protected abstract void draw(DrawContext ctx, MinecraftClient mc, int x, int y, boolean preview);

    protected void panel(DrawContext ctx, int x, int y, int width, int height, int accent) {
        ctx.fill(x, y, x + width, y + height, theme.panel());
        ctx.fill(x, y, x + 2, y + height, accent);
    }

    protected void listPanel(DrawContext ctx, MinecraftClient mc, int x, int y, String title, List<String> rows) {
        w = mc.textRenderer.getWidth(title) + 14;
        for (String s : rows) w = Math.max(w, mc.textRenderer.getWidth(s) + 14);
        h = 16 + rows.size() * 11;
        panel(ctx, x, y, w, h, theme.accent());
        ctx.drawTextWithShadow(mc.textRenderer, title, x + 7, y + 4, theme.accent());
        for (int i = 0; i < rows.size(); i++)
            ctx.drawTextWithShadow(mc.textRenderer, rows.get(i), x + 7, y + 15 + i * 11, 0xFFF2F8FF);
    }
}
