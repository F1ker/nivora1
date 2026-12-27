package dev.nivora.core;

import dev.nivora.core.Setting.Kind;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public enum Category { VISUAL, UTILS, HUD, COSMETIC }

    public final String name;
    public final Category category;
    public final List<Setting<?>> settings = new ArrayList<>();
    public boolean enabled = true;
    public final Setting<Integer> bind;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
        bind = add(new Setting<>("Бинд", Kind.KEY, -1, 0, 0, null));
    }

    private <T> Setting<T> add(Setting<T> s) { settings.add(s); return s; }

    protected Setting<Double> hidden(String n, double v) { return add(new Setting<>(n, Kind.HIDDEN, v, 0, 0, null)); }
    protected Setting<Integer> key(String n, int v) { return add(new Setting<>(n, Kind.KEY, v, 0, 0, null)); }
    protected Setting<Boolean> toggle(String n, boolean v) { return add(new Setting<>(n, Kind.TOGGLE, v, 0, 0, null)); }
    protected Setting<Integer> color(String n, int v) { return add(new Setting<>(n, Kind.COLOR, v, 0, 0, null)); }
    protected Setting<Double> slider(String n, double v, double min, double max) {
        return add(new Setting<>(n, Kind.SLIDER, v, min, max, null));
    }
    protected Setting<String> list(String n, String... options) {
        return add(new Setting<>(n, Kind.LIST, options[0], 0, 0, List.of(options)));
    }
}
