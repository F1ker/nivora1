package dev.nivora.launcher;

import com.google.gson.*;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

final class Installer {
    interface Progress { void update(int percent, String message); }

    private static final String MC = "1.21.11", LOADER = "0.18.4", API = "0.141.3%2B1.21.11";
    private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    static Path minecraftDir() {
        String os = System.getProperty("os.name").toLowerCase(), home = System.getProperty("user.home");
        if (os.contains("win")) return Path.of(System.getenv("APPDATA"), ".minecraft");
        if (os.contains("mac")) return Path.of(home, "Library", "Application Support", "minecraft");
        return Path.of(home, ".minecraft");
    }

    static String[] profiles() {
        File[] dirs = minecraftDir().resolve("nivora").toFile().listFiles(File::isDirectory);
        return dirs == null || dirs.length == 0 ? new String[]{"main"}
                : Arrays.stream(dirs).map(File::getName).sorted().toArray(String[]::new);
    }

    static String clean(String name) {
        String safe = name.replaceAll("[^\\p{L}\\p{N}_-]", "");
        return safe.isEmpty() ? "main" : safe;
    }

    private static InputStream open(String url, long[] size) throws Exception {
        var response = HTTP.send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() != 200) {
            response.body().close();
            throw new IOException("Сервер ответил " + response.statusCode() + ": " + url);
        }
        if (size != null) size[0] = response.headers().firstValueAsLong("content-length").orElse(-1);
        return response.body();
    }

    private static String text(String url) throws Exception {
        try (InputStream in = open(url, null)) { return new String(in.readAllBytes(), "UTF-8"); }
    }

    static void install(String profile, String icon, Progress progress) throws Exception {
        Path mc = minecraftDir();
        List<Path> files = new ArrayList<>();
        for (String n : new String[]{"launcher_profiles.json", "launcher_profiles_microsoft_store.json"})
            if (Files.exists(mc.resolve(n))) files.add(mc.resolve(n));
        if (files.isEmpty())
            throw new IOException("Официальный лаунчер не найден. Установите его, запустите один раз и закройте.");

        progress.update(5, "Получаю профиль Fabric");
        String id = "fabric-loader-" + LOADER + "-" + MC;
        Path version = Files.createDirectories(mc.resolve("versions").resolve(id));
        Files.writeString(version.resolve(id + ".json"),
                text("https://meta.fabricmc.net/v2/versions/loader/" + MC + "/" + LOADER + "/profile/json"));

        Path game = mc.resolve("nivora").resolve(profile);
        Path mods = Files.createDirectories(game.resolve("mods"));
        String url = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/" + API + "/fabric-api-" + API + ".jar";
        Path part = mods.resolve("fabric-api.part");
        long[] size = new long[1];
        MessageDigest sha = MessageDigest.getInstance("SHA-1");
        try (InputStream in = open(url, size); OutputStream out = Files.newOutputStream(part)) {
            byte[] buffer = new byte[16384];
            long done = 0;
            for (int n; (n = in.read(buffer)) > 0; ) {
                out.write(buffer, 0, n);
                sha.update(buffer, 0, n);
                done += n;
                progress.update(size[0] > 0 ? 10 + (int) (75 * done / size[0]) : 40, "Скачиваю Fabric API");
            }
        }
        if (!HexFormat.of().formatHex(sha.digest()).equals(text(url + ".sha1").trim()))
            throw new IOException("Fabric API скачался с ошибкой, повторите установку.");
        Files.move(part, mods.resolve("fabric-api.jar"), StandardCopyOption.REPLACE_EXISTING);

        progress.update(90, "Копирую мод Nivora");
        try (InputStream in = Installer.class.getResourceAsStream("/nivora.jar")) {
            if (in == null) throw new IOException("В лаунчере нет nivora.jar. Соберите его через ./gradlew build.");
            Files.copy(in, mods.resolve("nivora.jar"), StandardCopyOption.REPLACE_EXISTING);
        }

        progress.update(95, "Добавляю профиль");
        for (Path file : files) {
            Files.copy(file, file.resolveSibling(file.getFileName() + ".nivora.bak"), StandardCopyOption.REPLACE_EXISTING);
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            if (!root.has("profiles")) root.add("profiles", new JsonObject());
            JsonObject entry = new JsonObject();
            entry.addProperty("name", "Nivora " + profile);
            entry.addProperty("type", "custom");
            entry.addProperty("lastVersionId", id);
            entry.addProperty("gameDir", game.toString());
            entry.addProperty("icon", icon);
            entry.addProperty("created", Instant.now().toString());
            entry.addProperty("lastUsed", Instant.now().toString());
            root.getAsJsonObject("profiles").add("nivora-" + profile, entry);
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(root));
        }
    }

    static boolean openOfficial() {
        String os = System.getProperty("os.name").toLowerCase();
        try {
            if (os.contains("win")) {
                Path exe = Path.of("C:\\Program Files (x86)\\Minecraft Launcher\\MinecraftLauncher.exe");
                if (Files.exists(exe)) new ProcessBuilder(exe.toString()).start();
                else new ProcessBuilder("explorer.exe",
                        "shell:AppsFolder\\Microsoft.4297127D64EC6_8wekyb3d8bbwe!Minecraft").start();
            } else if (os.contains("mac")) new ProcessBuilder("open", "-a", "Minecraft").start();
            else new ProcessBuilder("minecraft-launcher").start();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
