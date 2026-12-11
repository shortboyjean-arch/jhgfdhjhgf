package dev.voidmenu.render;

import dev.voidmenu.modules.Module;
import dev.voidmenu.modules.Modules;
import dev.voidmenu.net.ServerGate;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class EspRenderer {
    private static final Projector PROJECTOR = new Projector();

    private EspRenderer() {}

    public static void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui) return;
        if (!ServerGate.espAllowed()) return;
        boolean any = false;
        for (Module m : Modules.ALL) {
            if (m.esp && m.enabled) { any = true; break; }
        }
        if (!any) return;
        float pt = deltaTracker.getGameTimeDeltaPartialTick(false);
        if (!PROJECTOR.setup(mc, g, pt)) return;
        for (Module m : Modules.ALL) {
            if (m.esp && m.enabled) m.render(g, PROJECTOR, pt);
        }
    }
}
