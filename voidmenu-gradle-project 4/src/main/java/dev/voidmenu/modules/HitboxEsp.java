package dev.voidmenu.modules;

import dev.voidmenu.render.Draw;
import dev.voidmenu.render.Projector;
import dev.voidmenu.setting.BoolSetting;
import dev.voidmenu.setting.ChoiceSetting;
import dev.voidmenu.setting.ColorSetting;
import dev.voidmenu.setting.IntSetting;
import dev.voidmenu.setting.SectionSetting;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;

public class HitboxEsp extends Module {
    public final IntSetting range = add(new IntSetting("range", "Range", 8, 256, 48, " blocks"));
    public final ChoiceSetting style = add(new ChoiceSetting("style", "Style", new String[]{"3D hitbox", "2D box"}, 0));
    public final IntSetting width = add(new IntSetting("width", "Line width", 1, 4, 2, ""));
    public final BoolSetting showName = add(new BoolSetting("name", "Show name", true));
    public final BoolSetting showHealth = add(new BoolSetting("health", "Show health", true));
    private final SectionSetting targets = add(new SectionSetting("Targets"));
    public final BoolSetting hostile = add(new BoolSetting("hostile", "Hostile mobs", true));
    public final ColorSetting hostileColor = add(new ColorSetting("hostile_color", "Hostile color", 0xFF4F4F));
    public final BoolSetting passive = add(new BoolSetting("passive", "Other mobs", true));
    public final ColorSetting passiveColor = add(new ColorSetting("passive_color", "Other mob color", 0x2BFF6A));
    public final BoolSetting players = add(new BoolSetting("players", "Players", false));
    public final ColorSetting playerColor = add(new ColorSetting("player_color", "Player color", 0xA66CFF));

    public HitboxEsp() {
        super("hitbox_esp", "Hitbox ESP", "Outlines the exact hitbox of mobs through walls, with name and health.", true);
    }

    @Override
    public void render(GuiGraphics g, Projector p, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        boolean flat = style.index == 1;
        float w = width.value * 0.5f;
        double r2 = (double) range.value * range.value;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive()) continue;
            if (e.distanceToSqr(mc.player) > r2) continue;
            int rgb;
            if (e instanceof Player) {
                if (!players.value || e.isSpectator()) continue;
                rgb = playerColor.rgb;
            } else if (e.getType().getCategory() == MobCategory.MONSTER) {
                if (!hostile.value) continue;
                rgb = hostileColor.rgb;
            } else {
                if (!passive.value) continue;
                rgb = passiveColor.rgb;
            }
            StringBuilder label = new StringBuilder();
            if (showName.value) label.append(e.getName().getString());
            if (showHealth.value) {
                if (label.length() > 0) label.append(' ');
                label.append("\u00a7c").append(String.format(Locale.ROOT, "%.1f", le.getHealth())).append("\u2764");
            }
            Draw.entity(g, p, e, pt, Draw.argb(rgb), flat, w, label.toString(), showHealth.value ? le : null);
        }
    }
}
