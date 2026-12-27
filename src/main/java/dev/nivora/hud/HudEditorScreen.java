package dev.nivora.hud;

import dev.nivora.core.Config;
import dev.nivora.modules.Theme;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.List;

public final class HudEditorScreen extends Screen {
    private final List<Widget> widgets;
    private final Theme theme;
    private final Config config;
    private Widget dragged;
    private double offX, offY;

    public HudEditorScreen(List<Widget> widgets, Theme theme, Config config) {
        super(Text.literal("HUD Editor"));
        this.widgets = widgets; this.theme = theme; this.config = config;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x70000000);
        ctx.fill(width / 2, 0, width / 2 + 1, height, 0x40FFFFFF);
        ctx.fill(0, height / 2, width, height / 2 + 1, 0x40FFFFFF);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        if (client == null || client.player == null) return;
        for (Widget w : widgets) {
            w.render(ctx, client, true);
            if (w.enabled && (w == dragged || inside(w, mx, my))) {
                int x = w.lastX - 1, y = w.lastY - 1, r = x + w.w + 2, b = y + w.h + 2, c = theme.accent();
                ctx.fill(x, y, r, y + 1, c);
                ctx.fill(x, b - 1, r, b, c);
                ctx.fill(x, y, x + 1, b, c);
                ctx.fill(r - 1, y, r, b, c);
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Тяните мышью. ПКМ — сброс, Esc — выход", width / 2, height - 60, 0xFFFFFFFF);
    }

    private boolean inside(Widget w, double mx, double my) {
        return mx >= w.lastX && mx < w.lastX + w.w && my >= w.lastY && my < w.lastY + w.h;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Widget w : widgets.reversed()) {
            if (!w.enabled || !inside(w, click.x(), click.y())) continue;
            if (click.button() == 1) w.reset();
            else {
                dragged = w;
                offX = click.x() - w.lastX;
                offY = click.y() - w.lastY;
            }
            return true;
        }
        return false;
    }

    private static double snap(double pos, int size, int screen) {
        if (Math.abs(pos + size / 2.0 - screen / 2.0) < 5) return (screen - size) / 2.0;
        if (pos < 8) return 4;
        if (pos + size > screen - 8) return screen - size - 4;
        return pos;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragged == null) return false;
        dragged.px.set(snap(click.x() - offX, dragged.w, width) / width);
        dragged.py.set(snap(click.y() - offY, dragged.h, height) / height);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public void removed() { config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
