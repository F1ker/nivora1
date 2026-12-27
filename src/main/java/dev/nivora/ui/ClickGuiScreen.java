package dev.nivora.ui;

import dev.nivora.core.Config;
import dev.nivora.core.Module;
import dev.nivora.core.Setting;
import dev.nivora.modules.Theme;
import dev.nivora.hud.HudEditorScreen;
import dev.nivora.hud.Widget;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;
import java.util.*;

public final class ClickGuiScreen extends Screen {
    private static final int W = 300, H = 200;
    private static final String[] TABS = {"Visual", "Utils", "HUD", "Cosmetic"};
    private static Module.Category tab = Module.Category.VISUAL;

    private record Row(Module module, Setting<?> setting, int y, int h) {}

    private final List<Module> modules;
    private final Theme theme;
    private final Config config;
    private final Set<Module> open = new HashSet<>();
    private Setting<?> listening, dragging;
    private boolean satDrag, closing;
    private double scroll, shown;
    private float anim, ease;
    private long last = System.nanoTime();

    public ClickGuiScreen(List<Module> modules, Theme theme, Config config) {
        super(Text.literal("Nivora"));
        this.modules = modules; this.theme = theme; this.config = config;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int control() { return left() + W - 114; }

    private int fade(int c) { return ((int) ((c >>> 24) * ease) << 24) | (c & 0xFFFFFF); }
    private void box(DrawContext ctx, int x, int y, int w, int h, int c) { ctx.fill(x, y, x + w, y + h, fade(c)); }
    private void text(DrawContext ctx, String s, int x, int y, int c) {
        if (ease > 0.05f) ctx.drawTextWithShadow(textRenderer, s, x, y, fade(c));
    }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        int y = top() + 40 - (int) shown;
        for (Module m : modules) {
            if (m.category != tab) continue;
            rows.add(new Row(m, null, y, 20));
            y += 22;
            if (!open.contains(m)) continue;
            for (Setting<?> s : m.settings) {
                if (s.kind == Setting.Kind.HIDDEN) continue;
                rows.add(new Row(m, s, y, 16));
                y += 16;
            }
        }
        return rows;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, fade(0x90000000));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1e9f, 0.05f);
        last = now;
        anim = Math.clamp(anim + (closing ? -dt : dt) / 0.18f, 0f, 1f);
        ease = 1 - (float) Math.pow(1 - anim, 3);
        shown += (scroll - shown) * Math.min(1, dt * 15);

        int x = left(), y = top();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(0, (1 - ease) * 24);
        box(ctx, x, y, W, H, theme.panel());
        box(ctx, x, y, W, 2, theme.accent());
        Logo.draw(ctx, x + 8, y + 7, fade(theme.accent()));
        text(ctx, "Nivora", x + 23, y + 9, 0xFFFFFFFF);
        text(ctx, "Тема: " + theme.current.get(), x + W - 80, y + 9, theme.accent());
        text(ctx, "HUD Editor", x + W - 160, y + 9, 0xFFFFFFFF);
        for (int i = 0; i < 4; i++) {
            boolean active = tab.ordinal() == i;
            text(ctx, TABS[i], x + 12 + i * 72, y + 25, active ? theme.accent() : 0xFF8A98AA);
            if (active) box(ctx, x + 12 + i * 72, y + 35, textRenderer.getWidth(TABS[i]), 1, theme.accent());
        }

        ctx.enableScissor(x, y + 38, x + W, y + H - 4);
        List<Row> rows = rows();
        for (Row r : rows) draw(ctx, r);
        if (rows.isEmpty()) text(ctx, "Здесь пока нет модулей", x + 12, y + 48, 0xFF8A98AA);
        ctx.disableScissor();
        ctx.getMatrices().popMatrix();
    }

    private void draw(DrawContext ctx, Row r) {
        int x = left(), y = r.y(), c = control();
        if (r.setting() == null) {
            box(ctx, x + 6, y, W - 12, 20, theme.row());
            text(ctx, r.module().name, x + 14, y + 6, 0xFFFFFFFF);
            pill(ctx, x + W - 34, y + 5, r.module().enabled);
            return;
        }
        Setting<?> s = r.setting();
        text(ctx, s.name, x + 18, y + 4, 0xFFC4D0DE);
        switch (s.kind) {
            case TOGGLE -> pill(ctx, c + 80, y + 3, (Boolean) s.get());
            case SLIDER -> {
                double v = (Double) s.get();
                box(ctx, c, y + 7, 70, 2, theme.row());
                box(ctx, c, y + 7, (int) (70 * (v - s.min) / (s.max - s.min)), 2, theme.accent());
                text(ctx, String.valueOf((int) v), c + 78, y + 4, 0xFFFFFFFF);
            }
            case COLOR -> {
                float[] h = hsb((Integer) s.get());
                for (int i = 0; i < 100; i++) {
                    box(ctx, c + i, y + 2, 1, 6, Color.HSBtoRGB(i / 100f, 1, 1));
                    box(ctx, c + i, y + 9, 1, 5, Color.HSBtoRGB(h[0], i / 100f, 1));
                }
                box(ctx, c + (int) (h[0] * 99), y + 1, 1, 8, 0xFFFFFFFF);
                box(ctx, c + (int) (h[1] * 99), y + 8, 1, 7, 0xFF000000);
            }
            case LIST -> text(ctx, "< " + s.get() + " >", c, y + 4, theme.accent());
            case KEY -> {
                int key = (Integer) s.get();
                String label = listening == s ? "Нажмите клавишу..." : key < 0 ? "нет"
                        : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
                text(ctx, label, c, y + 4, theme.accent());
            }
        }
    }

    private void pill(DrawContext ctx, int x, int y, boolean on) {
        box(ctx, x, y, 20, 10, on ? theme.accent() : 0xFF4A586C);
        box(ctx, on ? x + 11 : x + 1, y + 1, 8, 8, 0xFFFFFFFF);
    }

    private static float[] hsb(int c) {
        return Color.RGBtoHSB(c >> 16 & 255, c >> 8 & 255, c & 255, null);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (closing) return false;
        double mx = click.x(), my = click.y();
        int x = left(), y = top(), button = click.button();
        if (mx < x || mx > x + W || my < y || my > y + H) return false;
        if (my < y + 20 && mx > x + W - 84) { theme.next(); return true; }
        if (my < y + 20 && mx >= x + W - 164 && mx < x + W - 96) {
            var widgets = modules.stream().filter(Widget.class::isInstance).map(Widget.class::cast).toList();
            client.setScreen(new HudEditorScreen(widgets, theme, config));
            return true;
        }
        if (my >= y + 22 && my < y + 38) {
            tab = Module.Category.values()[Math.clamp((int) (mx - x - 6) / 72, 0, 3)];
            scroll = shown = 0;
            return true;
        }
        if (my < y + 38 || my > y + H - 4) return true;
        for (Row r : rows()) {
            if (my < r.y() || my >= r.y() + r.h()) continue;
            if (r.setting() == null) {
                if (button == 1) { if (!open.remove(r.module())) open.add(r.module()); }
                else r.module().enabled = !r.module().enabled;
            } else use(r.setting(), mx, my - r.y(), button);
            return true;
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private void use(Setting<?> s, double mx, double dy, int button) {
        switch (s.kind) {
            case TOGGLE -> ((Setting<Boolean>) s).set(!(Boolean) s.get());
            case LIST -> {
                int n = s.options.size(), i = s.options.indexOf(s.get());
                ((Setting<String>) s).set(s.options.get((i + (button == 1 ? n - 1 : 1)) % n));
            }
            case KEY -> listening = s;
            case SLIDER, COLOR -> {
                if (mx < control()) return;
                dragging = s;
                satDrag = dy >= 8;
                drag(mx);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void drag(double mx) {
        if (dragging.kind == Setting.Kind.SLIDER) {
            double t = Math.clamp((mx - control()) / 70, 0, 1);
            ((Setting<Double>) dragging).set((double) Math.round(dragging.min + t * (dragging.max - dragging.min)));
        } else {
            float t = (float) Math.clamp((mx - control()) / 100, 0, 0.99);
            float[] h = hsb((Integer) dragging.get());
            ((Setting<Integer>) dragging).set(Color.HSBtoRGB(satDrag ? h[0] : t, satDrag ? Math.max(0.05f, t) : h[1], 1));
        }
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging == null) return false;
        drag(click.x());
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int content = rows().stream().mapToInt(r -> r.setting() == null ? 22 : 16).sum();
        scroll = Math.clamp(scroll - vertical * 20, 0, Math.max(0, content - (H - 44)));
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (listening != null) {
            boolean clear = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE
                    || key == GLFW.GLFW_KEY_RIGHT_SHIFT;
            ((Setting<Integer>) listening).set(clear ? -1 : key);
            listening = null;
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public void close() { closing = true; }

    @Override
    public void tick() {
        if (closing && anim <= 0 && client != null) client.setScreen(null);
    }

    @Override
    public void removed() { config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
