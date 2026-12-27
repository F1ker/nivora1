package dev.nivora.modules;

import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.List;

public final class Trail extends WorldModule {
    private final Setting<Double> length = slider("Длина", 16, 5, 40);
    private final Setting<Integer> tint = color("Цвет", 0xFF9FD8FF);
    private final List<Vec3d> points = new ArrayList<>();

    public Trail() { super("Шлейф"); }

    @Override
    protected void update(MinecraftClient mc) {
        Vec3d pos = mc.player.getEntityPos();
        if (!points.isEmpty() && points.getLast().squaredDistanceTo(pos) > 25) points.clear();
        points.add(pos);
        while (points.size() > length.get()) points.removeFirst();
    }

    @Override
    protected void clear() { points.clear(); }

    @Override
    protected void draw(MinecraftClient mc, float delta) {
        for (int i = 1; i < points.size(); i++) {
            Vec3d a = points.get(i - 1);
            Vec3d b = i == points.size() - 1 ? mc.player.getLerpedPos(delta) : points.get(i);
            if (a.squaredDistanceTo(b) < 1.0E-4) continue;
            DrawStyle style = DrawStyle.filled(alpha(tint.get(), 0.45f * i / points.size()));
            Vec3d a1 = a.add(0, 0.2, 0), a2 = a.add(0, 0.8, 0), b1 = b.add(0, 0.2, 0), b2 = b.add(0, 0.8, 0);
            GizmoDrawing.quad(a1, b1, b2, a2, style);
            GizmoDrawing.quad(a2, b2, b1, a1, style);
        }
    }
}
