package dev.voidmenu.modules;

import dev.voidmenu.net.ServerGate;
import dev.voidmenu.render.Draw;
import dev.voidmenu.render.Projector;
import dev.voidmenu.setting.ChoiceSetting;
import dev.voidmenu.setting.IntSetting;
import dev.voidmenu.setting.SectionSetting;
import dev.voidmenu.setting.ToggleColorSetting;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/** Scans loaded chunks for ores (a few chunks per tick) and outlines them through walls. */
public class OreEsp extends Module {
    public final IntSetting range = add(new IntSetting("range", "Range", 8, 96, 32, " blocks"));
    public final IntSetting maxShown = add(new IntSetting("max", "Max highlighted", 50, 2000, 500, ""));
    public final ChoiceSetting style = add(new ChoiceSetting("style", "Style", new String[]{"3D box", "2D box"}, 0));
    public final IntSetting width = add(new IntSetting("width", "Line width", 1, 4, 2, ""));
    public final Map<OreType, ToggleColorSetting> ores = new EnumMap<>(OreType.class);

    private static final class Hit {
        final int x, y, z;
        final OreType type;
        double dist;

        Hit(int x, int y, int z, OreType type) {
            this.x = x; this.y = y; this.z = z; this.type = type;
        }
    }

    private final Map<Long, List<Hit>> found = new HashMap<>();
    private final ArrayDeque<Long> queue = new ArrayDeque<>();
    private List<Hit> visible = new ArrayList<>();
    private Level lastLevel;
    private int rebuildTimer;

    public OreEsp() {
        super("ore_esp", "Ore ESP / X-ray", "Highlights ores through walls. Each ore has its own toggle and color (right-click a color to reset it).", true);
        add(new SectionSetting("Overworld ores"));
        for (OreType t : OreType.values()) if (!t.nether) addOre(t);
        add(new SectionSetting("Nether ores"));
        for (OreType t : OreType.values()) if (t.nether) addOre(t);
    }

    private void addOre(OreType t) {
        ores.put(t, add(new ToggleColorSetting("ore_" + t.name().toLowerCase(Locale.ROOT),
                t.displayName, t.defaultOn, t.defaultColor)));
    }

    private void clear() {
        found.clear();
        queue.clear();
        visible = new ArrayList<>();
    }

    @Override
    protected void onToggle() {
        clear();
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || !ServerGate.espAllowed()) {
            clear();
            lastLevel = null;
            return;
        }
        if (mc.level != lastLevel) {
            clear();
            lastLevel = mc.level;
        }
        int pcx = mc.player.getBlockX() >> 4;
        int pcz = mc.player.getBlockZ() >> 4;
        int cr = (range.value >> 4) + 1;
        found.keySet().removeIf(k -> Math.abs(ChunkPos.getX(k) - pcx) > cr + 1
                || Math.abs(ChunkPos.getZ(k) - pcz) > cr + 1);
        if (queue.isEmpty()) {
            for (int ring = 0; ring <= cr; ring++) {
                for (int dx = -ring; dx <= ring; dx++) {
                    for (int dz = -ring; dz <= ring; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                        queue.add(ChunkPos.asLong(pcx + dx, pcz + dz));
                    }
                }
            }
        }
        int py = mc.player.getBlockY();
        for (int budget = 0; budget < 4 && !queue.isEmpty(); budget++) {
            scan(mc.level, queue.poll(), py);
        }
        if (rebuildTimer-- <= 0) {
            rebuildTimer = 4;
            rebuildVisible(mc);
        }
    }

    private void scan(Level level, long key, int py) {
        int cx = ChunkPos.getX(key), cz = ChunkPos.getZ(key);
        if (!level.hasChunk(cx, cz)) {
            found.remove(key);
            return;
        }
        LevelChunk chunk = level.getChunk(cx, cz);
        LevelChunkSection[] sections = chunk.getSections();
        int minSection = level.getMinY() >> 4;
        int r = range.value;
        List<Hit> hits = new ArrayList<>();
        for (int i = 0; i < sections.length; i++) {
            int baseY = (minSection + i) << 4;
            if (baseY + 15 < py - r || baseY > py + r) continue;
            LevelChunkSection s = sections[i];
            if (s == null || s.hasOnlyAir()) continue;
            if (!s.maybeHas(state -> OreType.byBlock(state.getBlock()) != null)) continue;
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        OreType t = OreType.byBlock(s.getBlockState(x, y, z).getBlock());
                        if (t != null) hits.add(new Hit((cx << 4) + x, baseY + y, (cz << 4) + z, t));
                    }
                }
            }
        }
        if (hits.isEmpty()) found.remove(key);
        else found.put(key, hits);
    }

    private void rebuildVisible(Minecraft mc) {
        double ex = mc.player.getX(), ey = mc.player.getEyeY(), ez = mc.player.getZ();
        double r2 = (double) range.value * range.value;
        List<Hit> list = new ArrayList<>();
        for (List<Hit> hits : found.values()) {
            for (Hit h : hits) {
                if (!ores.get(h.type).enabled) continue;
                double dx = h.x + 0.5 - ex, dy = h.y + 0.5 - ey, dz = h.z + 0.5 - ez;
                h.dist = dx * dx + dy * dy + dz * dz;
                if (h.dist <= r2) list.add(h);
            }
        }
        list.sort(Comparator.comparingDouble(h -> h.dist));
        if (list.size() > maxShown.value) list = new ArrayList<>(list.subList(0, maxShown.value));
        visible = list;
    }

    @Override
    public void render(GuiGraphics g, Projector p, float pt) {
        boolean flat = style.index == 1;
        float w = width.value * 0.5f;
        for (Hit h : visible) {
            ToggleColorSetting s = ores.get(h.type);
            if (!s.enabled) continue;
            int c = Draw.argb(s.rgb);
            if (flat) {
                Draw.box2d(g, p, h.x, h.y, h.z, h.x + 1, h.y + 1, h.z + 1, c, w);
            } else {
                Draw.box3d(g, p, h.x, h.y, h.z, h.x + 1, h.y + 1, h.z + 1, c, w);
            }
        }
    }
}
