package dev.voidmenu;

import dev.voidmenu.config.ConfigManager;
import dev.voidmenu.input.KeyInput;
import dev.voidmenu.modules.Modules;
import dev.voidmenu.net.ServerGate;
import dev.voidmenu.render.EspRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VoidMenuClient implements ClientModInitializer {
    public static final String MOD_ID = "voidmenu";
    public static final Logger LOG = LoggerFactory.getLogger("VOID Menu");

    @Override
    public void onInitializeClient() {
        Modules.init();
        ConfigManager.load();
        ServerGate.init();
        ClientTickEvents.END_CLIENT_TICK.register(VoidMenuClient::tick);
        HudElementRegistry.addFirst(id("esp"), EspRenderer::render);
        LOG.info("VOID Menu loaded");
    }

    private static void tick(Minecraft mc) {
        KeyInput.tick(mc);
        Modules.tick(mc);
        ConfigManager.tick();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
