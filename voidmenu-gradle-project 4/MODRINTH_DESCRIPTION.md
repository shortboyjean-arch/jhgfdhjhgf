# VOID Menu

A clean, dark client menu for Fabric 1.21.11 with purple accents. Press **Right Shift** to open it.

## Features

- **Chest ESP**: outlines chests, trapped chests, ender chests, barrels and shulker boxes through walls, each in its own color.
- **Player ESP**: boxes other players with name, distance and a health bar.
- **Hitbox ESP**: draws the exact hitbox of mobs, with name and health. Separate colors for hostile mobs, other mobs and players.
- **Ore ESP / X-ray**: highlights ores through walls. Every ore has its own toggle and color, including all deepslate variants, nether gold, nether quartz and ancient debris. Adjustable range and a cap on how many are shown.
- **FPS Overlay**: a small FPS counter in any corner.

Every module has an on/off switch, its own settings, and a key you can rebind right in the menu. Everything saves automatically to `config/voidmenu.json`.

## Fair play

**ESP and X-ray only work in single-player and in LAN worlds you host yourself.** On every other server they stay switched off, unless the server owner opts in. The menu shows this rule and your current status at all times. The FPS overlay works everywhere.

### For server owners: opting in

ESP is off on your server by default. To allow it, send each player a plugin message on the channel `voidmenu:permit` with a single byte: `1` allows it, `0` revokes it. Example for a Paper plugin:

```java
// onEnable():
getServer().getMessenger().registerOutgoingPluginChannel(this, "voidmenu:permit");

// in a Listener:
@EventHandler
public void onChannel(org.bukkit.event.player.PlayerRegisterChannelEvent e) {
    if (e.getChannel().equals("voidmenu:permit")) {
        e.getPlayer().sendPluginMessage(this, "voidmenu:permit", new byte[]{1});
    }
}
```

## Notes

- ESP drawings appear in first-person view. Turning off View Bobbing makes boxes line up perfectly while walking.
- Requires Fabric Loader 0.18.4+ and Fabric API.
- Client-side only.
