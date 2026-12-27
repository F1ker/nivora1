package dev.nivora.modules;

import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class Particles extends WorldModule {
    private static final class Flake {
        Vec3d pos, speed;
        final int life;
        final boolean burst;
        int age;
        Flake(Vec3d pos, Vec3d speed, int life, boolean burst) {
            this.pos = pos; this.speed = speed; this.life = life; this.burst = burst;
        }
    }

    private final Setting<String> shape = list("Форма", "Снежинки", "Звёзды");
    private final Setting<Boolean> ambient = toggle("Вокруг игрока", true);
    private final Setting<Boolean> hits = toggle("При ударе", true);
    private final Setting<Double> count = slider("Количество", 60, 10, 150);
    private final Setting<Integer> tint = color("Цвет", 0xFFDDF2FF);
    private final List<Flake> flakes = new ArrayList<>();

    public Particles() { super("Частицы"); }

    private static double rnd(double min, double max) { return ThreadLocalRandom.current().nextDouble(min, max); }

    public void hit(Entity target) {
        if (!enabled || !hits.get()) return;
        Vec3d center = target.getEntityPos().add(0, target.getHeight() / 2, 0);
        for (int i = 0; i < 14; i++)
            flakes.add(new Flake(center, new Vec3d(rnd(-0.18, 0.18), rnd(-0.05, 0.22), rnd(-0.18, 0.18)), 20, true));
    }

    @Override
    protected void update(MinecraftClient mc) {
        for (Flake f : flakes) {
            f.age++;
            f.pos = f.pos.add(f.speed);
            if (f.burst) f.speed = f.speed.multiply(0.9).add(0, -0.012, 0);
        }
        flakes.removeIf(f -> f.age >= f.life);
        long around = flakes.stream().filter(f -> !f.burst).count();
        for (int i = 0; i < 3 && ambient.get() && around + i < count.get(); i++)
            flakes.add(new Flake(mc.player.getEntityPos().add(rnd(-8, 8), rnd(0, 6), rnd(-8, 8)),
                    new Vec3d(rnd(-0.01, 0.01), -0.02, rnd(-0.01, 0.01)), (int) rnd(60, 100), false));
    }

    @Override
    protected void clear() { flakes.clear(); }

    @Override
    protected void draw(MinecraftClient mc, float delta) {
        double s = 0.07, d = 0.045;
        boolean snow = shape.get().equals("Снежинки");
        Vec3d[] arms = snow
                ? new Vec3d[]{new Vec3d(s, 0, 0), new Vec3d(0, s, 0), new Vec3d(0, 0, s)}
                : new Vec3d[]{new Vec3d(d, d, d), new Vec3d(-d, d, d), new Vec3d(d, -d, d), new Vec3d(d, d, -d)};
        for (Flake f : flakes) {
            Vec3d p = f.pos.add(f.speed.multiply(delta));
            int c = alpha(tint.get(), Math.min(f.age + delta, f.life - f.age) / 10f);
            for (Vec3d arm : arms) GizmoDrawing.line(p.subtract(arm), p.add(arm), c, 2f);
        }
    }
}
