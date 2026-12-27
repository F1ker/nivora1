package dev.nivora.core;

import java.util.List;

public final class Setting<T> {
    public enum Kind { TOGGLE, SLIDER, COLOR, LIST, KEY, HIDDEN }

    public final String name;
    public final Kind kind;
    public final double min, max;
    public final List<String> options;
    private T value;

    Setting(String name, Kind kind, T initial, double min, double max, List<String> options) {
        this.name = name; this.kind = kind; this.value = initial;
        this.min = min; this.max = max; this.options = options;
    }

    public T get() { return value; }

    @SuppressWarnings("unchecked")
    public void set(T next) {
        if (next == null || (kind == Kind.LIST && !options.contains(next))) return;
        if (kind == Kind.SLIDER) next = (T) (Double) Math.clamp((Double) next, min, max);
        value = next;
    }
}
