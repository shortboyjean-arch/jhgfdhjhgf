package dev.voidmenu.modules;

import dev.voidmenu.render.Draw;
import dev.voidmenu.render.Projector;
import dev.voidmenu.setting.BoolSetting;
import dev.voidmenu.setting.ChoiceSetting;
import dev.voidmenu.setting.ColorSetting;
import dev.voidmenu.setting.IntSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class PlayerEsp extends Module {
    public final IntSetting range = add(new IntSetting("range", "Range", 16, 512, 128, " blocks"));
    public final ColorSetting color = add(new ColorSetting("color", "Box color", 0xA66CFF));
    public final ChoiceSetting style = add(new ChoiceSetting("style", "Style", new String[]{"3D box", "2D box"}, 0));
    public final IntSetting width = add(new IntSetting("width", "Line width", 1, 4, 2, ""));
    public final BoolSetting showName = add(new BoolSetting("name", "Show name", true));
    public final BoolSetting showDistance = add(new BoolSetting("distance", "Show distance", true));
    public final BoolSetting showHealth = add(new BoolSetting("health", "Show health bar", true));

    public PlayerEsp() {
        super("player_esp", "Player ESP", "Boxes other players through walls, with name, distance and health.", true);
    }

    @Override
    public void render(GuiGraphics g, Projector p, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        boolean flat = style.index == 1;
        float w = width.value * 0.5f;
        for (var pl : mc.level.players()) {
            if (pl == mc.player || pl.isSpectator() || !pl.isAlive()) continue;
            float dist = pl.distanceTo(mc.player);
            if (dist > range.value) continue;
            StringBuilder label = new StringBuilder();
            if (showName.value) label.append(pl.getName().getString());
            if (showDistance.value) {
                if (label.length() > 0) label.append(' ');
                label.append("\u00a77").append((int) dist).append('m');
            }
            Draw.entity(g, p, pl, pt, Draw.argb(color.rgb), flat, w, label.toString(),
                    showHealth.value ? pl : null);
        }
    }
}
