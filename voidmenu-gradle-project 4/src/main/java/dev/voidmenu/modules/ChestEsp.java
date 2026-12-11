package dev.voidmenu.modules;

import dev.voidmenu.net.ServerGate;
import dev.voidmenu.render.Draw;
import dev.voidmenu.render.Projector;
import dev.voidmenu.setting.BoolSetting;
import dev.voidmenu.setting.ChoiceSetting;
import dev.voidmenu.setting.ColorSetting;
import dev.voidmenu.setting.IntSetting;
import dev.voidmenu.setting.SectionSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public class ChestEsp extends Module {
    private static final double INSET = 1.0 / 16.0;

    public final IntSetting range = add(new IntSetting("range", "Range", 8, 256, 64, " blocks"));
    public final ChoiceSetting style = add(new ChoiceSetting("style", "Style", new String[]{"3D box", "2D box"}, 0));
    public final IntSetting width = add(new IntSetting("width", "Line width", 1, 4, 2, ""));
    private final SectionSetting containers = add(new SectionSetting("Containers"));
    public final BoolSetting chests = add(new BoolSetting("chests", "Chests", true));
    public final ColorSetting chestColor = add(new ColorSetting("chest_color", "Chest color", 0xFFB300));
    public final BoolSetting trapped = add(new BoolSetting("trapped", "Trapped chests", true));
    public final ColorSetting trappedColor = add(new ColorSetting("trapped_color", "Trapped chest color", 0xFF4F4F));
    public final BoolSetting ender = add(new BoolSetting("ender", "Ender chests", true));
    public final ColorSetting enderColor = add(new ColorSetting("ender_color", "Ender chest color", 0xD06BFF));
    public final BoolSetting barrels = add(new BoolSetting("barrels", "Barrels", true));
    public final ColorSetting barrelColor = add(new ColorSetting("barrel_color", "Barrel color", 0xFF8C3A));
    public final BoolSetting shulkers = add(new BoolSetting("shulkers", "Shulker boxes", true));
    public final ColorSetting shulkerColor = add(new ColorSetting("shulker_color", "Shulker box color", 0xFF5FD2));

    private record Target(int x, int y, int z, int type) {}

    private final List<Target> targets = new ArrayList<>();
    private int timer;

    public ChestEsp() {
        super("chest_esp", "Chest ESP", "Outlines chests, trapped chests, ender chests, barrels and shulker boxes through walls.", true);
    }

    private static int typeOf(BlockEntity be) {
        if (be instanceof TrappedChestBlockEntity) return 1;
        if (be instanceof ChestBlockEntity) return 0;
        if (be instanceof EnderChestBlockEntity) return 2;
        if (be instanceof BarrelBlockEntity) return 3;
        if (be instanceof ShulkerBoxBlockEntity) return 4;
        return -1;
    }

    @Override
    protected void onToggle() {
        targets.clear();
        timer = 0;
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || !ServerGate.espAllowed()) {
            targets.clear();
            return;
        }
        if (timer-- > 0) return;
        timer = 10;
        targets.clear();
        int r = range.value;
        double r2 = (double) r * r;
        int pcx = mc.player.getBlockX() >> 4;
        int pcz = mc.player.getBlockZ() >> 4;
        int cr = (r >> 4) + 1;
        for (int dx = -cr; dx <= cr; dx++) {
            for (int dz = -cr; dz <= cr; dz++) {
                int cx = pcx + dx, cz = pcz + dz;
                if (!mc.level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = mc.level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    int t = typeOf(be);
                    if (t < 0) continue;
                    BlockPos pos = be.getBlockPos();
                    double ddx = pos.getX() + 0.5 - mc.player.getX();
                    double ddy = pos.getY() + 0.5 - mc.player.getY();
                    double ddz = pos.getZ() + 0.5 - mc.player.getZ();
                    if (ddx * ddx + ddy * ddy + ddz * ddz > r2) continue;
                    targets.add(new Target(pos.getX(), pos.getY(), pos.getZ(), t));
                }
            }
        }
    }

    @Override
    public void render(GuiGraphics g, Projector p, float pt) {
        boolean flat = style.index == 1;
        float w = width.value * 0.5f;
        for (Target t : targets) {
            int rgb;
            switch (t.type) {
                case 0 -> { if (!chests.value) continue; rgb = chestColor.rgb; }
                case 1 -> { if (!trapped.value) continue; rgb = trappedColor.rgb; }
                case 2 -> { if (!ender.value) continue; rgb = enderColor.rgb; }
                case 3 -> { if (!barrels.value) continue; rgb = barrelColor.rgb; }
                default -> { if (!shulkers.value) continue; rgb = shulkerColor.rgb; }
            }
            boolean chestShape = t.type <= 2;
            double in = chestShape ? INSET : 0;
            double top = chestShape ? 14.0 / 16.0 : 1.0;
            double x1 = t.x + in, y1 = t.y, z1 = t.z + in;
            double x2 = t.x + 1 - in, y2 = t.y + top, z2 = t.z + 1 - in;
            if (flat) {
                Draw.box2d(g, p, x1, y1, z1, x2, y2, z2, Draw.argb(rgb), w);
            } else {
                Draw.box3d(g, p, x1, y1, z1, x2, y2, z2, Draw.argb(rgb), w);
            }
        }
    }
}
