package dev.voidmenu.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.voidmenu.VoidMenuClient;
import dev.voidmenu.modules.Module;
import dev.voidmenu.modules.Modules;
import dev.voidmenu.setting.Setting;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

/** Saves everything to config/voidmenu.json automatically. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static int menuKey = GLFW.GLFW_KEY_RIGHT_SHIFT;

    private static boolean dirty;
    private static int dirtyTicks;

    private ConfigManager() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("voidmenu.json");
    }

    public static void markDirty() {
        dirty = true;
        dirtyTicks = 0;
    }

    /** Called every client tick; writes the file one second after the last change. */
    public static void tick() {
        if (dirty && ++dirtyTicks >= 20) {
            saveNow();
        }
    }

    public static void load() {
        Path p = path();
        if (!Files.exists(p)) {
            saveNow();
            return;
        }
        try (Reader reader = Files.newBufferedReader(p)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("menuKey")) {
                int k = root.get("menuKey").getAsInt();
                if (k > 0) menuKey = k;
            }
            JsonObject mods = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            for (Module m : Modules.ALL) {
                if (!mods.has(m.id)) continue;
                JsonObject o = mods.getAsJsonObject(m.id);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                JsonObject s = o.has("settings") ? o.getAsJsonObject("settings") : new JsonObject();
                for (Setting setting : m.settings) {
                    if (setting.id.isEmpty() || !s.has(setting.id)) continue;
                    try {
                        setting.load(s.get(setting.id));
                    } catch (Exception e) {
                        VoidMenuClient.LOG.warn("Ignoring bad value for {}.{}", m.id, setting.id);
                    }
                }
            }
        } catch (Exception e) {
            VoidMenuClient.LOG.error("Could not read voidmenu.json, using defaults", e);
        }
    }

    public static void saveNow() {
        dirty = false;
        JsonObject root = new JsonObject();
        root.addProperty("menuKey", menuKey);
        JsonObject mods = new JsonObject();
        for (Module m : Modules.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            JsonObject s = new JsonObject();
            for (Setting setting : m.settings) {
                JsonElement value = setting.save();
                if (value != null && !setting.id.isEmpty()) s.add(setting.id, value);
            }
            o.add("settings", s);
            mods.add(m.id, o);
        }
        root.add("modules", mods);
        try {
            Files.createDirectories(path().getParent());
            Files.writeString(path(), GSON.toJson(root));
        } catch (Exception e) {
            VoidMenuClient.LOG.error("Could not save voidmenu.json", e);
        }
    }
}
