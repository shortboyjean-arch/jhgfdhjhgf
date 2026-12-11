package dev.voidmenu.modules;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.voidmenu.VoidMenuClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/** Loads small JSON shortcuts; it deliberately never executes uploaded Java/JAR code. */
public final class CustomModuleRegistry {
    private static final int MAX_FILES = 32;
    private static final long MAX_FILE_BYTES = 16 * 1024;

    private CustomModuleRegistry() {}

    public static Path directory() {
        return FabricLoader.getInstance().getConfigDir().resolve("voidmenu").resolve("modules");
    }

    public static int reload() {
        Modules.ALL.removeIf(module -> module instanceof CustomModule);
        Path dir = directory();
        try {
            Files.createDirectories(dir);
            try (var files = Files.list(dir)) {
                var jsonFiles = files.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                        .sorted().limit(MAX_FILES).toList();
                Set<String> usedIds = new HashSet<>();
                for (Module module : Modules.ALL) usedIds.add(module.id);
                int loaded = 0;
                for (Path file : jsonFiles) {
                    try {
                        if (Files.size(file) > MAX_FILE_BYTES) {
                            VoidMenuClient.LOG.warn("Skipping oversized custom module file: {}", file.getFileName());
                            continue;
                        }
                        JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                        String id = requiredString(json, "id");
                        String name = requiredString(json, "name");
                        String description = json.has("description") ? json.get("description").getAsString() : "Custom shortcut";
                        String targetId = requiredString(json, "target");
                        if (!id.matches("[a-z0-9_-]{1,32}") || usedIds.contains("custom_" + id)) continue;
                        Module target = Modules.ALL.stream().filter(m -> m.id.equals(targetId)).findFirst().orElse(null);
                        if (target == null || target instanceof CustomModule) {
                            VoidMenuClient.LOG.warn("Unknown or unsupported target '{}' in {}", targetId, file.getFileName());
                            continue;
                        }
                        Modules.ALL.add(new CustomModule("custom_" + id, name, description, target));
                        usedIds.add("custom_" + id);
                        loaded++;
                    } catch (Exception e) {
                        VoidMenuClient.LOG.warn("Skipping invalid custom module file {}: {}", file.getFileName(), e.getMessage());
                    }
                }
                VoidMenuClient.LOG.info("Loaded {} custom module shortcut(s)", loaded);
                return loaded;
            }
        } catch (IOException e) {
            VoidMenuClient.LOG.error("Could not load custom module shortcuts", e);
            return 0;
        }
    }

    private static String requiredString(JsonObject json, String key) {
        if (!json.has(key) || !json.get(key).isJsonPrimitive()) throw new IllegalArgumentException("Missing " + key);
        String value = json.get(key).getAsString().trim();
        if (value.isEmpty() || value.length() > 96) throw new IllegalArgumentException("Invalid " + key);
        return value;
    }
}
