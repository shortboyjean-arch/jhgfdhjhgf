package dev.voidmenu.input;

import dev.voidmenu.config.ConfigManager;
import dev.voidmenu.gui.VoidMenuScreen;
import dev.voidmenu.modules.Module;
import dev.voidmenu.modules.Modules;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Polls the keyboard each tick so keys can be rebound freely inside the menu. */
public final class KeyInput {
    private static final boolean[] WAS_DOWN = new boolean[GLFW.GLFW_KEY_LAST + 1];

    private KeyInput() {}

    /** Treat a key as already held so releasing it doesn't immediately re-trigger. */
    public static void markHeld(int key) {
        if (key >= 0 && key < WAS_DOWN.length) WAS_DOWN[key] = true;
    }

    private static boolean poll(long window, int key) {
        if (key < 0 || key >= WAS_DOWN.length) return false;
        boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
        boolean edge = down && !WAS_DOWN[key];
        WAS_DOWN[key] = down;
        return edge;
    }

    public static void tick(Minecraft mc) {
        long window = GLFW.glfwGetCurrentContext();
        if (window == 0L) return;
        Map<Integer, Boolean> edges = new HashMap<>();
        boolean free = mc.screen == null && mc.getOverlay() == null;

        boolean menuEdge = edges.computeIfAbsent(ConfigManager.menuKey, k -> poll(window, k));
        for (Module m : Modules.ALL) {
            if (m.key >= 0) edges.computeIfAbsent(m.key, k -> poll(window, k));
        }
        if (!free) return;

        if (menuEdge) {
            mc.setScreen(new VoidMenuScreen());
            return;
        }
        if (mc.player == null) return;
        for (Module m : Modules.ALL) {
            if (m.key >= 0 && edges.getOrDefault(m.key, false)) {
                m.toggle();
                String state = m.enabled ? "\u00a7aON" : "\u00a7cOFF";
                if (m.enabled && m.esp && !dev.voidmenu.net.ServerGate.espAllowed()) {
                    state = "\u00a76ON (blocked on this server)";
                }
                mc.gui.setOverlayMessage(Component.literal("\u00a7dVOID \u00a7f" + m.name + " " + state), false);
            }
        }
    }
}
