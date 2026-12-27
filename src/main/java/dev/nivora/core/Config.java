package dev.nivora.core;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;

public final class Config {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("nivora.json");
    private final List<Module> modules;

    public Config(List<Module> modules) { this.modules = modules; }

    public void load() {
        if (!Files.exists(file)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            for (Module m : modules) {
                JsonObject o = root.getAsJsonObject(m.name);
                if (o == null) continue;
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                for (Setting<?> s : m.settings) read(o, s);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Nivora] config not loaded: " + e.getMessage());
            try {
                Files.copy(file, file.resolveSibling("nivora.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) { }
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void read(JsonObject o, Setting<T> s) {
        if (o.has(s.name)) s.set((T) gson.fromJson(o.get(s.name), s.get().getClass()));
    }

    public void save() {
        JsonObject root = new JsonObject();
        for (Module m : modules) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            for (Setting<?> s : m.settings) o.add(s.name, gson.toJsonTree(s.get()));
            root.add(m.name, o);
        }
        try {
            Files.writeString(file, gson.toJson(root));
        } catch (IOException e) {
            System.err.println("[Nivora] config not saved: " + e.getMessage());
        }
    }
}
