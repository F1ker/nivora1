package dev.nivora;

import dev.nivora.core.Config;
import dev.nivora.core.Module;
import dev.nivora.hud.*;
import dev.nivora.modules.*;
import dev.nivora.ui.ClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.util.InputUtil;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.ActionResult;
import dev.nivora.cosmetic.*;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public final class NivoraClient implements ClientModInitializer {
    private final Set<Module> held = new HashSet<>();
    private boolean guiHeld;

    @Override
    public void onInitializeClient() {
        Crosshair crosshair = new Crosshair();
        AutoSprint sprint = new AutoSprint();
        Theme theme = new Theme();
        List<Module> visible = new ArrayList<>(List.of(crosshair, sprint));
        Particles particles = new Particles();
        visible.addAll(List.of(new Zoom(), new DamageShake(), new HandPosition(), new SkyTime()));
        List<UtilModule> utils = List.of(new CopyCoords(), new DeathPoint(), new DurabilityWarning());
        visible.addAll(utils);
        Cosmetic hat = new Cosmetic("Зимняя шапка", 0xFFD93A4E);
        Cosmetic scarf = new Cosmetic("Шарф", 0xFF2F8F6B);
        Cosmetic backpack = new Cosmetic("Рюкзак", 0xFF8A5A36);
        Garland garland = new Garland();
        visible.addAll(List.of(hat, scarf, backpack, garland));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer<?> players)
                helper.register(new CosmeticRenderer(players, hat, scarf, backpack, garland));
        });
        HitFlash flash = new HitFlash();
        List<WorldModule> effects = List.of(flash, new JumpCircles(), new Trail(), particles, new BlockOverlay());
        visible.addAll(effects);
        List<Widget> widgets = List.of(new InfoWidget(theme), new TargetHud(theme),
                new EffectsWidget(theme), new BindsWidget(theme, visible));
        visible.addAll(widgets);
        List<Module> saved = new ArrayList<>(visible);
        saved.add(theme);
        Config config = new Config(saved);
        config.load();
        config.save();

        HudElementRegistry.addLast(Identifier.of("nivora", "hud"), (ctx, counter) -> {
            var mc = net.minecraft.client.MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null || mc.options.hudHidden
                    || mc.currentScreen instanceof HudEditorScreen) return;
            widgets.forEach(w -> w.render(ctx, mc, false));
        });
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (ctx, counter) -> {
            var mc = net.minecraft.client.MinecraftClient.getInstance();
            if (crosshair.enabled && mc.options.getPerspective().isFirstPerson()) crosshair.draw(ctx);
            else vanilla.render(ctx, counter);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean gui = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (gui && !guiHeld && mc.currentScreen == null)
                mc.setScreen(new ClickGuiScreen(visible, theme, config));
            guiHeld = gui;
            for (Module m : visible) {
                int key = m.bind.get();
                boolean down = key >= 0 && InputUtil.isKeyPressed(mc.getWindow(), key);
                if (!down) held.remove(m);
                else if (held.add(m) && mc.currentScreen == null) m.enabled = !m.enabled;
            }
            sprint.tick(mc);
            utils.forEach(u -> u.tick(mc));
            effects.forEach(e -> e.tick(mc));
        });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context ->
                effects.forEach(e -> e.render(net.minecraft.client.MinecraftClient.getInstance())));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) {
                particles.hit(entity);
                if (flash.enabled) flash.hit(entity);
            }
            return ActionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());
    }
}
