package dev.voidmenu.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;

/**
 * Modrinth fair-play rule: ESP / X-ray only work in single-player or a LAN world
 * hosted by this client, or on a server that explicitly opts in.
 */
public final class ServerGate {
    private static volatile boolean serverPermit = false;

    private ServerGate() {}

    public static void init() {
        PayloadTypeRegistry.playS2C().register(PermitPayload.TYPE, PermitPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(PermitPayload.TYPE,
                (payload, context) -> serverPermit = payload.allowed());
        // Every new connection starts blocked until the server says otherwise.
        ClientPlayConnectionEvents.INIT.register((handler, client) -> serverPermit = false);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> serverPermit = false);
    }

    public static boolean inWorld() {
        return Minecraft.getInstance().level != null;
    }

    /** True in single-player, in a LAN world this client hosts, or on an opted-in server. */
    public static boolean espAllowed() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        return mc.hasSingleplayerServer() || serverPermit;
    }

    public static String status() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return "Not in a world";
        if (mc.hasSingleplayerServer()) return "Your own world - ESP allowed";
        if (serverPermit) return "Server opted in - ESP allowed";
        return "Server has not opted in - ESP off";
    }

    /**
     * Stricter than espAllowed(): true only in a genuinely solo world, with no
     * other real player able to be present. False the moment the world is
     * opened to LAN, and false on every remote server, opted-in or not.
     * Used for combat-automation features (Auto Totem) that would be unfair
     * or bannable if any other human could be on the receiving end.
     */
    public static boolean soloOnly() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !mc.hasSingleplayerServer()) return false;
        var server = mc.getSingleplayerServer();
        return server != null && !server.isPublished();
    }

    public static String soloStatus() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return "Not in a world";
        if (soloOnly()) return "Solo world - allowed";
        if (mc.hasSingleplayerServer()) return "World is open to LAN - off";
        return "Not a solo world - off";
    }
}
